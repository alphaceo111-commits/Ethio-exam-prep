package et.ethioexamprep.data

enum class Stream(val title: String, val subjects: List<String>) {
    NATURAL("Natural Science", listOf("Mathematics", "English", "Physics", "Chemistry", "Biology")),
    SOCIAL("Social Science", listOf("Mathematics", "English", "Geography", "History", "Economics"))
}

data class ArchiveYear(val label: String, val note: String)

object StudyCatalog {
    val archiveYears = listOf(
        ArchiveYear("2019", "Documents are added only after source verification."),
        ArchiveYear("2018", "Documents are added only after source verification."),
        ArchiveYear("2017", "Documents are added only after source verification."),
        ArchiveYear("2016", "Documents are added only after source verification.")
    )
}
