package et.ethioexamprep.data

data class TextbookChapter(
    val number: Int,
    val title: String,
    val firstPage: Int
)

data class TextbookResource(
    val grade: Int,
    val subject: String,
    val title: String,
    val pdfUrl: String,
    val sourceNote: String,
    val currentCurriculumEdition: Boolean = false,
    val chapters: List<TextbookChapter> = emptyList()
)

/**
 * External source catalogue. The app opens the original host's PDF instead of
 * copying or redistributing copyrighted textbook pages.
 *
 * Current curriculum links are distinguished from older Ministry archive links.
 * The 2020 Telegram list is an official Ministry source list, but its older PDFs
 * must still be checked against the edition used by each school.
 */
object TextbookCatalog {
    private const val LEGACY_NOTE =
        "Source: Ministry of Education official Telegram textbook list (2020). This is an archive edition; confirm it matches your school's current curriculum before relying on it."

    val resources: List<TextbookResource> = listOf(
        TextbookResource(
            9, "English", "Grade 9 English Student Textbook (2022)",
            "https://learn-english.moe.gov.et/storage/English%20Textbook/15.%20English%20Grade%209%20TextbookFinal_June%2030.pdf",
            "Ministry of Education digital English textbook library · 2022 edition.",
            currentCurriculumEdition = true,
            chapters = listOf(
                TextbookChapter(1, "Living in Urban Areas", 1),
                TextbookChapter(2, "Study Skills", 32),
                TextbookChapter(3, "Traffic Accident", 60),
                TextbookChapter(4, "National Parks", 86),
                TextbookChapter(5, "Horticulture", 106),
                TextbookChapter(6, "Poverty in Ethiopia", 123),
                TextbookChapter(7, "Community Services", 141),
                TextbookChapter(8, "Communicable Diseases", 160),
                TextbookChapter(9, "Fairness and Equity", 180),
                TextbookChapter(10, "The Internet", 203)
            )
        ),
        TextbookResource(
            10, "English", "Grade 10 English Student Textbook (2023)",
            "https://www.anrseb.gov.et/wp-content/uploads/New_Text_Books/Grade10/G10-English-STB-2023-ANRSEB.pdf",
            "Federal Ministry of Education textbook, first published August 2023; hosted by Amhara National Regional State Education Bureau.",
            currentCurriculumEdition = true,
            chapters = listOf(
                TextbookChapter(1, "Population Growth", 1),
                TextbookChapter(2, "Travel Behaviors", 37),
                TextbookChapter(3, "Punctuality", 65),
                TextbookChapter(4, "Tourist Attractions", 92),
                TextbookChapter(5, "Honey Processing", 119),
                TextbookChapter(6, "Migration", 144),
                TextbookChapter(7, "Branding Ethiopia and National Identity", 175),
                TextbookChapter(8, "The Healing Power of Plants", 217),
                TextbookChapter(9, "Multilingualism", 243),
                TextbookChapter(10, "Digital Vs Satellite Television", 273)
            )
        ),
        TextbookResource(9, "Mathematics", "Grade 9 Mathematics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/MATHEMATICS%20STUDENT%20TEXTBOOK%20GRADE%209%20all%20units%20in%20one%20-%20Unknown_289.pdf", LEGACY_NOTE),
        TextbookResource(9, "Amharic", "Grade 9 Amharic Language Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Amharic%20Language%20Student%20Textbook%20Grade%209%20-%20user_290.pdf", LEGACY_NOTE),
        TextbookResource(9, "Physics", "Grade 9 Physics Student Textbook (2023)",
            "https://mettu.et/wp-content/uploads/2025/01/G9-Physics.pdf",
            "FDRE Ministry of Education Grade 9 Physics student textbook (2023); mirrored by Mettu ET and Hawassa University.",
            currentCurriculumEdition = true),
        TextbookResource(9, "Geography", "Grade 9 Geography Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Geography%20Student%20Textbook%20Grade%209%20All%20Units%20in%20One%20-%20Unknown_292.pdf", LEGACY_NOTE),
        TextbookResource(9, "Information Technology", "Grade 9 ICT Student Textbook",
            "http://www.moe.gov.et/documents/20182/42882/ICT+Student+Textbook+-+Grade+9.pdf/7af1b7f1-1d48-4b04-b04a-99b876463373", LEGACY_NOTE),
        TextbookResource(9, "Civics Education", "Grade 9 Citizenship Education Student Textbook (2023)",
            "https://mettu.et/wp-content/uploads/2025/01/G9-Citizenship-STB-2023-web.pdf",
            "FDRE Ministry of Education Grade 9 Citizenship Education student textbook (2023,
            currentCurriculumEdition = true), ISBN 978-99990-0-080-2; mirrored by Mettu ET."),
        TextbookResource(9, "Economics", "Grade 9 Economics Student Textbook (2023)",
            "https://mettu.et/wp-content/uploads/2025/01/G9-Economics-STB-2023-web.pdf",
            "FDRE Ministry of Education Grade 9 Economics student textbook (2023,
            currentCurriculumEdition = true), ISBN 978-99990-0-056-7; mirrored by Mettu ET and Hawassa University."),
        TextbookResource(9, "Chemistry", "Grade 9 Chemistry Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Chemistry%20Student%20Textbook%20Grade%209%20-%20LALU_314.pdf", LEGACY_NOTE),

        TextbookResource(10, "History", "Grade 10 History Student Textbook (2023)",
            "https://mettu.et/wp-content/uploads/2025/01/G10-History-STB-2023-web.pdf",
            "FDRE Ministry of Education Grade 10 History student textbook (2023,
            currentCurriculumEdition = true), ISBN 978-99990-0-065-9; mirrored by Mettu ET and Hawassa University."),
        TextbookResource(10, "Mathematics", "Grade 10 Mathematics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Mathematics%20Student%20Textbook%20Grade%2010%20-%20administrator_295.pdf", LEGACY_NOTE),
        TextbookResource(10, "Amharic", "Grade 10 Amharic Language Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Amharic%20Language%20Student%20Textbook%20Grade%2010%20-%20user_296.pdf", LEGACY_NOTE),
        TextbookResource(10, "Physics", "Grade 10 Physics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Physics%20Student%20Textbook%20Grade%2010%20-%20Unknown_297.pdf", LEGACY_NOTE),
        TextbookResource(10, "Geography", "Grade 10 Geography Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Geography%20Student%20Textbook%20Grade%2010%20-%20Unknown_298.pdf", LEGACY_NOTE),
        TextbookResource(10, "Information Technology", "Grade 10 ICT Student Textbook",
            "http://lib.moe.gov.et/get/pdf/ICT%20Student%20Textbook%20Grade%2010%20-%20Unknown_300.pdf", LEGACY_NOTE),
        TextbookResource(10, "Civics Education", "Grade 10 Citizenship Education Student Textbook (2023)",
            "https://mettu.et/wp-content/uploads/2025/01/G10-Citizenship-STB-2023-web.pdf",
            "FDRE Ministry of Education Grade 10 Citizenship Education student textbook (2023,
            currentCurriculumEdition = true), ISBN 978-99990-0-061-9; mirrored by Mettu ET."),

        TextbookResource(11, "Mathematics", "Grade 11 Mathematics Student Textbook",
            "http://www.moe.gov.et/documents/20182/42882/Mathematics+%E2%80%93+Student+Textbook+%E2%80%93+Grade+11/d605d740-e538-490d-8aa6-42d86dbd1122?version=1.0&download=true", LEGACY_NOTE),
        TextbookResource(11, "Amharic", "Grade 11 Amharic Language Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Amharic%20Language%20Student%20Textbook%20Grade%2011%20-%20user_303.pdf", LEGACY_NOTE),
        TextbookResource(11, "Physics", "Grade 11 Physics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Physics%20Student%20Textbook%20Grade%2011%20-%20Unknown_304.pdf", LEGACY_NOTE),
        TextbookResource(11, "Geography", "Grade 11 Geography Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Geography%20Student%20Textbook%20Grade%2011%20-%20Unknown_305.pdf", LEGACY_NOTE),
        TextbookResource(11, "English", "Grade 11 English Student Textbook",
            "http://lib.moe.gov.et/get/pdf/English%20Student%20Textbook%20Grade%2011%20-%20Unknown_315.pdf", LEGACY_NOTE),
        TextbookResource(11, "Information Technology", "Grade 11 ICT Student Textbook",
            "http://lib.moe.gov.et/get/pdf/ICT%20Student%20Textbook%20Grade%2011%20-%20Unknown_306.pdf", LEGACY_NOTE),
        TextbookResource(11, "Civics Education", "Grade 11 Civics and Ethical Education Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Civics%20and%20Ethical%20Education%20Student%20Textbook%20Grade%2011%20-%20ABBA4_307.pdf", LEGACY_NOTE),

        TextbookResource(12, "Mathematics", "Grade 12 Mathematics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Mathematics%20Student%20Textbook%20Grade%2012%20-%20Unknown_308.pdf", LEGACY_NOTE),
        TextbookResource(12, "Amharic", "Grade 12 Amharic Language Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Amharic%20Language%20Student%20Textbook%20Grade%2012%20-%20user_309.pdf", LEGACY_NOTE),
        TextbookResource(12, "Physics", "Grade 12 Physics Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Physics%20Student%20Textbook%20Grade%2012%20-%20Unknown_310.pdf", LEGACY_NOTE),
        TextbookResource(12, "Geography", "Grade 12 Geography Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Geography%20Student%20Textbook%20Grade%2012%20-%20Unknown_311.pdf", LEGACY_NOTE),
        TextbookResource(12, "English", "Grade 12 English Student Textbook",
            "http://lib.moe.gov.et/get/pdf/English%20Student%20Textbook%20Grade%2012%20-%20Unknown_321.pdf", LEGACY_NOTE),
        TextbookResource(12, "Information Technology", "Grade 12 ICT Student Textbook",
            "http://lib.moe.gov.et/get/pdf/ICT%20Student%20Textbook%20Grade%2012%20-%20Unknown_312.pdf", LEGACY_NOTE),
        TextbookResource(12, "Civics Education", "Grade 12 Civics and Ethical Education Student Textbook",
            "http://lib.moe.gov.et/get/pdf/Civics%20and%20Ethical%20Education%20Student%20Textbook%20Grade%2012%20-%20ABBA4_313.pdf", LEGACY_NOTE)
    )

    fun resourcesFor(grade: Int, subject: String): List<TextbookResource> =
        resources.filter { it.grade == grade && it.subject == subject }
}
