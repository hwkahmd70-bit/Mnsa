package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.ExamsRepository
import com.example.data.FirebaseBootstrap
import com.example.data.FirebaseInitResult
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchCrashTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity initializes firebase and renders google sign in screen`() {
        composeRule.waitForIdle()
        // Strictly verify we reached AuthScreen and NOT StartupRecoveryScreen
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
    }

    @Test
    fun `firebase bootstrap is idempotent and binds auth and firestore to same app`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()

        val first = FirebaseBootstrap.ensureInitializedApp(context)
        val second = FirebaseBootstrap.ensureInitializedApp(context)
        assertTrue("Expected first init success, got $first", first is FirebaseInitResult.Success)
        assertTrue("Expected second init success, got $second", second is FirebaseInitResult.Success)

        val app1 = (first as FirebaseInitResult.Success).value
        val app2 = (second as FirebaseInitResult.Success).value
        assertSame(app1, app2)
        assertEquals(1, FirebaseApp.getApps(context).size)
        assertEquals(FirebaseApp.DEFAULT_APP_NAME, app1.name)
        assertEquals(context.packageName, "com.aistudio.syrianexams.qmktxr")

        val authResult = FirebaseBootstrap.initAuth(context)
        val dbResult = FirebaseBootstrap.initFirestore(context)
        assertTrue("Expected auth init success, got $authResult", authResult is FirebaseInitResult.Success)
        assertTrue("Expected firestore init success, got $dbResult", dbResult is FirebaseInitResult.Success)

        val auth = (authResult as FirebaseInitResult.Success).value
        val db = (dbResult as FirebaseInitResult.Success).value
        assertSame(app1, auth.app)
        assertSame(app1, db.app)

        val repo = ExamsRepository(db)
        assertNotNull(repo.boundAuth)
        assertSame(db.app, repo.boundAuth?.app)

        val webClientId = FirebaseBootstrap.safeGetWebClientId(context)
        assertTrue("default_web_client_id must be present", !webClientId.isNullOrBlank())
    }

    @Test
    fun `firebase bootstrap recovers cleanly after instances cleared`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        FirebaseApp.clearInstancesForTest()

        val authResult = FirebaseBootstrap.initAuth(context)
        val dbResult = FirebaseBootstrap.initFirestore(context)
        assertTrue("Auth should recover via explicit fallback, got $authResult", authResult is FirebaseInitResult.Success)
        assertTrue("Firestore should recover via explicit fallback, got $dbResult", dbResult is FirebaseInitResult.Success)
    }
}
