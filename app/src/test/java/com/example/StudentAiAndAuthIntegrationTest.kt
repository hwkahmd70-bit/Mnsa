package com.example

import com.example.data.ADMIN_EMAIL
import com.example.data.AdminAccessPolicy
import com.example.data.AdminAccessState
import com.example.data.AiChatMessage
import com.example.data.AiService
import com.example.data.AiStreamState
import com.example.data.FirebaseBootstrap
import com.example.data.StudyTrack
import com.example.data.SyrianCurriculumCatalog
import com.example.ui.StudentAiBackend
import com.example.ui.StudentAiHistoryStore
import com.example.ui.StudentAiSessionMode
import com.example.ui.StudentAiTutorViewModel
import com.example.ui.auth.GoogleAuthDiagnostics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(ExperimentalCoroutinesApi::class)
class StudentAiAndAuthIntegrationTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- 1. Independent Auth Diagnostics Tests ---

    @Test
    fun placeholderApiKeyAndReadinessAreAccuratelyDetected() {
        assertTrue(FirebaseBootstrap.isPlaceholderApiKey("AIzaSyDummyKeyForBuildOnly1234567890"))
        assertTrue(FirebaseBootstrap.isPlaceholderApiKey(""))
        assertTrue(FirebaseBootstrap.isPlaceholderApiKey("placeholder-key"))
        assertFalse(FirebaseBootstrap.isPlaceholderApiKey("AIzaSyRealFirebaseConfigKeyExample98765"))

        val dummyReadiness = FirebaseBootstrap.FirebaseAuthReadiness(
            packageName = "com.aistudio.syrianexams.qmktxr",
            projectId = "gen-lang-client-0901388181",
            hasAppId = true,
            hasApiKey = true,
            hasWebClientId = false,
            isPlaceholderConfig = true,
            playServicesStatus = "SUCCESS (0)",
        )
        assertFalse(dummyReadiness.isGoogleSignInReady)
        assertFalse(dummyReadiness.isAiLogicConfigReady)
        val issue = GoogleAuthDiagnostics.describeReadinessIssue(dummyReadiness)
        assertTrue(issue != null && issue.contains("وهمي") && issue.contains("com.aistudio.syrianexams.qmktxr"))
    }

    @Test
    fun firebaseAuthAndCredentialErrorsMapToSpecificArabicMessages() {
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_INVALID_API_KEY", null)
                .contains("google-services.json")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_APP_NOT_AUTHORIZED", null)
                .contains("SHA-1")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_TOO_MANY_REQUESTS", null)
                .contains("متكررة")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", null)
                .contains("طريقة تسجيل دخول أخرى")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeCredentialException("Developer error 10: SHA-1 mismatch")
                .contains("OAuth")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeCredentialException("missing default_web_client_id")
                .contains("default_web_client_id")
        )
    }

    // --- 2. Independent Student AI Tutor Tests ---

    @Test
    fun studentAiWorksStandaloneWithoutAuthOrDatabase() = runTest {
        var capturedTrack: StudyTrack? = null
        var capturedSubject: String? = null
        val backend = StudentAiBackend { track, subjectName, _, _, onChunk ->
            capturedTrack = track
            capturedSubject = subjectName
            onChunk("الخطوة 1: المعطيات")
            onChunk("الخطوة 1: المعطيات\nالخطوة 2: الحل = 6")
            Result.success("الخطوة 1: المعطيات\nالخطوة 2: الحل = 6")
        }

        val vm = StudentAiTutorViewModel(
            historyStore = null,
            userId = null,
            initialTrack = StudyTrack.GRADE_9,
            initialSubjectName = "الرياضيات",
            aiBackend = backend,
        )

        assertEquals(StudentAiSessionMode.STANDALONE, vm.sessionMode)
        assertEquals(StudyTrack.GRADE_9, vm.selectedTrack.value)
        assertEquals("الرياضيات", vm.selectedSubjectName.value)

        vm.sendMessage("حل معادلة من الدرجة الأولى")
        advanceUntilIdle()

        assertEquals(StudyTrack.GRADE_9, capturedTrack)
        assertEquals("الرياضيات", capturedSubject)
        assertEquals(2, vm.messages.value.size)
        assertEquals("user", vm.messages.value[0].role)
        assertEquals("model", vm.messages.value[1].role)
        assertEquals(AiService.ROLE_STUDENT_TUTOR, vm.messages.value[1].assistantMode)
        assertEquals(AiStreamState.Idle, vm.streamState.value)
    }

    @Test
    fun switchingTrackResetsSubjectIfNotInNewSyrianCurriculumTrack() = runTest {
        val vm = StudentAiTutorViewModel(
            historyStore = null,
            userId = null,
            initialTrack = StudyTrack.BAC_SCI,
            initialSubjectName = "الفيزياء",
            aiBackend = StudentAiBackend { _, _, _, _, _ -> Result.success("ok") },
        )

        // Physics exists in BAC_SCI, not in BAC_LIT
        vm.selectTrack(StudyTrack.BAC_LIT)
        assertEquals(StudyTrack.BAC_LIT, vm.selectedTrack.value)
        assertNull(vm.selectedSubjectName.value)

        // Arabic exists in both BAC_LIT and GRADE_9
        vm.selectSubject("اللغة العربية")
        vm.selectTrack(StudyTrack.GRADE_9)
        assertEquals("اللغة العربية", vm.selectedSubjectName.value)

        assertTrue(SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.GRADE_9).isNotEmpty())
        assertTrue(SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.BAC_SCI).isNotEmpty())
        assertTrue(SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.BAC_LIT).isNotEmpty())
    }

    @Test
    fun brokenAuthOrFirestoreHistoryNeverBlocksStudentAiResponse() = runTest {
        val failingStore = object : StudentAiHistoryStore {
            override fun observeMessages(userId: String): Flow<List<AiChatMessage>> = flow {
                throw IllegalStateException("Auth/Firestore unavailable")
            }

            override suspend fun appendMessage(
                userId: String,
                role: String,
                content: String,
                track: StudyTrack,
                subjectName: String,
            ): Result<Unit> {
                throw IllegalStateException("Permission denied")
            }

            override suspend fun clearMessages(userId: String): Result<Unit> {
                throw IllegalStateException("Offline")
            }
        }

        val vm = StudentAiTutorViewModel(
            historyStore = failingStore,
            userId = "student_uid_01",
            initialTrack = StudyTrack.BAC_SCI,
            initialSubjectName = "الكيمياء",
            aiBackend = StudentAiBackend { _, _, _, _, onChunk ->
                onChunk("شرح مبسّط للتوازن الكيميائي")
                Result.success("شرح مبسّط للتوازن الكيميائي")
            },
        )

        vm.sendMessage("اشرح التوازن الكيميائي مع مثال")
        advanceUntilIdle()

        assertEquals(2, vm.messages.value.size)
        assertEquals("شرح مبسّط للتوازن الكيميائي", vm.messages.value[1].content)
        assertEquals(AiStreamState.Idle, vm.streamState.value)

        // Clearing also survives failing store
        vm.clearConversation()
        advanceUntilIdle()
        assertTrue(vm.messages.value.isEmpty())
    }

    @Test
    fun aiErrorPropagatesHonestlyAndRetryRecoversWithoutDuplicates() = runTest {
        var attempt = 0
        val backend = StudentAiBackend { _, _, _, _, _ ->
            attempt++
            if (attempt == 1) {
                Result.failure(Exception("API key not valid"))
            } else {
                Result.success("نجح الشرح في المحاولة الثانية")
            }
        }

        val vm = StudentAiTutorViewModel(
            historyStore = null,
            userId = null,
            aiBackend = backend,
        )

        vm.sendMessage("اشرح النواس المرن")
        advanceUntilIdle()

        assertTrue(vm.streamState.value is AiStreamState.Error)
        assertEquals("اشرح النواس المرن", vm.lastFailedPrompt.value)
        assertEquals(1, vm.messages.value.size)

        vm.retryLastMessage()
        advanceUntilIdle()

        assertEquals(2, attempt)
        assertEquals(2, vm.messages.value.size)
        assertEquals("نجح الشرح في المحاولة الثانية", vm.messages.value[1].content)
        assertNull(vm.lastFailedPrompt.value)
        assertEquals(AiStreamState.Idle, vm.streamState.value)
    }

    // --- 3. Combined Role Separation & Owner Protection ---

    @Test
    fun studentAndOwnerSystemsStayStrictlySeparated() = runTest {
        // Student cannot enter Owner Portal even with verified email
        val studentAccess = AdminAccessPolicy.evaluate("student@syria.edu", true, hasServerAdminDoc = false)
        assertTrue(studentAccess is AdminAccessState.Denied)

        // Unverified owner email is blocked
        val unverifiedOwner = AdminAccessPolicy.evaluate(ADMIN_EMAIL, false, hasServerAdminDoc = false)
        assertTrue(unverifiedOwner is AdminAccessState.Denied)

        // Verified owner email OR server admin doc is authorized
        val verifiedOwner = AdminAccessPolicy.evaluate(ADMIN_EMAIL, true, hasServerAdminDoc = false)
        assertTrue(verifiedOwner is AdminAccessState.Authorized)

        // Student AI remains completely unaffected and isolated from owner role
        val vm = StudentAiTutorViewModel(
            historyStore = null,
            userId = null,
            aiBackend = StudentAiBackend { _, _, _, _, _ -> Result.success("مساعدة طلابية فقط") },
        )
        vm.sendMessage("أعطني ملخصاً في الفيزياء")
        advanceUntilIdle()
        assertEquals(AiService.ROLE_STUDENT_TUTOR, vm.messages.value.last().assistantMode)
    }
}
