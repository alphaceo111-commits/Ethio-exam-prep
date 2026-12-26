package et.ethioexamprep

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import et.ethioexamprep.data.BookmarkSnapshot
import et.ethioexamprep.data.ExamAttempt
import et.ethioexamprep.data.LocalStudyStore
import et.ethioexamprep.data.StudyProgressEvent
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalStudyStoreSyncTest {
    private fun freshStore(): LocalStudyStore {
        val context = InstrumentationRegistry.getInstrumentation().context
        context.deleteDatabase("ethio_exam_prep.db")
        return LocalStudyStore(context)
    }

    @Test
    fun localAnswerAndOutboxEventAreSavedTogetherAndCanBeAcknowledged() {
        val store = freshStore()
        try {
            store.recordQuestionResult("math-001", 2, true)

            assertEquals(1, store.stats().questionsAnswered)
            assertEquals(1, store.stats().correctAnswers)
            val pending = store.pendingProgressEvents()
            assertEquals(1, pending.size)
            assertEquals("math-001", pending.single().questionId)
            assertFalse(pending.single().synced)

            store.markProgressEventsSynced(pending.map { it.eventId })
            assertTrue(store.pendingProgressEvents().isEmpty())
        } finally {
            store.close()
        }
    }

    @Test
    fun remoteEventMergeIsIdempotentAndDoesNotReplaceNewerLocalAnswer() {
        val store = freshStore()
        try {
            store.recordQuestionResult("math-001", 2, true)
            val localAnswerTime = store.pendingProgressEvents().single().occurredAtMillis
            store.setBookmarked("math-001", true)
            val remote = StudyProgressEvent(
                eventId = "remote-event-001",
                questionId = "math-001",
                selectedAnswer = 0,
                isCorrect = false,
                occurredAtMillis = localAnswerTime - 1_000L,
                synced = true
            )

            store.mergeRemoteProgressEvents(listOf(remote, remote))

            assertEquals(2, store.stats().questionsAnswered)
            assertEquals(1, store.stats().correctAnswers)
            assertFalse(store.incorrectQuestionIds().contains("math-001"))
        } finally {
            store.close()
        }
    }

    @Test
    fun bookmarkMergeUsesNewestTimestampWithoutErasingQuestionHistory() {
        val store = freshStore()
        try {
            store.recordQuestionResult("math-001", 1, false)
            store.setBookmarked("math-001", true)
            val local = store.bookmarkSnapshots().single()

            store.mergeRemoteBookmarks(
                listOf(BookmarkSnapshot("math-001", false, local.updatedAtMillis - 1L))
            )
            assertTrue(store.bookmarkedQuestionIds().contains("math-001"))

            store.mergeRemoteBookmarks(
                listOf(BookmarkSnapshot("math-001", false, local.updatedAtMillis + 1L))
            )
            assertFalse(store.bookmarkedQuestionIds().contains("math-001"))
            assertEquals(1, store.stats().questionsAnswered)
        } finally {
            store.close()
        }
    }

    @Test
    fun cloudExamAttemptsAreImportedOnlyOnceAndAccountOwnershipIsEnforced() {
        val store = freshStore()
        try {
            val attempt = ExamAttempt(
                id = 0L,
                mode = "mock_exam",
                subject = "Mathematics",
                questionCount = 8,
                correctCount = 6,
                completedAt = 1_700_000_000_000L,
                cloudId = UUID.randomUUID().toString()
            )

            store.mergeRemoteExamAttempts(listOf(attempt, attempt))

            assertEquals(1, store.allExamAttempts().size)
            assertEquals(1, store.stats().attempts)
            assertTrue(store.claimCloudSyncOwner("student-account-1"))
            assertTrue(store.claimCloudSyncOwner("student-account-1"))
            assertFalse(store.claimCloudSyncOwner("student-account-2"))
        } finally {
            store.close()
        }
    }
}
