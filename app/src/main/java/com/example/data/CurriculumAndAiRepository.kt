package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Additive repository for:
 * - Official Syrian curriculum taxonomy (Units & Lessons) with ZERO fake questions
 * - Owner-only PDF import jobs & AI question drafts review/publish pipeline
 * - Per-user isolated Student AI Tutor message history
 */
class CurriculumAndAiRepository(private val db: FirebaseFirestore) {

    private val boundAuth: FirebaseAuth?
        get() = try {
            FirebaseAuth.getInstance(db.app)
        } catch (_: Throwable) {
            FirebaseBootstrap.safeGetAuth()
        }

    private fun requireUserId(): String {
        val uid = boundAuth?.currentUser?.uid
        check(!uid.isNullOrBlank()) { "يجب تسجيل الدخول بحساب Google أولاً." }
        return uid
    }

    @Volatile
    var serverVerifiedAdmin: Boolean = false

    private fun isCurrentUserAdmin(): Boolean {
        val user = boundAuth?.currentUser ?: return false
        if (serverVerifiedAdmin) return true
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    private fun reportError(error: Throwable, operation: OperationType, path: String?): String =
        handleFirestoreError(error, operation, path, authInstance = boundAuth)

    private fun <T> Flow<T>.logErrors(
        expectedUid: String,
        operation: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val root = fsError ?: (error as? Exception)
        if (root != null && boundAuth?.currentUser?.uid == expectedUid) {
            reportError(root, operation, path)
        }
        throw error
    }

    // --- Units & Lessons ---
    fun observeUnits(userId: String, isAdmin: Boolean): Flow<List<CurriculumUnit>> = flow {
        val base = db.collection("units")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CurriculumUnit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CurriculumUnit> { it.orderIndex }.thenBy { it.title })
                }
                .logErrors(userId, OperationType.LIST, "units")
        )
    }

    fun observeLessons(userId: String, isAdmin: Boolean): Flow<List<CurriculumLesson>> = flow {
        val base = db.collection("lessons")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(CurriculumLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CurriculumLesson> { it.orderIndex }.thenBy { it.title })
                }
                .logErrors(userId, OperationType.LIST, "lessons")
        )
    }

    /**
     * Adds all missing official Syrian subjects, units, and lessons WITHOUT inventing fake questions
     * and WITHOUT deleting or overwriting existing user data, exams, or questions.
     */
    suspend fun syncFullCurriculumTaxonomy(): Result<Int> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "هذه العملية مخصصة للمالك فقط." }

            val existingSubjects = db.collection("subjects").get().await().documents.map { it.id }.toSet()
            val existingUnits = db.collection("units").get().await().documents.map { it.id }.toSet()
            val existingLessons = db.collection("lessons").get().await().documents.map { it.id }.toSet()

            var writeOps = 0
            val pendingBatchWrites = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()

            SyrianCurriculumCatalog.allSubjects.forEach { subj ->
                if (subj.id !in existingSubjects) {
                    pendingBatchWrites.add(
                        db.collection("subjects").document(subj.id) to mapOf(
                            "nameAr" to subj.nameAr,
                            "track" to subj.track,
                            "iconKey" to subj.iconKey,
                            "colorHex" to subj.colorHex,
                            "questionCount" to 0L,
                            "examCount" to 0L,
                            "orderIndex" to subj.orderIndex,
                            "published" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    writeOps++
                }
                subj.units.forEachIndexed { uIdx, unit ->
                    if (unit.id !in existingUnits) {
                        pendingBatchWrites.add(
                            db.collection("units").document(unit.id) to mapOf(
                                "subjectId" to subj.id,
                                "subjectName" to subj.nameAr,
                                "track" to subj.track,
                                "title" to unit.title,
                                "orderIndex" to (uIdx + 1).toLong(),
                                "published" to true,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        writeOps++
                    }
                    unit.lessons.forEachIndexed { lIdx, lessonTitle ->
                        val lessonId = "${unit.id}_l${lIdx + 1}"
                        if (lessonId !in existingLessons) {
                            pendingBatchWrites.add(
                                db.collection("lessons").document(lessonId) to mapOf(
                                    "unitId" to unit.id,
                                    "unitTitle" to unit.title,
                                    "subjectId" to subj.id,
                                    "subjectName" to subj.nameAr,
                                    "track" to subj.track,
                                    "title" to lessonTitle,
                                    "orderIndex" to (lIdx + 1).toLong(),
                                    "published" to true,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            writeOps++
                        }
                    }
                }
            }

            // Commit in safe chunks of 400 (Firestore batch limit is 500)
            pendingBatchWrites.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, payload) -> batch.set(ref, payload, SetOptions.merge()) }
                batch.commit().await()
            }
            Result.success(writeOps)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, "curriculum_taxonomy")
            Result.failure(e)
        }
    }

    // --- Owner-only PDF Import Jobs ---
    fun observePdfImportJobs(userId: String): Flow<List<PdfImportJob>> = flow {
        emitAll(
            db.collection("pdf_imports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PdfImportJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .logErrors(userId, OperationType.LIST, "pdf_imports")
        )
    }

    suspend fun upsertPdfImportJob(job: PdfImportJob): Result<String> {
        val docId = job.id.ifBlank { "pdf_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
        val path = "pdf_imports/$docId"
        return try {
            val uid = requireUserId()
            check(isCurrentUserAdmin()) { "هذه العملية مخصصة للمالك فقط." }
            val ref = db.collection("pdf_imports").document(docId)
            val snap = ref.get().await()
            val payload = mutableMapOf<String, Any>(
                "fileName" to job.fileName.trim().ifBlank { "document.pdf" }.take(140),
                "track" to job.track,
                "subjectId" to job.subjectId.take(128),
                "subjectName" to job.subjectName.take(80),
                "totalPages" to job.totalPages.coerceIn(0L, 5000L),
                "lastProcessedPage" to job.lastProcessedPage.coerceIn(0L, 5000L),
                "generatedDraftCount" to job.generatedDraftCount.coerceIn(0L, 50000L),
                "publishedCount" to job.publishedCount.coerceIn(0L, 50000L),
                "status" to job.status.take(32),
                "lastError" to job.lastError.take(400),
                "createdByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!snap.exists()) {
                payload["createdAt"] = FieldValue.serverTimestamp()
            }
            ref.set(payload, SetOptions.merge()).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Owner-only AI Drafts ---
    fun observeAiDrafts(userId: String): Flow<List<AiQuestionDraft>> = flow {
        emitAll(
            db.collection("ai_drafts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AiQuestionDraft::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.published }
                        .sortedWith(compareBy<AiQuestionDraft> { it.pageNumber }.thenBy { it.createdAt?.seconds ?: 0L })
                }
                .logErrors(userId, OperationType.LIST, "ai_drafts")
        )
    }

    suspend fun saveAiDrafts(drafts: List<AiQuestionDraft>): Result<Int> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "هذه العملية مخصصة للمالك فقط." }
            drafts.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { d ->
                    val id = d.id.ifBlank { "draft_${UUID.randomUUID().toString().replace("-", "").take(14)}" }
                    val ref = db.collection("ai_drafts").document(id)
                    batch.set(
                        ref,
                        mapOf(
                            "jobId" to d.jobId.take(128),
                            "track" to d.track,
                            "subjectId" to d.subjectId.take(128),
                            "subjectName" to d.subjectName.take(80),
                            "unitTitle" to d.unitTitle.take(120),
                            "lessonTitle" to d.lessonTitle.take(120),
                            "questionType" to d.questionType,
                            "text" to d.text.take(1000),
                            "options" to d.options.take(6).map { it.take(300) },
                            "correctIndex" to d.correctIndex.coerceIn(0L, 5L),
                            "modelAnswer" to d.modelAnswer.take(1000),
                            "explanation" to d.explanation.take(1000),
                            "difficulty" to d.difficulty,
                            "pageNumber" to d.pageNumber.coerceIn(1L, 5000L),
                            "sourcePdfName" to d.sourcePdfName.take(140),
                            "isDuplicate" to d.isDuplicate,
                            "duplicateReason" to d.duplicateReason.take(200),
                            "approved" to d.approved,
                            "published" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(drafts.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, "ai_drafts")
            Result.failure(e)
        }
    }

    suspend fun deleteAiDraft(draftId: String): Result<Unit> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("ai_drafts").document(draftId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, "ai_drafts/$draftId")
            Result.failure(e)
        }
    }

    /**
     * Publishes ONLY owner-approved drafts into the exact matching subject/unit/lesson in `questions`,
     * ensuring zero cross-subject contamination and updating subject questionCount atomically.
     */
    suspend fun publishApprovedDrafts(
        drafts: List<AiQuestionDraft>,
        targetSubject: Subject,
    ): Result<Int> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "اعتماد ونشر الأسئلة مخصص للمالك فقط." }
            val toPublish = drafts.filter { it.approved && it.text.isNotBlank() }
            if (toPublish.isEmpty()) {
                return Result.failure(IllegalArgumentException("لم يتم تحديد أي مسودة صالحة للنشر."))
            }

            val batch = db.batch()
            toPublish.forEach { d ->
                val qId = "q_ai_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                val safeOpts = d.options.map { it.trim().take(300) }.filter { it.isNotEmpty() }.ifEmpty {
                    // Preserve open-ended questions safely in Firestore rule (2..6 options compat for exam engine)
                    listOf(d.modelAnswer.ifBlank { "راجع الإجابة النموذجية" }.take(300), "غير ذلك")
                }
                val safeCorrect = d.correctIndex.toInt().coerceIn(0, safeOpts.lastIndex)

                val unitId = if (d.unitTitle.isNotBlank()) {
                    "u_${targetSubject.id}_${d.unitTitle.hashCode().toUInt()}"
                } else ""
                val lessonId = if (d.lessonTitle.isNotBlank()) {
                    "l_${targetSubject.id}_${d.lessonTitle.hashCode().toUInt()}"
                } else ""

                batch.set(
                    db.collection("questions").document(qId),
                    mapOf(
                        "track" to targetSubject.track,
                        "subjectId" to targetSubject.id,
                        "subjectName" to targetSubject.nameAr,
                        "examId" to "",
                        "text" to d.text.trim().take(1000),
                        "options" to safeOpts,
                        "correctIndex" to safeCorrect.toLong(),
                        "explanation" to d.explanation.trim().take(1000),
                        "difficulty" to DifficultyLevel.fromCode(d.difficulty).code,
                        "topicTag" to d.lessonTitle.ifBlank { d.unitTitle }.take(80),
                        "unitId" to unitId.take(128),
                        "unitTitle" to d.unitTitle.take(120),
                        "lessonId" to lessonId.take(128),
                        "lessonTitle" to d.lessonTitle.take(120),
                        "questionType" to QuestionType.fromCode(d.questionType).code,
                        "modelAnswer" to d.modelAnswer.trim().take(1000),
                        "pageNumber" to d.pageNumber.coerceIn(0L, 5000L),
                        "sourcePdfName" to d.sourcePdfName.take(140),
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                if (d.id.isNotBlank()) {
                    batch.update(
                        db.collection("ai_drafts").document(d.id),
                        mapOf(
                            "published" to true,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }

            batch.update(
                db.collection("subjects").document(targetSubject.id),
                mapOf(
                    "questionCount" to FieldValue.increment(toPublish.size.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            batch.commit().await()
            Result.success(toPublish.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, "publish_ai_drafts")
            Result.failure(e)
        }
    }

    // --- Per-User Isolated Student AI Messages ---
    fun observeStudentAiMessages(userId: String): Flow<List<AiChatMessage>> = flow {
        val path = "users/$userId/student_ai_messages"
        emitAll(
            db.collection("users").document(userId).collection("student_ai_messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AiChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun appendStudentAiMessage(
        userId: String,
        role: String,
        content: String,
        track: StudyTrack,
        subjectName: String,
    ): Result<Unit> {
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "users/$userId/student_ai_messages/$msgId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId)
                .collection("student_ai_messages").document(msgId)
                .set(
                    mapOf(
                        "role" to if (role == "model") "model" else "user",
                        "content" to content.trim().take(4000),
                        "track" to track.code,
                        "subjectName" to subjectName.take(80),
                        "assistantMode" to "student_tutor",
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearStudentAiMessages(userId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val snap = db.collection("users").document(userId)
                .collection("student_ai_messages").get().await()
            snap.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, "users/$userId/student_ai_messages")
            Result.failure(e)
        }
    }

    // --- Global App Settings ---
    fun observeAppSettings(userId: String): Flow<AppSettings> = flow {
        val path = "app_settings/global"
        emitAll(
            db.collection("app_settings").document("global")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppSettings()
                    } else {
                        AppSettings()
                    }
                }
                .catch { e ->
                    if (e is CancellationException) throw e
                    emit(AppSettings())
                }
                .logErrors(userId, OperationType.GET, path)
        )
    }

    suspend fun updateShowCorrectAnswers(enabled: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(isCurrentUserAdmin()) { "هذا الإعداد مخصص للمالك فقط." }
            db.collection("app_settings").document("global")
                .set(
                    mapOf(
                        "showCorrectAnswersAfterExam" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            logAdminAction(
                action = "تحديث إعدادات الاختبارات",
                target = "إظهار الإجابات الصحيحة",
                details = if (enabled) "تم تفعيل إظهار الحلول بعد الاختبار" else "تم إخفاء الحلول بعد الاختبار",
                explicitUid = uid,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, "app_settings/global")
            Result.failure(e)
        }
    }

    // --- Immutable Admin Activity Logs ---
    fun observeAdminLogs(userId: String): Flow<List<AdminLog>> = flow {
        val path = "admin_logs"
        emitAll(
            db.collection("admin_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AdminLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .take(60)
                }
                .logErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun logAdminAction(
        action: String,
        target: String,
        details: String = "",
        explicitUid: String? = null,
    ): Result<Unit> {
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            val uid = explicitUid ?: requireUserId()
            check(isCurrentUserAdmin()) { "هذا السجل مخصص للمالك فقط." }
            db.collection("admin_logs").document(logId)
                .set(
                    mapOf(
                        "action" to action.trim().ifBlank { "عملية إدارية" }.take(80),
                        "target" to target.trim().take(140),
                        "details" to details.trim().take(400),
                        "actorUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.CREATE, "admin_logs/$logId")
            Result.failure(e)
        }
    }

    // --- Owner Room Real Analytics ---
    suspend fun fetchOwnerStats(): Result<OwnerStatsSummary> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "الإحصائيات الشاملة مخصصة للمالك فقط." }
            val usersSnap = db.collection("users").get().await()
            val users = usersSnap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.totalExamsTaken }
            val subjectsSnap = db.collection("subjects").get().await()
            val subjects = subjectsSnap.toObjects(Subject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val examsSnap = db.collection("exams").get().await()
            val questionsSnap = db.collection("questions").get().await()
            val questions = questionsSnap.toObjects(Question::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val usersByTrack = StudyTrack.entries.associate { t ->
                t.code to users.count { it.selectedTrack == t.code }
            }
            val qCountsMap = questions.groupingBy { it.subjectId }.eachCount()
            val qBySubject = subjects
                .map { s -> "${s.nameAr} (${StudyTrack.fromCode(s.track).shortLabelAr})" to (qCountsMap[s.id] ?: 0) }
                .sortedByDescending { it.second }

            Result.success(
                OwnerStatsSummary(
                    totalUsers = users.size,
                    activeStudents = users.count { it.totalExamsTaken > 0L },
                    totalExamsTaken = users.sumOf { it.totalExamsTaken }.toInt(),
                    totalQuestions = questions.size,
                    totalSubjects = subjects.size,
                    totalExams = examsSnap.size(),
                    usersByTrack = usersByTrack,
                    questionsBySubject = qBySubject,
                    students = users,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.LIST, "owner_stats")
            Result.failure(e)
        }
    }
}
