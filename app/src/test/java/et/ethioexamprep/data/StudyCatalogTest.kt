package et.ethioexamprep.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyCatalogTest {
    @Test
    fun archiveStopsAt2018EcAndMarks2019AsUpcoming() {
        assertEquals(listOf(2018, 2017, 2016), StudyCatalog.archiveYears.map { it.ethiopianYear })
        assertEquals(2019, StudyCatalog.upcomingArchiveYear.ethiopianYear)
        assertTrue(StudyCatalog.upcomingArchiveYear.note.contains("has not been released"))
    }

    @Test
    fun everyGradeAndStreamHasAVisibleSubjectCatalog() {
        (9..10).forEach { grade ->
            assertFalse(StudyCatalog.subjectsFor(grade, Stream.NATURAL).isEmpty())
            assertFalse(StudyCatalog.subjectsFor(grade, Stream.SOCIAL).isEmpty())
        }
        (11..12).forEach { grade ->
            assertEquals(Stream.NATURAL.subjects, StudyCatalog.subjectsFor(grade, Stream.NATURAL))
            assertEquals(Stream.SOCIAL.subjects, StudyCatalog.subjectsFor(grade, Stream.SOCIAL))
        }
    }

    @Test
    fun originalPracticeQuestionsHaveValidAnswersAndUniqueIds() {
        val questions = PracticeBank.questions
        assertTrue(questions.isNotEmpty())
        assertEquals(questions.size, questions.map { it.id }.toSet().size)
        questions.forEach { question ->
            assertTrue(question.choices.size >= 2)
            assertTrue(question.answerIndex in question.choices.indices)
            assertTrue(question.prompt.isNotBlank())
            assertTrue(question.explanation.isNotBlank())
        }
    }

    @Test
    fun examTimerUsesAbsoluteDeadlineAcrossAppRestarts() {
        val deadline = 120_000L
        assertEquals(120, remainingExamSeconds(deadline, 0L))
        assertEquals(60, remainingExamSeconds(deadline, 60_001L))
        assertEquals(1, remainingExamSeconds(deadline, 119_001L))
        assertEquals(0, remainingExamSeconds(deadline, 120_000L))
        assertEquals(0, remainingExamSeconds(deadline, 130_000L))
        assertEquals(0, remainingExamSeconds(0L, 0L))
    }

    @Test
    fun examAttemptScoreIsCalculatedSafely() {
        assertEquals(75, ExamAttempt(1, "mock_exam", "Mixed subjects", 8, 6, 1L).scorePercent)
        assertEquals(0, ExamAttempt(2, "mock_exam", "Mixed subjects", 0, 0, 2L).scorePercent)
    }

    @Test
    fun starterQuestionBankCoversEveryListedSecondarySubject() {
        val availableSubjects = PracticeBank.questions.map { it.subject }.toSet()
        val requiredSubjects = (StudyCatalog.subjectsFor(9, Stream.NATURAL) +
            StudyCatalog.subjectsFor(11, Stream.NATURAL) +
            StudyCatalog.subjectsFor(11, Stream.SOCIAL)).toSet()
        assertTrue("Missing starter subjects: ${requiredSubjects - availableSubjects}",
            availableSubjects.containsAll(requiredSubjects))
    }
}
