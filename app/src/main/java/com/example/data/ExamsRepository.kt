package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ExamsRepository(private val db: FirebaseFirestore) {

    internal val boundAuth: FirebaseAuth?
        get() = try {
            FirebaseAuth.getInstance(db.app)
        } catch (_: Throwable) {
            FirebaseBootstrap.safeGetAuth()
        }

    private fun reportError(
        exception: Throwable,
        operation: OperationType,
        path: String?,
    ): String = handleFirestoreError(exception, operation, path, authInstance = boundAuth)

    private fun requireUserId(): String {
        val uid = boundAuth?.currentUser?.uid
        check(!uid.isNullOrBlank()) { "يجب تسجيل الدخول بحساب Google أولاً." }
        return uid
    }

    @Volatile
    var serverVerifiedAdmin: Boolean = false

    fun isCurrentUserAdmin(): Boolean {
        val user = boundAuth?.currentUser ?: return false
        if (serverVerifiedAdmin) return true
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    /**
     * Read-only server-side admin verification against `/admins/{userId}` and verified owner email.
     * Client code can NEVER create or modify `/admins/{userId}` (blocked by firestore.rules).
     */
    suspend fun verifyServerAdminAccess(userId: String): AdminAccessState {
        val user = boundAuth?.currentUser
        if (user == null || user.uid != userId) {
            serverVerifiedAdmin = false
            return AdminAccessState.Denied("يرجى تسجيل الدخول بحساب المالك المعتمد أولاً.")
        }
        val hasServerAdminDoc = try {
            db.collection("admins").document(userId).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
        val result = AdminAccessPolicy.evaluate(
            email = user.email,
            isEmailVerified = user.isEmailVerified,
            hasServerAdminDoc = hasServerAdminDoc,
        )
        serverVerifiedAdmin = result is AdminAccessState.Authorized
        return result
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        expectedUid: String,
        operation: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val exceptionToLog = fsError ?: (error as? Exception)
        if (exceptionToLog != null && boundAuth?.currentUser?.uid == expectedUid) {
            reportError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(userId, OperationType.GET, path)
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String?,
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Mismatching authenticated user." }
            val ref = db.collection("users").document(userId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "طالب" }.take(80)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "selectedTrack" to StudyTrack.BAC_SCI.code,
                    "totalExamsTaken" to 0L,
                    "totalCorrect" to 0L,
                    "totalAnswered" to 0L,
                    "bestScorePercent" to 0L,
                    "streakDays" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                val cleanEmail = email?.trim().orEmpty()
                if (cleanEmail.isNotEmpty()) {
                    payload["email"] = cleanEmail.take(120)
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSelectedTrack(userId: String, track: StudyTrack): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Mismatching user." }
            db.collection("users").document(userId).update(
                mapOf(
                    "selectedTrack" to track.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Catalog Streams (aligned with firestore.rules `published == true` or Admin) ---
    fun observeSubjects(userId: String, isAdmin: Boolean): Flow<List<Subject>> = flow {
        val base = db.collection("subjects")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Subject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<Subject> { it.orderIndex }.thenBy { it.nameAr })
                }
                .logFirestoreErrors(userId, OperationType.LIST, "subjects")
        )
    }

    fun observeExams(userId: String, isAdmin: Boolean): Flow<List<Exam>> = flow {
        val base = db.collection("exams")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Exam::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.title }
                }
                .logFirestoreErrors(userId, OperationType.LIST, "exams")
        )
    }

    fun observeQuestions(userId: String, isAdmin: Boolean): Flow<List<Question>> = flow {
        val base = db.collection("questions")
        val query = if (isAdmin) base else base.whereEqualTo("published", true)
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Question::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(userId, OperationType.LIST, "questions")
        )
    }

    // --- Attempts & Bookmarks ---
    fun observeAttempts(userId: String): Flow<List<ExamAttempt>> = flow {
        val path = "users/$userId/attempts"
        emitAll(
            db.collection("users").document(userId).collection("attempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ExamAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    fun observeBookmarks(userId: String): Flow<List<Bookmark>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Bookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(userId, OperationType.LIST, path)
        )
    }

    suspend fun recordExamAttempt(
        userId: String,
        examId: String,
        examTitle: String,
        subjectId: String,
        subjectName: String,
        track: StudyTrack,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int,
        mode: String,
        wrongQuestionIds: List<String>,
        currentProfile: UserProfile?,
    ): Result<Unit> {
        val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val path = "users/$userId/attempts/$attemptId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Mismatching user." }
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeScore = score.coerceIn(0, safeTotal)
            val scorePercent = ((safeScore * 100) / safeTotal).coerceIn(0, 100)
            val safeDuration = durationSeconds.coerceIn(0, 14400)

            val batch = db.batch()
            val attemptRef = db.collection("users").document(userId)
                .collection("attempts").document(attemptId)

            val attemptPayload = mapOf(
                "examId" to examId.ifBlank { "practice" }.take(128),
                "examTitle" to examTitle.trim().ifBlank { "اختبار تدريبي" }.take(140),
                "subjectId" to subjectId.ifBlank { "general" }.take(128),
                "subjectName" to subjectName.trim().ifBlank { "عام" }.take(80),
                "track" to track.code,
                "score" to safeScore.toLong(),
                "totalQuestions" to safeTotal.toLong(),
                "scorePercent" to scorePercent.toLong(),
                "durationSeconds" to safeDuration.toLong(),
                "mode" to if (mode == "practice") "practice" else "timed",
                "wrongQuestionIds" to wrongQuestionIds.take(200),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            batch.set(attemptRef, attemptPayload)

            if (currentProfile != null) {
                val prevExams = currentProfile.totalExamsTaken
                val prevCorrect = currentProfile.totalCorrect
                val prevAnswered = currentProfile.totalAnswered
                val prevBest = currentProfile.bestScorePercent
                val newStreak = if (currentProfile.streakDays == 0L) 1L else currentProfile.streakDays + 1L
                val userRef = db.collection("users").document(userId)
                batch.update(
                    userRef,
                    mapOf(
                        "totalExamsTaken" to (prevExams + 1L),
                        "totalCorrect" to (prevCorrect + safeScore.toLong()),
                        "totalAnswered" to (prevAnswered + safeTotal.toLong()),
                        "bestScorePercent" to maxOf(prevBest, scorePercent.toLong()),
                        "streakDays" to newStreak.coerceAtMost(10000L),
                        "lastExamAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(
        userId: String,
        question: Question,
        currentlyBookmarked: Boolean,
    ): Result<Unit> {
        val docPath = "users/$userId/bookmarks/${question.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(question.id.isNotBlank())
            val ref = db.collection("users").document(userId)
                .collection("bookmarks").document(question.id)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "questionId" to question.id,
                        "subjectId" to question.subjectId.ifBlank { "general" }.take(128),
                        "subjectName" to question.subjectName.ifBlank { "عام" }.take(80),
                        "track" to question.track,
                        "questionText" to question.text.take(1000),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(
                e,
                if (currentlyBookmarked) OperationType.DELETE else OperationType.CREATE,
                docPath,
            )
            Result.failure(e)
        }
    }

    suspend fun deleteAttempt(userId: String, attemptId: String): Result<Unit> {
        val path = "users/$userId/attempts/$attemptId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId)
                .collection("attempts").document(attemptId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Operations ---
    suspend fun seedSyrianCurriculum(): Result<Int> {
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "هذه العملية مخصصة للمشرفين فقط." }
            val batch = db.batch()
            val qCountsBySubject = SyrianSeedData.questions.groupingBy { it.subjectId }.eachCount()
            val eCountsBySubject = SyrianSeedData.exams.groupingBy { it.subjectId }.eachCount()
            val qCountsByExam = SyrianSeedData.questions.groupingBy { it.examId }.eachCount()

            SyrianSeedData.subjects.forEach { s ->
                val ref = db.collection("subjects").document(s.id)
                batch.set(
                    ref,
                    mapOf(
                        "nameAr" to s.nameAr,
                        "track" to s.track,
                        "iconKey" to s.iconKey,
                        "colorHex" to s.colorHex,
                        "questionCount" to (qCountsBySubject[s.id] ?: 0).toLong(),
                        "examCount" to (eCountsBySubject[s.id] ?: 0).toLong(),
                        "orderIndex" to s.orderIndex,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            SyrianSeedData.exams.forEach { e ->
                val ref = db.collection("exams").document(e.id)
                batch.set(
                    ref,
                    mapOf(
                        "title" to e.title,
                        "description" to e.description,
                        "track" to e.track,
                        "subjectId" to e.subjectId,
                        "subjectName" to e.subjectName,
                        "durationMinutes" to e.durationMinutes,
                        "questionCount" to (qCountsByExam[e.id] ?: 0).toLong(),
                        "difficulty" to e.difficulty,
                        "yearLabel" to e.yearLabel,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            SyrianSeedData.questions.forEach { q ->
                val ref = db.collection("questions").document(q.id)
                batch.set(
                    ref,
                    mapOf(
                        "track" to q.track,
                        "subjectId" to q.subjectId,
                        "subjectName" to q.subjectName,
                        "examId" to q.examId,
                        "text" to q.text,
                        "options" to q.options,
                        "correctIndex" to q.correctIndex,
                        "explanation" to q.explanation,
                        "difficulty" to q.difficulty,
                        "topicTag" to q.topicTag,
                        "published" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.commit().await()
            val total = SyrianSeedData.subjects.size + SyrianSeedData.exams.size + SyrianSeedData.questions.size
            Result.success(total)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.WRITE, "curriculum_seed")
            Result.failure(e)
        }
    }

    suspend fun createSubject(
        nameAr: String,
        track: StudyTrack,
        iconKey: String,
        colorHex: String,
        orderIndex: Long,
        published: Boolean,
    ): Result<Unit> {
        val docId = "subj_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "subjects/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            val cleanName = nameAr.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 80) { "اسم المادة مطلوب." }
            db.collection("subjects").document(docId).set(
                mapOf(
                    "nameAr" to cleanName,
                    "track" to track.code,
                    "iconKey" to iconKey.take(32),
                    "colorHex" to if (colorHex.matches(Regex("^#[0-9a-fA-F]{6}$"))) colorHex else "#0F5C4D",
                    "questionCount" to 0L,
                    "examCount" to 0L,
                    "orderIndex" to orderIndex.coerceIn(0L, 1000L),
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun toggleSubjectPublished(subjectId: String, published: Boolean): Result<Unit> {
        val path = "subjects/$subjectId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("subjects").document(subjectId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSubject(subjectId: String): Result<Unit> {
        val path = "subjects/$subjectId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("subjects").document(subjectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createExam(
        title: String,
        description: String,
        subject: Subject,
        durationMinutes: Long,
        difficulty: DifficultyLevel,
        yearLabel: String,
        published: Boolean,
    ): Result<Unit> {
        val docId = "exam_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "exams/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 140) { "عنوان الاختبار مطلوب." }
            val batch = db.batch()
            batch.set(
                db.collection("exams").document(docId),
                mapOf(
                    "title" to cleanTitle,
                    "description" to description.trim().take(400),
                    "track" to subject.track,
                    "subjectId" to subject.id,
                    "subjectName" to subject.nameAr,
                    "durationMinutes" to durationMinutes.coerceIn(1L, 240L),
                    "questionCount" to 0L,
                    "difficulty" to difficulty.code,
                    "yearLabel" to yearLabel.trim().take(32),
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("subjects").document(subject.id),
                mapOf(
                    "examCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleExamPublished(examId: String, published: Boolean): Result<Unit> {
        val path = "exams/$examId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("exams").document(examId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(exam: Exam): Result<Unit> {
        val path = "exams/${exam.id}"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("exams").document(exam.id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createQuestion(
        subject: Subject,
        examId: String,
        text: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        difficulty: DifficultyLevel,
        topicTag: String,
        published: Boolean,
    ): Result<Unit> {
        val docId = "q_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "questions/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            val cleanText = text.trim()
            val cleanOptions = options.map { it.trim().take(300) }.filter { it.isNotEmpty() }
            require(cleanText.isNotEmpty() && cleanText.length <= 1000) { "نص السؤال مطلوب." }
            require(cleanOptions.size in 2..6) { "أدخل خيارين على الأقل." }
            val safeCorrect = correctIndex.coerceIn(0, cleanOptions.lastIndex)

            val batch = db.batch()
            batch.set(
                db.collection("questions").document(docId),
                mapOf(
                    "track" to subject.track,
                    "subjectId" to subject.id,
                    "subjectName" to subject.nameAr,
                    "examId" to examId.trim(),
                    "text" to cleanText,
                    "options" to cleanOptions,
                    "correctIndex" to safeCorrect.toLong(),
                    "explanation" to explanation.trim().take(1000),
                    "difficulty" to difficulty.code,
                    "topicTag" to topicTag.trim().take(80),
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("subjects").document(subject.id),
                mapOf(
                    "questionCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (examId.isNotBlank()) {
                batch.update(
                    db.collection("exams").document(examId),
                    mapOf(
                        "questionCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleQuestionPublished(questionId: String, published: Boolean): Result<Unit> {
        val path = "questions/$questionId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("questions").document(questionId).update(
                mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuestion(questionId: String): Result<Unit> {
        val path = "questions/$questionId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin())
            db.collection("questions").document(questionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
