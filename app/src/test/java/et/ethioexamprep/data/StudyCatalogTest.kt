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
    fun everyGradeAndStreamHasTheExpectedSubjectCatalog() {
        (9..10).forEach { grade ->
            val subjects = StudyCatalog.subjectsFor(grade, Stream.NATURAL)
            assertFalse(subjects.isEmpty())
            assertTrue(subjects.containsAll(listOf(
                "English", "Mathematics", "Physics", "Chemistry", "Biology",
                "Geography", "History", "Civics Education", "Economics",
                "Information Technology", "Native Language", "Health and Physical Education"
            )))
            assertEquals(subjects, StudyCatalog.subjectsFor(grade, Stream.SOCIAL))
        }
        (11..12).forEach { grade ->
            assertEquals(Stream.NATURAL.subjects, StudyCatalog.subjectsFor(grade, Stream.NATURAL))
            assertEquals(Stream.SOCIAL.subjects, StudyCatalog.subjectsFor(grade, Stream.SOCIAL))
            assertTrue(StudyCatalog.subjectsFor(grade, Stream.NATURAL).contains("Agriculture"))
            assertTrue(StudyCatalog.subjectsFor(grade, Stream.SOCIAL).contains("Information Technology"))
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
    fun mockExamQuestionSetCoversDifferentSubjectsBeforeRepeating() {
        val questions = PracticeBank.balancedMockQuestions(8, kotlin.random.Random(7))
        assertEquals(8, questions.size)
        assertEquals(8, questions.map { it.subject }.toSet().size)

        val oversized = PracticeBank.balancedMockQuestions(PracticeBank.questions.size + 5, kotlin.random.Random(7))
        assertEquals(PracticeBank.questions.size, oversized.size)
        assertEquals(oversized.size, oversized.map { it.id }.toSet().size)
    }

    @Test
    fun everyOriginalPracticeQuestionHasAUniqueIdAndValidAnswer() {
        val questions = PracticeBank.questions
        assertTrue("Question bank should not be empty", questions.isNotEmpty())
        assertEquals(questions.size, questions.map { it.id }.toSet().size)
        questions.forEach { question ->
            assertTrue("Missing prompt: ${question.id}", question.prompt.isNotBlank())
            assertTrue("Missing explanation: ${question.id}", question.explanation.isNotBlank())
            assertTrue("Invalid answer index: ${question.id}", question.answerIndex in question.choices.indices)
            assertTrue("Too few choices: ${question.id}", question.choices.size >= 4)
        }
    }

    @Test
    fun balancedMockSelectionNeverDuplicatesQuestionsAcrossRandomSeeds() {
        for (seed in 0..100) {
            listOf(0, 1, 4, 8, PracticeBank.questions.size, PracticeBank.questions.size + 10).forEach { requested ->
                val selected = PracticeBank.balancedMockQuestions(requested, kotlin.random.Random(seed))
                assertEquals(minOf(requested.coerceAtLeast(0), PracticeBank.questions.size), selected.size)
                assertEquals(selected.size, selected.map { it.id }.toSet().size)
            }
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
    fun textbookCatalogUsesDistinctGradeSubjectSourcesAndMarksArchiveEditions() {
        assertEquals(
            TextbookCatalog.resources.size,
            TextbookCatalog.resources.map { "${it.grade}:${it.subject}" }.toSet().size
        )
        assertTrue(TextbookCatalog.resources.all { it.grade in 9..12 && it.pdfUrl.startsWith("http") })
        assertTrue(TextbookCatalog.resourcesFor(9, "English").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(10, "English").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(9, "Physics").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(9, "Civics Education").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(9, "Economics").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(10, "Civics Education").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(10, "History").single().currentCurriculumEdition)
        assertEquals(10, TextbookCatalog.resourcesFor(9, "English").single().chapters.size)
        assertEquals(10, TextbookCatalog.resourcesFor(10, "English").single().chapters.size)
        assertFalse(TextbookCatalog.resourcesFor(11, "English").single().currentCurriculumEdition)
        assertTrue(TextbookCatalog.resourcesFor(12, "Chemistry").isEmpty())
    }

    @Test
    fun everyStarterQuestionUsesACataloguedSubject() {
        val availableSubjects = PracticeBank.questions.map { it.subject }.toSet()
        val catalogSubjects = (
            StudyCatalog.subjectsFor(9, Stream.NATURAL) +
            StudyCatalog.subjectsFor(11, Stream.NATURAL) +
            StudyCatalog.subjectsFor(11, Stream.SOCIAL)
        ).toSet()
        assertTrue("Uncatalogued starter subjects: ${availableSubjects - catalogSubjects}",
            catalogSubjects.containsAll(availableSubjects))
    }
}
