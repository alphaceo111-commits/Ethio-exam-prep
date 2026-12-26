package et.ethioexamprep

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
    fun studyAndProfileNavigationRenderOnDevice() {
        composeRule.onNodeWithText("ETHIO EXAM PREP").assertIsDisplayed()
        composeRule.onNodeWithText("WELCOME TO YOUR STUDY SPACE").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your learning profile").assertIsDisplayed()

        composeRule.onNodeWithText("Study").performClick()
        composeRule.onNodeWithText("WELCOME TO YOUR STUDY SPACE").assertIsDisplayed()
    }
}
