package et.ethioexamprep.data

enum class Stream(val title: String, val subjects: List<String>) {
    NATURAL("Natural Science", listOf("Mathematics", "English", "Physics", "Chemistry", "Biology")),
    SOCIAL("Social Science", listOf("Mathematics", "English", "Geography", "History", "Economics"))
}

data class ArchiveYear(
    val gregorianYear: Int,
    val label: String,
    val note: String
)

data class GradeCatalog(
    val grade: Int,
    val title: String,
    val subjects: List<String>,
    val streamRequired: Boolean
)

/**
 * Navigation catalog only. A subject appearing here does not imply that a
 * textbook PDF or verified lesson content has been uploaded.
 */
object StudyCatalog {
    private val commonSecondarySubjects = listOf(
        "Mathematics", "English", "Amharic", "Afaan Oromoo",
        "Physics", "Chemistry", "Biology", "Geography",
        "History", "Civics and Ethical Education", "ICT"
    )

    val grades = (9..10).map { grade ->
        GradeCatalog(grade, "Grade $grade", commonSecondarySubjects, false)
    } + listOf(
        GradeCatalog(11, "Grade 11", Stream.NATURAL.subjects, true),
        GradeCatalog(12, "Grade 12", Stream.NATURAL.subjects, true)
    )

    // Past-paper categories run from 2019 through 2025. 2026 is shown as
    // coming soon because that exam has not yet been released.
    val archiveYears = (2019..2026).reversed().map { year ->
        ArchiveYear(
            gregorianYear = year,
            label = year.toString(),
            note = if (year == 2026) "Coming soon — the 2026 Ethiopian exam has not been released yet." else "Past examination year. Only verified original papers will be shown as available."
        )
    }

    fun subjectsFor(grade: Int, stream: Stream): List<String> =
        when (grade) {
            11, 12 -> stream.subjects
            9, 10 -> commonSecondarySubjects
            else -> emptyList()
        }
}
