package et.ethioexamprep.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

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
    SQLiteOpenHelper(context.applicationContext, "ethio_exam_prep.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE question_progress (
                question_id TEXT PRIMARY KEY,
                attempts INTEGER NOT NULL DEFAULT 0,
                correct INTEGER NOT NULL DEFAULT 0,
                last_answer INTEGER NOT NULL DEFAULT -1,
                bookmarked INTEGER NOT NULL DEFAULT 0,
                updated_at INTEGER NOT NULL
            )""".trimIndent()
        )
        db.execSQL(
            """CREATE TABLE exam_attempts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mode TEXT NOT NULL,
                subject TEXT NOT NULL,
                question_count INTEGER NOT NULL,
                correct_count INTEGER NOT NULL,
                completed_at INTEGER NOT NULL
            )""".trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    @Synchronized
    fun recordQuestionResult(questionId: String, selectedAnswer: Int, isCorrect: Boolean) {
        val existing = readableDatabase.query(
            "question_progress", arrayOf("attempts", "correct", "bookmarked"),
            "question_id = ?", arrayOf(questionId), null, null, null
        ).use { cursor ->
            if (cursor.moveToFirst()) Triple(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2)) else null
        }
        val values = ContentValues().apply {
            put("question_id", questionId)
            put("attempts", (existing?.first ?: 0) + 1)
            put("correct", (existing?.second ?: 0) + if (isCorrect) 1 else 0)
            put("last_answer", selectedAnswer)
            put("bookmarked", existing?.third ?: 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("question_progress", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    @Synchronized
    fun recordAttempt(mode: String, subject: String, questionCount: Int, correctCount: Int) {
        val values = ContentValues().apply {
            put("mode", mode)
            put("subject", subject)
            put("question_count", questionCount)
            put("correct_count", correctCount)
            put("completed_at", System.currentTimeMillis())
        }
        writableDatabase.insert("exam_attempts", null, values)
    }

    @Synchronized
    fun stats(): LearningStats {
        val attempts = readableDatabase.rawQuery("SELECT COUNT(*) FROM exam_attempts", null).use {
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
        val values = ContentValues().apply {
            put("question_id", questionId)
            put("bookmarked", if (bookmarked) 1 else 0)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("question_progress", null, values, SQLiteDatabase.CONFLICT_IGNORE)
        writableDatabase.update("question_progress", values, "question_id = ?", arrayOf(questionId))
    }

    @Synchronized
    fun incorrectQuestionIds(): Set<String> =
        readableDatabase.query("question_progress", arrayOf("question_id"), "attempts > correct", null, null, null, "updated_at DESC")
            .use { cursor -> buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    @Synchronized
    fun bookmarkedQuestionIds(): Set<String> =
        readableDatabase.query("question_progress", arrayOf("question_id"), "bookmarked = 1", null, null, null, null)
            .use { cursor -> buildSet { while (cursor.moveToNext()) add(cursor.getString(0)) } }
}
