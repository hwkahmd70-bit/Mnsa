package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class PdfExtractionResult(
    val detectedTrackCode: String,
    val detectedSubjectName: String,
    val detectedUnitTitle: String,
    val detectedLessonTitle: String,
    val drafts: List<AiQuestionDraft>,
)

/**
 * Real Firebase AI Logic service powering four strictly isolated AI roles:
 * 1) Owner Admin AI Assistant (platform management, curriculum & exam strategy, owner-only)
 * 2) Owner PDF-to-Questions Extractor (multimodal structured JSON, owner-only UI & rules)
 * 3) Owner App Dev Assistant (honest architecture/change-plan advisor, never claims self-editing APK)
 * 4) Independent Student AI Tutor (strictly student-only guidance, zero admin permissions)
 *
 * Uses zero client-side API keys (App Check attested) and zero mock responses.
 */
object AiService {

    const val ROLE_STUDENT_TUTOR = "student_tutor"
    const val ROLE_OWNER_ADMIN = "owner_admin"
    const val ROLE_OWNER_DEV = "owner_dev"
    const val ROLE_PDF_EXTRACTOR = "pdf_extractor"

    val isolatedRoles: Set<String> = setOf(
        ROLE_STUDENT_TUTOR,
        ROLE_OWNER_ADMIN,
        ROLE_OWNER_DEV,
        ROLE_PDF_EXTRACTOR,
    )

    private val pdfQuestionsSchema = Schema.obj(
        properties = mapOf(
            "detectedTrack" to Schema.enumeration(
                values = listOf("grade_9", "bac_sci", "bac_lit"),
                description = "Syrian track code detected from the pages",
            ),
            "detectedSubjectName" to Schema.string(description = "Arabic subject name matching the pages"),
            "detectedUnitTitle" to Schema.string(description = "Unit title visible on the pages"),
            "detectedLessonTitle" to Schema.string(description = "Lesson title visible on the pages"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionType" to Schema.enumeration(
                            values = QuestionType.entries.map { it.code },
                            description = "Question type code",
                        ),
                        "text" to Schema.string(description = "Clear Arabic question text extracted strictly from the pages"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Answer options (2 to 4 options for mcq/true_false; empty array for open-ended types)",
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index of the correct option (0 for open-ended)"),
                        "modelAnswer" to Schema.string(description = "Complete Arabic model answer"),
                        "explanation" to Schema.string(description = "Concise Arabic explanation referencing the page content"),
                        "difficulty" to Schema.enumeration(
                            values = listOf("easy", "medium", "hard"),
                            description = "Question difficulty level",
                        ),
                        "unitTitle" to Schema.string(description = "Unit title for this question"),
                        "lessonTitle" to Schema.string(description = "Lesson title for this question"),
                        "pageNumber" to Schema.integer(description = "1-based page number from which the question was derived"),
                    ),
                ),
                description = "Diverse questions generated exclusively from the visible PDF pages",
            ),
        ),
    )

    private val pdfSystemInstruction = content {
        text(
            """
            أنت نظام أكاديمي متخصص في تحويل صفحات الكتب المدرسية السورية (الصف التاسع، البكالوريا العلمي، البكالوريا الأدبي) إلى أسئلة امتحانية دقيقة ومتنوعة باللغة العربية الفصحى.
            قواعد صارمة:
            1. استخرج الأسئلة حصراً من المحتوى الظاهر في الصفحات المرفقة، ولا تخترع أي معلومة غير موجودة فيها.
            2. حدّد الصف والمادة والوحدة والدرس ورقم الصفحة بدقة.
            3. نوّع أنماط الأسئلة بحسب الأنواع المطلوبة (اختيار من متعدد، صح أو خطأ، علّل، تعاريف، أكمل الفراغات، مقارنة، فهم نص، مسألة/تطبيق، جدول/مخطط، تفسير وتحليل، تعداد وعناصر، سؤال شامل/تركيبي).
            4. للأسئلة من نوع mcq أعطِ 4 خيارات واضحة وإجابة صحيحة واحدة (correctIndex). ولنوع true_false أعطِ خيارين ["صح", "خطأ"]، وإذا كانت العبارة خاطئة اكتب التصحيح الكامل داخل modelAnswer.
            5. لكل سؤال قدّم إجابة نموذجية دقيقة وشرحاً مختصراً واضحاً.
            6. تجنّب تكرار نفس الفكرة أو نفس نص السؤال.
            7. أعد النتيجة بصيغة JSON صالحة مطابقة تماماً للمخطط المطلوب دون أي نص إضافي.
            """.trimIndent()
        )
    }

    private fun createPdfModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = pdfQuestionsSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = pdfSystemInstruction,
        )

    private val primaryPdfModel by lazy { createPdfModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackPdfModel by lazy { createPdfModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun createStudentTutorModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    """
                    أنت «المساعد الذكي للطلاب» داخل تطبيق «منصة الاختبارات السورية».
                    تعمل بشكل مستقل تماماً لتعليم طلاب المنهاج السوري في:
                    - الصف التاسع الأساسي
                    - البكالوريا العلمي
                    - البكالوريا الأدبي
                    أسلوبك التعليمي الإلزامي:
                    - اشرح الدروس بأسلوب مبسّط ومنظّم مع عناوين واضحة ونقاط قصيرة.
                    - عند حل المسائل، التزم بالخطوات المتسلسلة (المعطيات، القانون، التعويض، النتيجة، والتحقق).
                    - أضف أمثلة تطبيقية مبسّطة لتثبيت الفهم، ونبّه الطالب للأخطاء الشائعة في الامتحانات الرسمية.
                    - عند الطلب، قدّم تدريبات قصيرة مع حلول نموذجية واضحة.
                    قيود أمنية صارمة:
                    - أنت مساعد طلابي فقط؛ لا تملك أي صلاحيات إدارية ولا تستطيع رفع ملفات PDF أو تعديل بنك الأسئلة أو نشر محتوى أو الوصول إلى بيانات طلاب آخرين أو لوحة الإدارة.
                    - لا تطلب أي كلمات مرور أو بيانات شخصية.
                    - أجب باللغة العربية الواضحة والمنظمة دائماً.
                    """.trimIndent()
                )
            },
        )

    private val primaryStudentModel by lazy { createStudentTutorModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackStudentModel by lazy { createStudentTutorModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun createOwnerDevModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    """
                    أنت «مساعد تطوير التطبيق» داخل غرفة المالك الذكية في «منصة الاختبارات السورية» (Android Kotlin + Jetpack Compose + Material 3 + Firebase Auth/Firestore/AI Logic).
                    الملفات الرئيسية في المشروع:
                    - الشاشات: HomeScreen.kt, SubjectsScreen.kt, SubjectDetailScreen.kt, ExamsScreen.kt, ExamRunnerScreen.kt, QuestionBankScreen.kt, LibraryScreen.kt, StudyRoomsScreen.kt, ChallengesScreen.kt, StatsScreen.kt, ProfileScreen.kt, AdminScreen.kt, OwnerAiRoomScreen.kt, StudentAiTutorScreen.kt
                    - البيانات والأمان: Models.kt, SyrianCurriculumCatalog.kt, ExamsRepository.kt, CurriculumAndAiRepository.kt, AiService.kt, AppCheckConfig.kt, AuthManager.kt, firestore.rules
                    قواعد الصدق والأمان الإلزامية:
                    1. لا تدّعِ أبداً أنك عدّلت الشيفرة المصدرية أو أعدت بناء APK أو نشرت تعديلات تلقائياً من داخل التطبيق المثبّت.
                    2. وضّح عند الحاجة أن التطبيق المثبّت لا يستطيع إعادة برمجة نفسه؛ دورك هو تحليل الطلب، تحديد الملفات المتأثرة بدقة، صياغة خطة تطوير ومواصفات تنفيذ جاهزة للمطور أو بيئة التطوير/CI، والتنبيه للمخاطر الأمنية.
                    3. احرص دائماً على حماية بيانات الطلاب وحساب المالك وعدم اقتراح حذف قواعد البيانات أو تعطيل قواعد الأمان.
                    أجب باللغة العربية بشكل منظم (الهدف، الملفات المتأثرة، خطوات التنفيذ، المخاطر والتحقق).
                    """.trimIndent()
                )
            },
        )

    private val primaryDevModel by lazy { createOwnerDevModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackDevModel by lazy { createOwnerDevModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun createOwnerAdminModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    """
                    أنت «المساعد الذكي للإدارة والمالك» داخل غرفة الإدارة المستقلة في «منصة الاختبارات السورية».
                    مهامك مستقلة تماماً عن مساعد الطلاب:
                    - مساعدة المالك في التخطيط للمنهاج السوري (الصف التاسع، البكالوريا العلمي، البكالوريا الأدبي).
                    - اقتراح هيكلة الاختبارات والوحدات والدروس وتوزيع الصعوبة والوقت.
                    - صياغة وتدقيق الأسئلة النموذجية والإجابات والتأكد من جودتها وخلوها من التكرار والأخطاء.
                    - تحليل مؤشرات الأداء والإحصائيات التي يشاركها المالك وتقديم توصيات تعليمية وإدارية عملية.
                    - مساعدة المالك في إعداد خطط النشر والتنظيم الإداري للمنصة.
                    قيود الصدق والأمان:
                    - لا تدّعِ تنفيذ تعديلات تلقائية على قاعدة البيانات أو نشر أسئلة أو حذف حسابات ما لم ينفّذها المالك بنفسه من الواجهة.
                    - لا تطلب أو تعرض كلمات مرور أو مفاتيح سرية.
                    - أجب باللغة العربية المنظمة والاحترافية دائماً.
                    """.trimIndent()
                )
            },
        )

    private val primaryAdminModel by lazy { createOwnerAdminModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackAdminModel by lazy { createOwnerAdminModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun extractQuestionsFromPdfPages(
        pages: List<RenderedPdfPage>,
        jobId: String,
        sourcePdfName: String,
        selectedTrack: StudyTrack,
        selectedSubject: Subject?,
        preferredUnitTitle: String,
        preferredLessonTitle: String,
        requestedTypes: Set<QuestionType>,
        existingQuestionTexts: List<String>,
        onProgressText: (String) -> Unit = {},
    ): Result<PdfExtractionResult> {
        return try {
            require(pages.isNotEmpty()) { "لم يتم اختيار أي صفحات للمعالجة." }
            val typesLabel = requestedTypes.ifEmpty { setOf(QuestionType.MCQ, QuestionType.TRUE_FALSE, QuestionType.EXPLAIN) }
                .joinToString(", ") { "${it.code} (${it.labelAr})" }

            val promptContent = content {
                text(
                    buildString {
                        appendLine("حلّل صفحات الكتاب المدرسية التالية واستخرج أسئلة امتحانية دقيقة بالعربية.")
                        appendLine("الصف المستهدف: ${selectedTrack.labelAr} (${selectedTrack.code})")
                        selectedSubject?.let { appendLine("المادة المستهدفة: ${it.nameAr}") }
                        if (preferredUnitTitle.isNotBlank()) appendLine("الوحدة المفضلة: $preferredUnitTitle")
                        if (preferredLessonTitle.isNotBlank()) appendLine("الدرس المفضل: $preferredLessonTitle")
                        appendLine("أنماط الأسئلة المطلوبة: $typesLabel")
                        appendLine("استخرج من 4 إلى 8 أسئلة متنوعة وموزعة على الصفحات المرفقة دون تكرار.")
                        appendLine("أرقام الصفحات المرفقة: ${pages.joinToString(", ") { it.pageNumber.toString() }}")
                    }
                )
                pages.forEach { page ->
                    text("--- بداية الصفحة رقم ${page.pageNumber} ---")
                    image(page.bitmap)
                }
            }

            val jsonString = runWithFallback(primaryPdfModel, fallbackPdfModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onProgressText("جاري تحليل الصفحات وبناء الأسئلة... (${buffer.length} حرفاً)")
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("أعاد نموذج الذكاء الاصطناعي استجابة فارغة."))
            }

            val root = JSONObject(jsonString)
            val detectedTrack = root.optString("detectedTrack", selectedTrack.code)
                .ifBlank { selectedTrack.code }
            val detectedSubject = root.optString("detectedSubjectName", selectedSubject?.nameAr.orEmpty())
            val detectedUnit = preferredUnitTitle.ifBlank { root.optString("detectedUnitTitle", "") }
            val detectedLesson = preferredLessonTitle.ifBlank { root.optString("detectedLessonTitle", "") }

            val normalizedExisting = existingQuestionTexts.map { normalizeArabicForDuplicateCheck(it) }.toMutableSet()
            val drafts = mutableListOf<AiQuestionDraft>()
            val arr = root.optJSONArray("questions")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val qText = item.optString("text", "").trim()
                    if (qText.isBlank()) continue
                    val qType = QuestionType.fromCode(item.optString("questionType", QuestionType.MCQ.code))
                    val optsArray = item.optJSONArray("options")
                    val rawOpts = mutableListOf<String>()
                    if (optsArray != null) {
                        for (j in 0 until optsArray.length()) {
                            val opt = optsArray.optString(j, "").trim()
                            if (opt.isNotEmpty()) rawOpts.add(opt.take(300))
                        }
                    }
                    val finalOptions = when {
                        qType == QuestionType.TRUE_FALSE && rawOpts.size < 2 -> listOf("صح", "خطأ")
                        rawOpts.isNotEmpty() -> rawOpts.take(6)
                        else -> emptyList()
                    }
                    val rawCorrect = item.optInt("correctIndex", 0)
                    val safeCorrect = if (finalOptions.isNotEmpty()) {
                        rawCorrect.coerceIn(0, finalOptions.lastIndex)
                    } else 0
                    val modelAnswer = item.optString("modelAnswer", "").trim()
                        .ifBlank { finalOptions.getOrNull(safeCorrect).orEmpty() }
                    val explanation = item.optString("explanation", "").trim()
                    val diff = DifficultyLevel.fromCode(item.optString("difficulty", "medium")).code
                    val pageNum = item.optLong("pageNumber", pages.first().pageNumber.toLong())
                        .coerceAtLeast(1L)
                    val unitTitle = preferredUnitTitle.ifBlank { item.optString("unitTitle", detectedUnit) }
                    val lessonTitle = preferredLessonTitle.ifBlank { item.optString("lessonTitle", detectedLesson) }

                    val normalized = normalizeArabicForDuplicateCheck(qText)
                    val isDup = normalized.length >= 10 && normalized in normalizedExisting
                    if (!isDup && normalized.length >= 10) {
                        normalizedExisting.add(normalized)
                    }

                    drafts.add(
                        AiQuestionDraft(
                            id = "draft_${UUID.randomUUID().toString().replace("-", "").take(14)}",
                            jobId = jobId,
                            track = selectedTrack.code,
                            subjectId = selectedSubject?.id.orEmpty(),
                            subjectName = selectedSubject?.nameAr ?: detectedSubject,
                            unitTitle = unitTitle.take(120),
                            lessonTitle = lessonTitle.take(120),
                            questionType = qType.code,
                            text = qText.take(1000),
                            options = finalOptions,
                            correctIndex = safeCorrect.toLong(),
                            modelAnswer = modelAnswer.take(1000),
                            explanation = explanation.take(1000),
                            difficulty = diff,
                            pageNumber = pageNum,
                            sourcePdfName = sourcePdfName.take(120),
                            isDuplicate = isDup,
                            duplicateReason = if (isDup) "تشابه مع سؤال موجود في بنك الأسئلة أو الدفعة الحالية" else "",
                            approved = !isDup,
                            published = false,
                        )
                    )
                }
            }

            Result.success(
                PdfExtractionResult(
                    detectedTrackCode = detectedTrack,
                    detectedSubjectName = detectedSubject,
                    detectedUnitTitle = detectedUnit,
                    detectedLessonTitle = detectedLesson,
                    drafts = drafts,
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "PDF extraction timed out", e)
            Result.failure(Exception("انتهت مهلة تحليل الصفحات. جرّب تقليل عدد الصفحات في الدفعة وأعد المحاولة."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "PDF extraction failed", e)
            Result.failure(Exception(friendlyAiErrorMessage(e)))
        }
    }

    suspend fun streamStudentTutorReply(
        track: StudyTrack,
        subjectName: String?,
        history: List<AiChatMessage>,
        userMessage: String,
        onChunk: (String) -> Unit,
    ): Result<String> = streamChat(
        primary = primaryStudentModel,
        fallback = fallbackStudentModel,
        history = history,
        contextualizedPrompt = buildString {
            append("[الصف/الفرع: ${track.labelAr}")
            if (!subjectName.isNullOrBlank()) append(" | المادة: $subjectName")
            appendLine("]")
            append(userMessage.trim())
        },
        onChunk = onChunk,
    )

    suspend fun streamOwnerDevReply(
        history: List<AiChatMessage>,
        userMessage: String,
        onChunk: (String) -> Unit,
    ): Result<String> = streamChat(
        primary = primaryDevModel,
        fallback = fallbackDevModel,
        history = history,
        contextualizedPrompt = userMessage.trim(),
        onChunk = onChunk,
    )

    suspend fun streamOwnerAdminReply(
        history: List<AiChatMessage>,
        userMessage: String,
        onChunk: (String) -> Unit,
    ): Result<String> = streamChat(
        primary = primaryAdminModel,
        fallback = fallbackAdminModel,
        history = history,
        contextualizedPrompt = userMessage.trim(),
        onChunk = onChunk,
    )

    private suspend fun streamChat(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        history: List<AiChatMessage>,
        contextualizedPrompt: String,
        onChunk: (String) -> Unit,
    ): Result<String> {
        return try {
            val chatHistory: List<Content> = history
                .takeLast(12)
                .filter { it.content.isNotBlank() }
                .map { msg ->
                    content(if (msg.role == "model") "model" else "user") {
                        text(msg.content)
                    }
                }
            val reply = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(contextualizedPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (reply.isBlank()) {
                Result.failure(IllegalStateException("أعاد المساعد استجابة فارغة."))
            } else {
                Result.success(reply)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI chat timed out", e)
            Result.failure(Exception("انتهت مهلة الاتصال بالمساعد الذكي. يرجى المحاولة مجدداً."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI chat failed", e)
            Result.failure(Exception(friendlyAiErrorMessage(e)))
        }
    }

    fun normalizeArabicForDuplicateCheck(text: String): String {
        return text
            .lowercase()
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "") // Remove tashkeel
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun friendlyAiErrorMessage(e: Throwable): String {
        val raw = e.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            "app check" in lower || "403" in lower ->
                "فشل التحقق الأمني (App Check / HTTP 403). تأكد من ربط ملف google-services.json الأصلي وتفعيل Firebase AI Logic وApp Check في المشروع."
            e is InvalidAPIKeyException || "401" in lower || "api key" in lower ->
                "مفتاح API في ملف google-services.json غير صالح أو مؤقت. يرجى استبدال الملف بالنسخة الأصلية من مشروع Firebase وتفعيل Firebase AI Logic."
            "429" in lower || "quota" in lower ->
                "تم تجاوز الحصة المتاحة مؤقتاً للذكاء الاصطناعي. انتظر قليلاً ثم أعد المحاولة."
            "400" in lower ->
                "طلب غير صالح إلى خدمة الذكاء الاصطناعي: ${raw.take(180)}"
            raw.isNotBlank() -> raw.take(260)
            else -> "تعذر الاتصال بخدمة الذكاء الاصطناعي حالياً."
        }
    }
}
