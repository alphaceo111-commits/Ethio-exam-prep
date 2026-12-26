package et.ethioexamprep.data

enum class Stream(val title: String, val subjects: List<String>) {
    NATURAL("Natural Science", listOf(
        "English", "Mathematics", "Physics", "Chemistry", "Biology",
        "Information Technology", "Agriculture"
    )),
    SOCIAL("Social Science", listOf(
        "English", "Mathematics", "Geography", "History", "Economics",
        "Information Technology"
    ))
}

data class ArchiveYear(
    val ethiopianYear: Int,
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
    // Subject baseline follows the Ministry of Education's current public fact sheet.
    // Local language offerings and optional subjects can vary by region and school.
    private val commonSecondarySubjects = listOf(
        "English", "Mathematics", "Information Technology", "Physics", "Chemistry",
        "Biology", "Geography", "History", "Civics Education", "Economics",
        "Native Language", "Amharic", "Afaan Oromoo", "Health and Physical Education",
        "Federal Language", "Foreign Language", "Performing and Visual Arts"
    )

    val grades = (9..10).map { grade ->
        GradeCatalog(grade, "Grade $grade", commonSecondarySubjects, false)
    } + listOf(
        GradeCatalog(11, "Grade 11", Stream.NATURAL.subjects, true),
        GradeCatalog(12, "Grade 12", Stream.NATURAL.subjects, true)
    )

    // Ethiopian-calendar archive: past exams through 2018 EC.
    // 2019 EC corresponds to 2026 GC and has not been released yet.
    val archiveYears = (2016..2018).reversed().map { year ->
        ArchiveYear(
            ethiopianYear = year,
            label = "$year EC",
            note = "Past Ethiopian examination year. Only verified original papers will be shown as available."
        )
    }

    val upcomingArchiveYear = ArchiveYear(
        ethiopianYear = 2019,
        label = "2019 EC · Coming soon",
        note = "2019 EC corresponds to 2026 GC. The 2019 EC Ethiopian examination has not been released yet."
    )

    fun subjectsFor(grade: Int, stream: Stream): List<String> =
        when (grade) {
            11, 12 -> stream.subjects
            9, 10 -> commonSecondarySubjects
            else -> emptyList()
        }
}
