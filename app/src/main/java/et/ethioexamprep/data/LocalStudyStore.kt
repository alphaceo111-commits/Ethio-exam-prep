package et.ethioexamprep.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlin.math.ceil
import java.util.UUID

data class ExamDraft(
    val questionIds: List<String>,
    val answers: List<Int>,
    val flagged: List<Boolean>,
    val currentIndex: Int,
    val remainingSeconds: Int,
    val started: Boolean,
    val deadlineAtEpochMillis: Long = 0L
)

/** Returns the ceiling of the remaining wall-clock seconds, clamped at zero. */
fun remainingExamSeconds(deadlineAtEpochMillis: Long, nowMillis: Long): Int =
    if (deadlineAtEpochMillis <= 0L) 0
    else ceil((deadlineAtEpochMillis - nowMillis).coerceAtLeast(0L) / 1_000.0).toInt()

data class ExamAttempt(
    val id: Long,
    val mode: String,
    val subject: String,
    val questionCount: Int,
    val correctCount: Int,
    val completedAt: Long,
    val cloudId: String = ""
) {
    val scorePercent: Int
        get() = if (questionCount <= 0) 0 else (correctCount * 100) / questionCount
}

data class StudyProgressEvent(
    val eventId: String,
    val questionId: String,
    val selectedAnswer: Int,
    val isCorrect: Boolean,
    val occurredAtMillis: Long,
    val synced: Boolean = false
)

data class BookmarkSnapshot(
    val questionId: String,
    val isBookmarked: Boolean,
    val updatedAtMillis: Long
)

data class LearningStats(
    val attempts: Int,
    val questionsAnswered: Int,
    val correctAnswers: Int,
    val bookmarkedQuestions: Int
) {
    val accuracyPercent: Int
        get() = if (questionsAnswered == 0) 0 else (correctAnswers * 100) / questionsAnswered
}

/**
 * Small durable offline store. It contains learning progress only; no account secrets.
 * A later Room migration can preserve this schema and import these records.
 */
class LocalStudyStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "ethio_exam_prep.db", null, 8) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE question_progress (
                question_id TEXT PRIMARY KEY,
                attempts INTEGER NOT NULL DEFAULT 0,
                correct INTEGER NOT NULL DEFAULT 0,
                last_correct INTEGER NOT NULL DEFAULT 0,
                last_answer INTEGER NOT NULL DEFAULT -1,
                bookmarked INTEGER NOT NULL DEFAULT 0,
                bookmark_updated_at INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL
            )""".trimIndent()
        )
        db.execSQL(
            """CREATE TABLE exam_draft (
                id INTEGER PRIMARY KEY CHECK(id = 1),
                question_ids TEXT NOT NULL,
                answers TEXT NOT NULL,
                flagged TEXT NOT NULL,
                current_index INTEGER NOT NULL,
                remaining_seconds INTEGER NOT NULL,
                started INTEGER NOT NULL,
                deadline_at INTEGER NOT NULL DEFAULT 0
            )""".trimIndent()
        )
        db.execSQL(
            """CREATE TABLE exam_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                cloud_id TEXT NOT NULL UNIQUE,
                mode TEXT NOT NULL,
                subject TEXT NOT NULL,
                question_count INTEGER NOT NULL,
                correct_count INTEGER NOT NULL,
                completed_at INTEGER NOT NULL
            )""".trimIndent()
        )
        createProgressEventTable(db)
        createSyncIdentityTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) db.execSQL("ALTER TABLE question_progress ADD COLUMN last_correct INTEGER NOT NULL DEFAULT 0")
        if (oldVersion < 3) db.execSQL("ALTER TABLE exam_draft ADD COLUMN deadline_at INTEGER NOT NULL DEFAULT 0")
        if (oldVersion < 4) db.execSQL(
            """CREATE TABLE IF NOT EXISTS exam_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mode TEXT NOT NULL,
                subject TEXT NOT NULL,
                question_count INTEGER NOT NULL,
                correct_count INTEGER NOT NULL,
                completed_at INTEGER NOT NULL
            )""".trimIndent()
        )
        if (oldVersion < 5) createProgressEventTable(db)
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE exam_attempts ADD COLUMN cloud_id TEXT")
            db.rawQuery("SELECT id FROM exam_attempts WHERE cloud_id IS NULL", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    val values = ContentValues().apply {
                        put("cloud_id", UUID.randomUUID().toString())
                    }
                    db.update("exam_attempts", values, "id = ?", arrayOf(id.toString()))
                }
            }
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS exam_attempts_cloud_id_idx ON exam_attempts(cloud_id)")
        }
        if (oldVersion < 7) {
            db.execSQL("ALTER TABLE question_progress ADD COLUMN bookmark_updated_at INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE question_progress SET bookmark_updated_at = updated_at")
        }
        if (oldVersion < 8) createSyncIdentityTable(db)
    }

    private fun createSyncIdentityTable(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS sync_identity (
                id INTEGER PRIMARY KEY CHECK(id = 1),
                user_id TEXT NOT NULL
            )""".trimIndent()
        )
    }

    /**
     * Claims this device's existing local history for the first cloud account
     * that syncs. Refuses a different account to prevent cross-account uploads
     * on shared devices until per-account local profiles are implemented.
     */
    @Synchronized
    fun claimCloudSyncOwner(userId: String): Boolean {
        require(userId.isNotBlank())
        val db = writableDatabase
        db.beginTransaction()
        try {
            val currentOwner = db.query(
                "sync_identity", arrayOf("user_id"), "id = 1",
                null, null, null, null
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
            if (currentOwner == null) {
                val values = ContentValues().apply {
                    put("id", 1)
                    put("user_id", userId)
                }
                db.insertOrThrow("sync_identity", null, values)
            }
            db.setTransactionSuccessful()
            return currentOwner == null || currentOwner == userId
        } finally {
            db.endTransaction()
        }
    }

    private fun createProgressEventTable(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS study_progress_events (
                event_id TEXT PRIMARY KEY,
                question_id TEXT NOT NULL,
                selected_answer INTEGER NOT NULL,
                is_correct INTEGER NOT NULL,
                occurred_at INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0
            )""".trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS study_progress_events_sync_idx ON study_progress_events(synced, occurred_at)")
    }

    @Synchronized
    fun recordQuestionResult(questionId: String, selectedAnswer: Int, isCorrect: Boolean) {
        data class ExistingProgress(
            val attempts: Int,
            val correct: Int,
            val bookmarked: Int,
            val bookmarkUpdatedAt: Long
        )
        val db = writableDatabase
        db.beginTransaction()
        try {
        val existing = db.query(
            "question_progress", arrayOf("attempts", "correct", "bookmarked", "bookmark_updated_at"),
            "question_id = ?", arrayOf(questionId), null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) ExistingProgress(
                cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getLong(3)
            ) else null
        }
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("question_id", questionId)
            put("attempts", (existing?.attempts ?: 0) + 1)
            put("correct", (existing?.correct ?: 0) + if (isCorrect) 1 else 0)
            put("last_correct", if (isCorrect) 1 else 0)
            put("last_answer", selectedAnswer)
            put("bookmarked", existing?.bookmarked ?: 0)
            put("bookmark_updated_at", existing?.bookmarkUpdatedAt ?: 0L)
            put("updated_at", now)
        }
        db.insertWithOnConflict("question_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        val event = ContentValues().apply {
            put("event_id", UUID.randomUUID().toString())
            put("question_id", questionId)
            put("selected_answer", selectedAnswer)
            put("is_correct", if (isCorrect) 1 else 0)
            put("occurred_at", System.currentTimeMillis())
            put("synced", 0)
        }
        db.insertWithOnConflict("study_progress_events", null, event, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun recordQuestionResult(questionId: String, selectedAnswer: Int, isCorrect: Boolean) {
        data class ExistingProgress(
            val attempts: Int,
            val correct: Int,
            val bookmarked: Int,
            val bookmarkUpdatedAt: Long
        )
        val existing = readableDatabase.query(
            "question_progress", arrayOf("attempts", "correct", "bookmarked", "bookmark_updated_at"),
            "question_id = ?", arrayOf(questionId), null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) ExistingProgress(
                cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getLong(3)
            ) else null
        }
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("question_id", questionId)
            put("attempts", (existing?.attempts ?: 0) + 1)
            put("correct", (existing?.correct ?: 0) + if (isCorrect) 1 else 0)
            put("last_correct", if (isCorrect) 1 else 0)
            put("last_answer", selectedAnswer)
            put("bookmarked", existing?.bookmarked ?: 0)
            put("bookmark_updated_at", existing?.bookmarkUpdatedAt ?: 0L)
            put("updated_at", now)
        }
        writableDatabase.insertWithOnConflict("question_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        val event = ContentValues().apply {
            put("event_id", UUID.randomUUID().toString())
            put("question_id", questionId)
            put("selected_answer", selectedAnswer)
            put("is_correct", if (isCorrect) 1 else 0)
            put("occurred_at", System.currentTimeMillis())
            put("synced", 0)
        }
        writableDatabase.insertWithOnConflict("study_progress_events", null, event, SQLiteDatabase.CONFLICT_IGNORE)
    }

    @Synchronized
    fun pendingProgressEvents(limit: Int = 500): List<StudyProgressEvent> =
        readableDatabase.query(
            "study_progress_events",
            arrayOf("event_id", "question_id", "selected_answer", "is_correct", "occurred_at", "synced"),
            "synced = 0", null, null, null, "occurred_at ASC",
            limit.coerceIn(1, 2000).toString()
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(
                    StudyProgressEvent(
                        eventId = cursor.getString(0),
                        questionId = cursor.getString(1),
                        selectedAnswer = cursor.getInt(2),
                        isCorrect = cursor.getInt(3) == 1,
                        occurredAtMillis = cursor.getLong(4),
                        synced = cursor.getInt(5) == 1
                    )
                )
            }
        }

    @Synchronized
    fun markProgressEventsSynced(eventIds: List<String>) {
        val db = writableDatabase
        eventIds.forEach { id ->
            val values = ContentValues().apply { put("synced", 1) }
            db.update("study_progress_events", values, "event_id = ?", arrayOf(id))
        }
    }

    @Synchronized
    fun mergeRemoteProgressEvents(events: List<StudyProgressEvent>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
        events.forEach { event ->
            val values = ContentValues().apply {
                put("event_id", event.eventId)
                put("question_id", event.questionId)
                put("selected_answer", event.selectedAnswer)
                put("is_correct", if (event.isCorrect) 1 else 0)
                put("occurred_at", event.occurredAtMillis)
                put("synced", 1)
            }
            val inserted = db.insertWithOnConflict(
                "study_progress_events", null, values, SQLiteDatabase.CONFLICT_IGNORE
            )
            if (inserted != -1L) {
                data class ExistingProgress(
                    val attempts: Int,
                    val correct: Int,
                    val bookmarked: Int,
                    val bookmarkUpdatedAt: Long,
                    val updatedAt: Long
                )
                val existing = db.query(
                    "question_progress", arrayOf("attempts", "correct", "bookmarked", "bookmark_updated_at", "updated_at"),
                    "question_id = ?", arrayOf(event.questionId), null, null, null
                ).use { cursor ->
                    if (cursor.moveToFirst()) ExistingProgress(
                        cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getLong(3), cursor.getLong(4)
                    ) else null
                }
                val progress = ContentValues().apply {
                    put("question_id", event.questionId)
                    put("attempts", (existing?.attempts ?: 0) + 1)
                    put("correct", (existing?.correct ?: 0) + if (event.isCorrect) 1 else 0)
                    put("last_correct", if (event.isCorrect) 1 else 0)
                    put("last_answer", event.selectedAnswer)
                    put("bookmarked", existing?.bookmarked ?: 0)
                    put("bookmark_updated_at", existing?.bookmarkUpdatedAt ?: 0L)
                    put("updated_at", maxOf(existing?.updatedAt ?: 0L, event.occurredAtMillis))
                }
                db.insertWithOnConflict(
                    "question_progress", null, progress, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
        }
    }

    fun mergeRemoteProgressEvents(events: List<StudyProgressEvent>) {
        val db = writableDatabase
        events.forEach { event ->
            val values = ContentValues().apply {
                put("event_id", event.eventId)
                put("question_id", event.questionId)
                put("selected_answer", event.selectedAnswer)
                put("is_correct", if (event.isCorrect) 1 else 0)
                put("occurred_at", event.occurredAtMillis)
                put("synced", 1)
            }
            val inserted = db.insertWithOnConflict(
                "study_progress_events", null, values, SQLiteDatabase.CONFLICT_IGNORE
            )
            if (inserted != -1L) {
                data class ExistingProgress(
                    val attempts: Int,
                    val correct: Int,
                    val bookmarked: Int,
                    val bookmarkUpdatedAt: Long,
                    val updatedAt: Long
                )
                val existing = db.query(
                    "question_progress", arrayOf("attempts", "correct", "bookmarked", "bookmark_updated_at", "updated_at"),
                    "question_id = ?", arrayOf(event.questionId), null, null, null
                ).use { cursor ->
                    if (cursor.moveToFirst()) ExistingProgress(
                        cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getLong(3), cursor.getLong(4)
                    ) else null
                }
                val progress = ContentValues().apply {
                    put("question_id", event.questionId)
                    put("attempts", (existing?.attempts ?: 0) + 1)
                    put("correct", (existing?.correct ?: 0) + if (event.isCorrect) 1 else 0)
                    put("last_correct", if (event.isCorrect) 1 else 0)
                    put("last_answer", event.selectedAnswer)
                    put("bookmarked", existing?.bookmarked ?: 0)
                    put("bookmark_updated_at", existing?.bookmarkUpdatedAt ?: 0L)
                    put("updated_at", maxOf(existing?.updatedAt ?: 0L, event.occurredAtMillis))
                }
                db.insertWithOnConflict(
                    "question_progress", null, progress, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
        }
        db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun saveExamDraft(draft: ExamDraft) {
        val values = ContentValues().apply {
            put("id", 1)
            put("question_ids", draft.questionIds.joinToString(","))
            put("answers", draft.answers.joinToString(","))
            put("flagged", draft.flagged.joinToString(",") { if (it) "1" else "0" })
            put("current_index", draft.currentIndex)
            put("remaining_seconds", draft.remainingSeconds)
            put("started", if (draft.started) 1 else 0)
            put("deadline_at", draft.deadlineAtEpochMillis)
        }
        writableDatabase.insertWithOnConflict("exam_draft", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    @Synchronized
    fun loadExamDraft(): ExamDraft? =
        readableDatabase.query("exam_draft", arrayOf("question_ids", "answers", "flagged", "current_index", "remaining_seconds", "started", "deadline_at"), "id = 1", null, null, null, null)
            .use { cursor ->
                if (!cursor.moveToFirst()) null else ExamDraft(
                    questionIds = cursor.getString(0).split(",").filter { it.isNotBlank() },
                    answers = cursor.getString(1).split(",").mapNotNull { it.toIntOrNull() },
                    flagged = cursor.getString(2).split(",").map { it == "1" },
                    currentIndex = cursor.getInt(3),
                    remainingSeconds = cursor.getInt(4),
                    started = cursor.getInt(5) == 1,
                    deadlineAtEpochMillis = cursor.getLong(6)
                )
            }

    @Synchronized
    fun clearExamDraft() {
        writableDatabase.delete("exam_draft", "id = 1", null)
    }

    @Synchronized
    fun recordAttempt(mode: String, subject: String, questionCount: Int, correctCount: Int) {
        val values = ContentValues().apply {
            put("cloud_id", UUID.randomUUID().toString())
            put("mode", mode)
            put("subject", subject)
            put("question_count", questionCount)
            put("correct_count", correctCount)
            put("completed_at", System.currentTimeMillis())
        }
        writableDatabase.insert("exam_attempts", null, values)
    }

    @Synchronized
    fun recentAttempts(limit: Int = 8): List<ExamAttempt> =
        readableDatabase.query(
            "exam_attempts",
            arrayOf("id", "mode", "subject", "question_count", "correct_count", "completed_at", "cloud_id"),
            null, null, null, null, "completed_at DESC, id DESC",
            limit.coerceIn(1, 2000).toString()
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(
                    ExamAttempt(
                        id = cursor.getLong(0),
                        mode = cursor.getString(1),
                        subject = cursor.getString(2),
                        questionCount = cursor.getInt(3),
                        correctCount = cursor.getInt(4),
                        completedAt = cursor.getLong(5),
                        cloudId = cursor.getString(6)
                    )
                )
            }
        }

    @Synchronized
    fun allExamAttempts(limit: Int = 1000): List<ExamAttempt> = recentAttempts(limit.coerceIn(1, 2000))

    @Synchronized
    fun mergeRemoteExamAttempts(attempts: List<ExamAttempt>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
        attempts.forEach { attempt ->
            val values = ContentValues().apply {
                put("cloud_id", attempt.cloudId)
                put("mode", attempt.mode)
                put("subject", attempt.subject)
                put("question_count", attempt.questionCount)
                put("correct_count", attempt.correctCount)
                put("completed_at", attempt.completedAt)
            }
            db.insertWithOnConflict(
                "exam_attempts", null, values, SQLiteDatabase.CONFLICT_IGNORE
            )
        }
    }

    fun mergeRemoteExamAttempts(attempts: List<ExamAttempt>) {
        val db = writableDatabase
        attempts.forEach { attempt ->
            val values = ContentValues().apply {
                put("cloud_id", attempt.cloudId)
                put("mode", attempt.mode)
                put("subject", attempt.subject)
                put("question_count", attempt.questionCount)
                put("correct_count", attempt.correctCount)
                put("completed_at", attempt.completedAt)
            }
            db.insertWithOnConflict(
                "exam_attempts", null, values, SQLiteDatabase.CONFLICT_IGNORE
            )
        }
        db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun stats(): LearningStats {
        val attempts = readableDatabase.rawQuery("SELECT COUNT(*) FROM exam_attempts WHERE mode = 'mock_exam'", null).use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
        val questions = readableDatabase.rawQuery("SELECT COALESCE(SUM(attempts),0), COALESCE(SUM(correct),0), COALESCE(SUM(bookmarked),0) FROM question_progress", null).use {
            if (it.moveToFirst()) LearningStats(attempts, it.getInt(0), it.getInt(1), it.getInt(2))
            else LearningStats(attempts, 0, 0, 0)
        }
        return questions
    }

    @Synchronized
    fun setBookmarked(questionId: String, bookmarked: Boolean) {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("question_id", questionId)
            put("bookmarked", if (bookmarked) 1 else 0)
            put("bookmark_updated_at", now)
            put("updated_at", now)
        }
        writableDatabase.insertWithOnConflict("question_progress", null, values, SQLiteDatabase.CONFLICT_IGNORE)
        writableDatabase.update("question_progress", values, "question_id = ?", arrayOf(questionId))
    }

    @Synchronized
    fun bookmarkSnapshots(): List<BookmarkSnapshot> =
        readableDatabase.query(
            "question_progress",
            arrayOf("question_id", "bookmarked", "bookmark_updated_at"),
            null, null, null, null, "bookmark_updated_at DESC"
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add(
                    BookmarkSnapshot(
                        questionId = cursor.getString(0),
                        isBookmarked = cursor.getInt(1) == 1,
                        updatedAtMillis = cursor.getLong(2)
                    )
                )
            }
        }

    @Synchronized
    fun mergeRemoteBookmarks(bookmarks: List<BookmarkSnapshot>) {
        data class ExistingProgress(
            val attempts: Int,
            val correct: Int,
            val lastCorrect: Int,
            val lastAnswer: Int,
            val updatedAt: Long,
            val bookmarkUpdatedAt: Long
        )
        val db = writableDatabase
        db.beginTransaction()
        try {
        bookmarks.forEach { remote ->
            val local = db.query(
                "question_progress",
                arrayOf("attempts", "correct", "last_correct", "last_answer", "updated_at", "bookmark_updated_at"),
                "question_id = ?", arrayOf(remote.questionId), null, null, null
            ).use { cursor ->
                if (cursor.moveToFirst()) ExistingProgress(
                    attempts = cursor.getInt(0),
                    correct = cursor.getInt(1),
                    lastCorrect = cursor.getInt(2),
                    lastAnswer = cursor.getInt(3),
                    updatedAt = cursor.getLong(4),
                    bookmarkUpdatedAt = cursor.getLong(5)
                ) else null
            }
            if (remote.updatedAtMillis > (local?.bookmarkUpdatedAt ?: 0L)) {
                val values = ContentValues().apply {
                    put("question_id", remote.questionId)
                    put("attempts", local?.attempts ?: 0)
                    put("correct", local?.correct ?: 0)
                    put("last_correct", local?.lastCorrect ?: 0)
                    put("last_answer", local?.lastAnswer ?: -1)
                    put("bookmarked", if (remote.isBookmarked) 1 else 0)
                    put("bookmark_updated_at", remote.updatedAtMillis)
                    put("updated_at", maxOf(local?.updatedAt ?: 0L, remote.updatedAtMillis))
                }
                db.insertWithOnConflict(
                    "question_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
        }
    }

    fun mergeRemoteBookmarks(bookmarks: List<BookmarkSnapshot>) {
        data class ExistingProgress(
            val attempts: Int,
            val correct: Int,
            val lastCorrect: Int,
            val lastAnswer: Int,
            val updatedAt: Long,
            val bookmarkUpdatedAt: Long
        )
        val db = writableDatabase
        bookmarks.forEach { remote ->
            val local = db.query(
                "question_progress",
                arrayOf("attempts", "correct", "last_correct", "last_answer", "updated_at", "bookmark_updated_at"),
                "question_id = ?", arrayOf(remote.questionId), null, null, null
            ).use { cursor ->
                if (cursor.moveToFirst()) ExistingProgress(
                    attempts = cursor.getInt(0),
                    correct = cursor.getInt(1),
                    lastCorrect = cursor.getInt(2),
                    lastAnswer = cursor.getInt(3),
                    updatedAt = cursor.getLong(4),
                    bookmarkUpdatedAt = cursor.getLong(5)
                ) else null
            }
            if (remote.updatedAtMillis > (local?.bookmarkUpdatedAt ?: 0L)) {
                val values = ContentValues().apply {
                    put("question_id", remote.questionId)
                    put("attempts", local?.attempts ?: 0)
                    put("correct", local?.correct ?: 0)
                    put("last_correct", local?.lastCorrect ?: 0)
                    put("last_answer", local?.lastAnswer ?: -1)
                    put("bookmarked", if (remote.isBookmarked) 1 else 0)
                    put("bookmark_updated_at", remote.updatedAtMillis)
                    put("updated_at", maxOf(local?.updatedAt ?: 0L, remote.updatedAtMillis))
                }
                db.insertWithOnConflict(
                    "question_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE
                )
            }
        }
        db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun incorrectQuestionIds(): Set<String> =
        readableDatabase.query("question_progress", arrayOf("question_id"), "last_correct = 0 AND attempts > 0", null, null, null, "updated_at DESC")
            .use { cursor -> buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    @Synchronized
    fun bookmarkedQuestionIds(): Set<String> =
        readableDatabase.query("question_progress", arrayOf("question_id"), "bookmarked = 1", null, null, null, null)
            .use { cursor -> buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) } }
}
