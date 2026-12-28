package com.example

import com.example.data.ADMIN_EMAIL
import com.example.data.AdminAccessPolicy
import com.example.data.AdminAccessState
import com.example.data.AiService
import com.example.data.EntryPortal
import com.example.ui.auth.GoogleAuthDiagnostics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleSeparationAndAuthTest {

    @Test
    fun studentAccountIsStrictlyDeniedFromOwnerPortal() {
        val result = AdminAccessPolicy.evaluate(
            email = "student@example.com",
            isEmailVerified = true,
            hasServerAdminDoc = false,
        )
        assertTrue(result is AdminAccessState.Denied)
    }

    @Test
    fun unverifiedOwnerEmailIsBlockedUntilVerifiedOrRegisteredInAdmins() {
        val result = AdminAccessPolicy.evaluate(
            email = ADMIN_EMAIL,
            isEmailVerified = false,
            hasServerAdminDoc = false,
        )
        assertTrue(result is AdminAccessState.Denied)
    }

    @Test
    fun verifiedOwnerEmailIsAuthorizedForOwnerPortal() {
        val result = AdminAccessPolicy.evaluate(
            email = ADMIN_EMAIL.uppercase(),
            isEmailVerified = true,
            hasServerAdminDoc = false,
        )
        assertEquals(AdminAccessState.Authorized("verified_owner_email"), result)
    }

    @Test
    fun serverAdminRegistryDocGrantsOwnerAccessIndependentlyOfEmail() {
        val result = AdminAccessPolicy.evaluate(
            email = "recovery-owner@gmail.com",
            isEmailVerified = true,
            hasServerAdminDoc = true,
        )
        assertEquals(AdminAccessState.Authorized("firestore_admin_registry"), result)
    }

    @Test
    fun allFourAiAssistantRolesAreStrictlyIsolated() {
        assertEquals(4, AiService.isolatedRoles.size)
        assertNotEquals(AiService.ROLE_STUDENT_TUTOR, AiService.ROLE_OWNER_ADMIN)
        assertNotEquals(AiService.ROLE_STUDENT_TUTOR, AiService.ROLE_OWNER_DEV)
        assertNotEquals(AiService.ROLE_STUDENT_TUTOR, AiService.ROLE_PDF_EXTRACTOR)
        assertNotEquals(AiService.ROLE_OWNER_ADMIN, AiService.ROLE_OWNER_DEV)
        assertTrue(EntryPortal.STUDENT != EntryPortal.OWNER)
    }

    @Test
    fun googleAuthDiagnosticsReportsSpecificArabicErrors() {
        assertTrue(GoogleAuthDiagnostics.missingWebClientIdMessage().contains("default_web_client_id"))
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_OPERATION_NOT_ALLOWED", null)
                .contains("Firebase Console")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_INVALID_CREDENTIAL", null)
                .contains("google-services.json")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_USER_DISABLED", null)
                .contains("تعطيل")
        )
        assertTrue(
            GoogleAuthDiagnostics.describeFirebaseAuthError("ERROR_NETWORK_REQUEST_FAILED", null)
                .contains("الإنترنت")
        )
    }
}
