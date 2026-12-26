package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.data.StudyTrack
import com.example.data.UiState
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.SyrianExamsTheme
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
    fun `main activity launches cleanly without crashing`() {
        composeRule.waitForIdle()
        // Either the Google Sign-In button or the graceful Firebase recovery button renders without crashing.
        val hasSignIn = runCatching {
            composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
            true
        }.getOrDefault(false)
        val hasRecovery = runCatching {
            composeRule.onNodeWithTag("startup_retry_button").assertIsDisplayed()
            true
        }.getOrDefault(false)
        assert(hasSignIn || hasRecovery) { "Expected either AuthScreen or StartupRecoveryScreen to be displayed." }
    }
}
