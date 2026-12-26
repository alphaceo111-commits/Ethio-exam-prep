package et.ethioexamprep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import et.ethioexamprep.ui.EthioExamApp
import et.ethioexamprep.ui.theme.EthioExamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EthioExamTheme {
                EthioExamApp(isPasswordRecovery = intent?.data?.host == "auth-callback")
            }
        }
    }
}
