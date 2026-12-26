package et.ethioexamprep.data

import android.content.Intent
import et.ethioexamprep.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Email
import io.github.jan.supabase.auth.handleDeeplinks

/**
 * Supabase Auth adapter. The public anon/publishable key is supplied at build time;
 * never place a service-role key in an Android application.
 */
class SupabaseAuthRepository {
    private companion object {
        const val AUTH_REDIRECT_URL = "et.ethioexamprep://auth-callback"
    }

    private val configured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() &&
            BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val client by lazy {
        if (!configured) null else createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth.withNative()) {
                scheme = "et.ethioexamprep"
                host = "auth-callback"
            }
        }
    }

    fun isConfigured(): Boolean = configured

    suspend fun awaitSessionInitialization() {
        if (configured) client!!.auth.awaitInitialization()
    }

    fun isSignedIn(): Boolean =
        configured && client!!.auth.currentSessionOrNull() != null

    fun handleDeepLink(
        intent: Intent,
        onSessionSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        if (configured) {
            client!!.handleDeeplinks(
                intent = intent,
                onSessionSuccess = { onSessionSuccess() },
                onError = onError
            )
        }
    }

    suspend fun register(email: String, password: String) {
        requireConfigured()
        require(email.isNotBlank()) { "Enter your email address." }
        require(password.length >= 8) { "Use a password with at least 8 characters." }
        client!!.auth.signUp(
            Email(email.trim()),
            password,
            redirectUrl = AUTH_REDIRECT_URL
        )
    }

    suspend fun signIn(email: String, password: String) {
        requireConfigured()
        require(email.isNotBlank()) { "Enter your email address." }
        require(password.isNotBlank()) { "Enter your password." }
        client!!.auth.signInWithPassword(Email(email.trim()), password)
    }

    suspend fun sendPasswordRecovery(email: String) {
        requireConfigured()
        require(email.isNotBlank()) { "Enter your email address." }
        client!!.auth.resetPasswordForEmail(
            email = email.trim(),
            redirectUrl = AUTH_REDIRECT_URL
        )
    }

    suspend fun updatePassword(newPassword: String) {
        requireConfigured()
        require(newPassword.length >= 8) { "Use a password with at least 8 characters." }
        client!!.auth.updateUser { password = newPassword }
    }

    suspend fun signOut() {
        requireConfigured()
        client!!.auth.signOut()
    }

    private fun requireConfigured() {
        check(configured) {
            "Account services are not connected yet. Configure SUPABASE_URL and SUPABASE_ANON_KEY to enable accounts."
        }
    }
}
