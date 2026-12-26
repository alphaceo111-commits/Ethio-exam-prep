package et.ethioexamprep

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import et.ethioexamprep.data.SupabaseAuthRepository
import et.ethioexamprep.ui.EthioExamApp
import et.ethioexamprep.ui.theme.EthioExamTheme

class MainActivity : ComponentActivity() {
    private val authRepository by lazy { SupabaseAuthRepository() }
    private var isPasswordRecovery by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        processAuthIntent(intent)
        setContent {
            EthioExamTheme {
                EthioExamApp(isPasswordRecovery = isPasswordRecovery)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processAuthIntent(intent)
    }

    private fun processAuthIntent(intent: Intent?) {
        if (intent == null) return
        authRepository.handleDeepLink(intent)
        val uri = intent.data
        isPasswordRecovery = uri?.host == "auth-callback" &&
            (uri.getQueryParameter("type") == "recovery" ||
                uri.encodedFragment?.contains("type=recovery") == true)
    }
}
