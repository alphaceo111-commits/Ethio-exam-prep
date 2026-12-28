package et.ethioexamprep.data

import android.content.Intent
import et.ethioexamprep.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.annotations.SupabaseInternal
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.SerialName
import java.time.Instant
import et.ethioexamprep.data.ExamAttempt

/**
 * Supabase Auth adapter. The public anon/publishable key is supplied at build time;
 * never place a service-role key in an Android application.
 */
@Serializable
private data class CloudProgressEvent(
    @SerialName("event_id") val eventId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("question_id") val questionId: String,
    @SerialName("selected_answer") val selectedAnswer: Int,
    @SerialName("is_correct") val isCorrect: Boolean,
    @SerialName("occurred_at") val occurredAt: String
)

@Serializable
private data class CloudBookmark(
    @SerialName("user_id") val userId: String,
    @SerialName("question_id") val questionId: String,
    @SerialName("is_bookmarked") val isBookmarked: Boolean,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
private data class CloudExamAttempt(
    @SerialName("attempt_id") val attemptId: String,
    @SerialName("user_id") val userId: String,
    val mode: String,
    val subject: String,
    @SerialName("question_count") val questionCount: Int,
    @SerialName("correct_count") val correctCount: Int,
    @SerialName("completed_at") val completedAt: String
)

data class ProgressSyncResult(
    val uploaded: Int,
    val downloaded: Int,
    val bookmarksUploaded: Int,
    val bookmarksDownloaded: Int,
    val examAttemptsUploaded: Int,
    val examAttemptsDownloaded: Int
)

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
            install(Auth) {
                scheme = "et.ethioexamprep"
                host = "auth-callback"
            }
            install(Postgrest)
        }
    }

    fun isConfigured(): Boolean = configured

    suspend fun awaitSessionInitialization() {
        if (configured) client!!.auth.awaitInitialization()
    }

    fun isSignedIn(): Boolean =
        configured && client!!.auth.currentSessionOrNull() != null

    @OptIn(SupabaseInternal::class)
    fun handleDeepLink(
        intent: Intent,
        onSessionSuccess: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        if (configured) {
            try {
                client!!.handleDeeplinks(
                    intent = intent,
                    onSessionSuccess = { onSessionSuccess() }
                )
            } catch (error: Throwable) {
                onError(error)
            }
        }
    }

    suspend fun register(
        displayName: String,
        usernameValue: String,
        gradeValue: Int,
        streamValue: String,
        emailAddress: String,
        passwordValue: String
    ) {
        requireConfigured()
        require(displayName.trim().length >= 2) { "Enter your full display name." }
        val normalizedUsername = usernameValue.trim().lowercase()
        require(normalizedUsername.matches(Regex("^[a-z0-9_]{3,20}$"))) {
            "Username must be 3–20 characters using letters, numbers or underscores."
        }
        require(gradeValue in 9..12) { "Choose a grade from 9 to 12." }
        require(streamValue in setOf("natural", "social")) { "Choose your academic stream." }
        require(emailAddress.isNotBlank()) { "Enter your email address." }
        require(passwordValue.length >= 8) { "Use a password with at least 8 characters." }
        client!!.auth.signUpWith(Email, redirectUrl = AUTH_REDIRECT_URL) {
            this.email = emailAddress.trim()
            this.password = passwordValue
            data = buildJsonObject {
                put("display_name", displayName.trim())
                put("username", normalizedUsername)
                put("grade", gradeValue)
                put("stream", streamValue)
            }
        }
        client!!.auth.awaitInitialization()
    }

    suspend fun signIn(emailAddress: String, passwordValue: String) {
        requireConfigured()
        require(emailAddress.isNotBlank()) { "Enter your email address." }
        require(passwordValue.isNotBlank()) { "Enter your password." }
        client!!.auth.signInWith(Email) {
            this.email = emailAddress.trim()
            this.password = passwordValue
        }
        client!!.auth.awaitInitialization()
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
        client!!.auth.awaitInitialization()
        client!!.auth.updateUser { password = newPassword }
    }

    suspend fun syncProgress(store: LocalStudyStore): ProgressSyncResult {
        requireConfigured()
        client!!.auth.awaitInitialization()
        val session = client!!.auth.currentSessionOrNull()
            ?: error("Sign in before synchronizing study progress.")
        val userId = session.user?.id
            ?: error("Your account session has no user identifier.")
        check(store.claimCloudSyncOwner(userId)) {
            "This device's local study history is already linked to a different account. Sign in with that account to sync; separate local profiles for multiple accounts are not supported yet."
        }

        // Pull bookmarks first, then merge by updated_at so a newer local
        // change is not overwritten by an older copy from another device.
        val remoteBookmarks = client!!.from("student_bookmarks")
            .select()
            .decodeList<CloudBookmark>()
        val bookmarkSnapshots = remoteBookmarks.mapNotNull { row ->
            runCatching {
                BookmarkSnapshot(
                    questionId = row.questionId,
                    isBookmarked = row.isBookmarked,
                    updatedAtMillis = Instant.parse(row.updatedAt).toEpochMilli()
                )
            }.getOrNull()
        }
        store.mergeRemoteBookmarks(bookmarkSnapshots)

        val bookmarkRows = store.bookmarkSnapshots().map { bookmark ->
            CloudBookmark(
                userId = userId,
                questionId = bookmark.questionId,
                isBookmarked = bookmark.isBookmarked,
                updatedAt = Instant.ofEpochMilli(bookmark.updatedAtMillis).toString()
            )
        }
        if (bookmarkRows.isNotEmpty()) {
            client!!.from("student_bookmarks").upsert(bookmarkRows) {
                onConflict = "user_id,question_id"
            }
        }

        val remoteAttempts = client!!.from("student_exam_attempts")
            .select()
            .decodeList<CloudExamAttempt>()
        val remoteAttemptHistory = remoteAttempts.mapNotNull { row ->
            runCatching {
                ExamAttempt(
                    id = 0L,
                    mode = row.mode,
                    subject = row.subject,
                    questionCount = row.questionCount,
                    correctCount = row.correctCount,
                    completedAt = Instant.parse(row.completedAt).toEpochMilli(),
                    cloudId = row.attemptId
                )
            }.getOrNull()
        }
        store.mergeRemoteExamAttempts(remoteAttemptHistory)
        val localAttempts = store.allExamAttempts(2000).map { attempt ->
            CloudExamAttempt(
                attemptId = attempt.cloudId,
                userId = userId,
                mode = attempt.mode,
                subject = attempt.subject,
                questionCount = attempt.questionCount,
                correctCount = attempt.correctCount,
                completedAt = Instant.ofEpochMilli(attempt.completedAt).toString()
            )
        }
        if (localAttempts.isNotEmpty()) {
            client!!.from("student_exam_attempts").upsert(localAttempts) {
                onConflict = "attempt_id"
                ignoreDuplicates = true
            }
        }

        val pending = store.pendingProgressEvents()
        val uploadRows = pending.map { event ->
            CloudProgressEvent(
                eventId = event.eventId,
                userId = userId,
                questionId = event.questionId,
                selectedAnswer = event.selectedAnswer,
                isCorrect = event.isCorrect,
                occurredAt = Instant.ofEpochMilli(event.occurredAtMillis).toString()
            )
        }
        if (uploadRows.isNotEmpty()) {
            client!!.from("student_progress_events").upsert(uploadRows) {
                onConflict = "event_id"
                ignoreDuplicates = true
            }
            store.markProgressEventsSynced(pending.map { it.eventId })
        }

        val remoteRows = client!!.from("student_progress_events")
            .select()
            .decodeList<CloudProgressEvent>()
        val remoteEvents = remoteRows.mapNotNull { row ->
            runCatching {
                StudyProgressEvent(
                    eventId = row.eventId,
                    questionId = row.questionId,
                    selectedAnswer = row.selectedAnswer,
                    isCorrect = row.isCorrect,
                    occurredAtMillis = Instant.parse(row.occurredAt).toEpochMilli(),
                    synced = true
                )
            }.getOrNull()
        }
        store.mergeRemoteProgressEvents(remoteEvents.sortedBy { it.occurredAtMillis })
        return ProgressSyncResult(
            uploaded = uploadRows.size,
            downloaded = remoteEvents.size,
            bookmarksUploaded = bookmarkRows.size,
            bookmarksDownloaded = bookmarkSnapshots.size,
            examAttemptsUploaded = localAttempts.size,
            examAttemptsDownloaded = remoteAttemptHistory.size
        )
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