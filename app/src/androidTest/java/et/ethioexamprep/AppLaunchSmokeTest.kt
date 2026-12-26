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
    fun allPrimaryTabsAndExamArchiveNavigationRenderOnDevice() {
        composeRule.onNodeWithText("ETHIO EXAM PREP").assertIsDisplayed()
        composeRule.onNodeWithText("WELCOME TO YOUR STUDY SPACE").assertIsDisplayed()

        composeRule.onNodeWithText("Exam").performClick()
        composeRule.onNodeWithText("EXAM CENTER").assertIsDisplayed()
        composeRule.onNodeWithText("Past examination papers").performClick()
        composeRule.onNodeWithText(
            "Browse past Ethiopian examination years from 2016 EC through 2018 EC."
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Examination year 2018 EC").performClick()
        composeRule.onNodeWithText("EXTERNAL GRADE 12 ARCHIVE").assertIsDisplayed()
        composeRule.onNodeWithText("Back to all years").performClick()

        composeRule.onNodeWithText("Mission").performClick()
        composeRule.onNodeWithText("YOUR LEARNING MISSION").assertIsDisplayed()

        composeRule.onNodeWithText("Learn").performClick()
        composeRule.onNodeWithText("LEARN LIBRARY").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your learning profile").assertIsDisplayed()
        composeRule.onNodeWithText("Cloud account service is not configured.").assertIsDisplayed()

        composeRule.onNodeWithText("Study").performClick()
        composeRule.onNodeWithText("WELCOME TO YOUR STUDY SPACE").assertIsDisplayed()
    }
}
