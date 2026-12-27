package et.ethioexamprep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLaunchSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun freshInstallShowsBrandSplashLoginAndCompleteCurrentRegistrationFields() {
        // The first composition must show the branded startup experience.
        composeRule.onNodeWithText("ETHIO EXAM PREP").assertIsDisplayed()

        // The splash intentionally remains visible for 2.6 seconds before account entry.
        composeRule.waitUntil(12_000) {
            composeRule.onAllNodesWithText("STUDENT ACCOUNT").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Sign in").assertIsDisplayed()
        composeRule.onNodeWithText("Forgot password?").assertIsDisplayed()

        // A fresh install must not expose the student dashboard before authentication.
        composeRule.onNodeWithText("Register").performClick()
        composeRule.onNodeWithText("Display name").assertIsDisplayed()
        composeRule.onNodeWithText("Username (3–20 letters, numbers or _)").assertIsDisplayed()
        composeRule.onNodeWithText("Grade (9–12)").assertIsDisplayed()
        composeRule.onNodeWithText("Academic stream").assertIsDisplayed()
        composeRule.onNodeWithText("Natural Science").assertIsDisplayed()
        composeRule.onNodeWithText("Social Science").assertIsDisplayed()
        composeRule.onNodeWithText("Create account").assertIsDisplayed()

        composeRule.onNodeWithText("Sign in").performClick()
        composeRule.onNodeWithText("STUDENT ACCOUNT").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in").assertIsDisplayed()
    }
}
