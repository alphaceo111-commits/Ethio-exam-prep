package et.ethioexamprep.data

data class PracticeQuestion(
    val id: String,
    val subject: String,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String
)

// Original starter practice questions. These are not presented as official past-paper questions.
object PracticeBank {
    /**
     * Builds a mixed mock set with at most one question per subject before
     * adding any second question from a subject. This keeps short mocks broad.
     */
    fun balancedMockQuestions(questionCount: Int, random: kotlin.random.Random = kotlin.random.Random.Default): List<PracticeQuestion> {
        if (questionCount <= 0 || questions.isEmpty()) return emptyList()

        val remainingBySubject = questions.groupBy { it.subject }
            .mapValues { (_, items) -> items.shuffled(random).toMutableList() }
        val selected = mutableListOf<PracticeQuestion>()

        remainingBySubject.keys.shuffled(random).forEach { subject ->
            if (selected.size < questionCount) {
                remainingBySubject.getValue(subject).removeAt(0).also(selected::add)
            }
        }

        if (selected.size < questionCount) {
            selected += remainingBySubject.values.flatten().shuffled(random)
                .take(questionCount - selected.size)
        }
        return selected
    }

    val questions = listOf(
        PracticeQuestion("math-001", "Mathematics", "Solve: 3x + 5 = 20.", listOf("3", "5", "7", "15"), 1, "Subtract 5 from both sides: 3x = 15. Divide by 3, so x = 5."),
        PracticeQuestion("math-002", "Mathematics", "What is the gradient of y = 2x + 4?", listOf("4", "−2", "2", "6"), 2, "In y = mx + c, the coefficient m is the gradient. Here m = 2."),
        PracticeQuestion("eng-001", "English", "Choose the grammatically correct sentence.", listOf("She go to school.", "She goes to school.", "She going to school.", "She gone to school."), 1, "With a third-person singular subject in the simple present, the verb takes -s or -es."),
        PracticeQuestion("phy-001", "Physics", "What is the SI unit of force?", listOf("Joule", "Watt", "Newton", "Pascal"), 2, "Force is measured in newtons (N), named after Isaac Newton."),
        PracticeQuestion("chem-001", "Chemistry", "The atomic number of an element equals its number of:", listOf("Neutrons", "Protons", "Protons and neutrons", "Electron shells"), 1, "The atomic number is the number of protons in the nucleus."),
        PracticeQuestion("bio-001", "Biology", "Which organelle is the main site of aerobic respiration?", listOf("Ribosome", "Chloroplast", "Mitochondrion", "Golgi apparatus"), 2, "Mitochondria produce most cellular ATP through aerobic respiration."),
        PracticeQuestion("geo-001", "Geography", "Which line is at 0° latitude?", listOf("Prime Meridian", "Equator", "Tropic of Cancer", "Arctic Circle"), 1, "The Equator is the reference line for 0 degrees latitude."),
        PracticeQuestion("hist-001", "History", "A primary historical source is best described as:", listOf("A modern textbook summary", "Evidence created during the period studied", "A recent opinion article", "A fictional account"), 1, "Primary sources originate from the period or people being investigated."),
        PracticeQuestion("econ-001", "Economics", "If demand rises while supply stays constant, the equilibrium price generally:", listOf("Falls", "Rises", "Stays zero", "Cannot change"), 1, "An increase in demand shifts the demand curve right, generally raising equilibrium price."),
        PracticeQuestion("amh-001", "Amharic", "Which writing system is traditionally used to write Amharic?", listOf("Ge'ez (Fidel) script", "Arabic script", "Cyrillic script", "Devanagari script"), 0, "Amharic is written using the Ethiopic script, commonly called Ge'ez or Fidel."),
        PracticeQuestion("amh-002", "Amharic", "In written Amharic, what is the basic role of punctuation?", listOf("To replace every verb", "To organize meaning and pauses", "To change the alphabet", "To remove sentence structure"), 1, "Punctuation helps readers identify sentence boundaries, pauses and relationships between ideas."),
        PracticeQuestion("orm-001", "Afaan Oromoo", "What is the name commonly used for the Latin-based writing system used for Afaan Oromoo?", listOf("Qubee", "Fidel", "Hangul", "Kana"), 0, "Afaan Oromoo is commonly written using Qubee, a Latin-based orthography."),
        PracticeQuestion("orm-002", "Afaan Oromoo", "Why is consistent spelling important in written Afaan Oromoo?", listOf("It removes the need for grammar", "It supports clear and consistent communication", "It changes spoken words", "It replaces vocabulary"), 1, "Consistent orthography helps readers recognize words and understand written communication."),
        PracticeQuestion("civ-001", "Civics Education", "In a constitutional system, what does the rule of law mean?", listOf("Only citizens obey laws", "Everyone, including leaders, is subject to the law", "Leaders are above the law", "Laws apply only during elections"), 1, "The rule of law means public power is exercised under law and no person is above it."),
        PracticeQuestion("civ-002", "Civics Education", "Which action is an example of responsible citizenship?", listOf("Damaging public property", "Ignoring community safety", "Respecting others' rights and civic duties", "Spreading unverified claims"), 2, "Responsible citizenship includes respecting rights, fulfilling duties and contributing to the community."),
        PracticeQuestion("ict-001", "Information Technology", "Which computer component executes instructions and performs calculations?", listOf("Monitor", "CPU", "Keyboard", "Printer"), 1, "The central processing unit (CPU) executes program instructions and performs processing operations."),
        PracticeQuestion("ict-002", "Information Technology", "Which of these is the strongest password practice?", listOf("Use your name and birth year", "Reuse one password everywhere", "Use a long, unique password for each account", "Share passwords with friends"), 2, "Long, unique passwords reduce the risk that one exposed password compromises multiple accounts.")
    )
}
