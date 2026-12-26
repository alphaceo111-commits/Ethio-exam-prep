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

    // Archive categories cover 2019 through the current calendar year.
    // They are not claims that a paper for every year is available.
    val archiveYears = (2019..2026).reversed().map { year ->
        ArchiveYear(
            gregorianYear = year,
            label = year.toString(),
            note = "Verified papers are shown here only after the original document and source are checked."
        )
    }

    fun subjectsFor(grade: Int, stream: Stream): List<String> =
        when (grade) {
            11, 12 -> stream.subjects
            9, 10 -> commonSecondarySubjects
            else -> emptyList()
        }
}
