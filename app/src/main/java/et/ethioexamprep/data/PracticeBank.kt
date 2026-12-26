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
            .mapValues { entry -> entry.value.shuffled(random).toMutableList() }
        val selected = mutableListOf<PracticeQuestion>()

        remainingBySubject.keys.shuffled(random).forEach { subject ->
            if (selected.size < questionCount) {
                selected.add(remainingBySubject.getValue(subject).removeAt(0))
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
        PracticeQuestion("ict-002", "Information Technology", "Which of these is the strongest password practice?", listOf("Use your name and birth year", "Reuse one password everywhere", "Use a long, unique password for each account", "Share passwords with friends"), 2, "Long, unique passwords reduce the risk that one exposed password compromises multiple accounts."),
        PracticeQuestion("math-003", "Mathematics", "A triangle has base 8 cm and height 5 cm. What is its area?", listOf("13 cm²", "20 cm²", "40 cm²", "80 cm²"), 1, "The area is one half times base times height: ½ × 8 × 5 = 20 cm²."),
        PracticeQuestion("math-004", "Mathematics", "Solve: 2(x − 3) = 10.", listOf("2", "5", "8", "13"), 2, "Divide both sides by 2 to get x − 3 = 5, then add 3: x = 8."),
        PracticeQuestion("eng-002", "English", "Choose the correct completion: Neither of the students ___ absent today.", listOf("are", "were", "is", "have"), 2, "Neither is singular in this construction, so it takes the singular verb 'is'."),
        PracticeQuestion("eng-003", "English", "Change to reported speech: She said, “I am tired.”", listOf("She said that I am tired.", "She said that she was tired.", "She says she tired.", "She said she is tiring."), 1, "In standard backshifted reported speech, 'am' changes to 'was' and 'I' changes to 'she'."),
        PracticeQuestion("phy-002", "Physics", "A runner covers 120 metres in 10 seconds. What is the average speed?", listOf("10 m/s", "12 m/s", "120 m/s", "1,200 m/s"), 1, "Average speed equals distance divided by time: 120 ÷ 10 = 12 m/s."),
        PracticeQuestion("phy-003", "Physics", "In a simple series circuit, which quantity is the same through every component?", listOf("Voltage", "Resistance", "Current", "Power"), 2, "A series circuit has only one path, so the same current passes through every component."),
        PracticeQuestion("chem-002", "Chemistry", "A solution with pH 3 is best described as:", listOf("Acidic", "Neutral", "Alkaline", "Pure water"), 0, "A pH below 7 indicates an acidic solution; pH 3 is acidic."),
        PracticeQuestion("chem-003", "Chemistry", "Isotopes of the same element have:", listOf("Different proton numbers", "The same proton number but different neutron numbers", "The same neutron number only", "Different chemical symbols always"), 1, "Isotopes share the same atomic number (proton count) but differ in neutron count."),
        PracticeQuestion("bio-002", "Biology", "In which cell structure does photosynthesis take place in green plants?", listOf("Mitochondrion", "Nucleus", "Chloroplast", "Ribosome"), 2, "Chloroplasts contain chlorophyll and the internal membranes where photosynthesis occurs."),
        PracticeQuestion("bio-003", "Biology", "Which substance in red blood cells binds and transports most oxygen?", listOf("Insulin", "Haemoglobin", "Starch", "Bile"), 1, "Haemoglobin is the oxygen-binding protein in red blood cells."),
        PracticeQuestion("geo-002", "Geography", "Which coordinate line is 0° longitude?", listOf("Equator", "Prime Meridian", "Tropic of Capricorn", "International Date Line"), 1, "The Prime Meridian is defined as 0 degrees longitude."),
        PracticeQuestion("geo-003", "Geography", "The Great Rift Valley is part of which major geological feature?", listOf("A mid-ocean ridge only", "The East African Rift system", "The Himalayan fold belt", "The Amazon basin"), 1, "The Ethiopian Rift forms part of the East African Rift system, a zone of continental extension."),
        PracticeQuestion("hist-002", "History", "In which year did the Battle of Adwa take place?", listOf("1882", "1896", "1905", "1935"), 1, "Ethiopian forces defeated the Italian invasion at Adwa in 1896."),
        PracticeQuestion("hist-003", "History", "The ancient Kingdom of Aksum is especially known for its:", listOf("Stone stelae and long-distance trade", "Steam engines", "Mayan temples", "Atlantic plantations"), 0, "Aksum was a major ancient state known for monumental stelae, coinage and Red Sea trade."),
        PracticeQuestion("econ-002", "Economics", "Opportunity cost is:", listOf("The total money in a bank", "The next-best alternative given up when a choice is made", "A tax paid on imports", "The price of every product combined"), 1, "Opportunity cost measures the value of the best alternative forgone."),
        PracticeQuestion("econ-003", "Economics", "Inflation is best defined as:", listOf("A sustained general rise in prices", "A fall in the population", "An increase in one product's quality", "A decrease in all wages"), 0, "Inflation is a sustained increase in the general price level, reducing money's purchasing power."),
        PracticeQuestion("civ-003", "Civics Education", "The separation of powers divides government authority among:", listOf("Only the police and military", "Legislative, executive and judicial branches", "Private companies", "Local markets"), 1, "Separation of powers distributes law-making, implementation and adjudication among distinct branches."),
        PracticeQuestion("civ-004", "Civics Education", "Which statement best describes freedom of expression in a constitutional democracy?", listOf("People may express views subject to lawful limits protecting others' rights", "Only elected officials may speak", "All criticism is automatically illegal", "The right applies only during elections"), 0, "Freedom of expression protects the communication of ideas while allowing narrowly defined lawful limits."),
        PracticeQuestion("ict-003", "Information Technology", "What decimal number is represented by the binary value 1010₂?", listOf("8", "9", "10", "12"), 2, "1010₂ = 1×8 + 0×4 + 1×2 + 0×1 = 10."),
        PracticeQuestion("ict-004", "Information Technology", "A message that impersonates a trusted service to steal a password is an example of:", listOf("Defragmentation", "Phishing", "Compression", "Formatting"), 1, "Phishing uses deceptive messages or websites to trick people into revealing sensitive information."),
        PracticeQuestion("agr-001", "Agriculture", "Which soil organisms form a beneficial nitrogen-fixing association with the roots of many legumes?", listOf("Rhizobium bacteria", "Yeast", "Viruses", "Earthworms"), 0, "Rhizobium bacteria live in root nodules of many legumes and convert atmospheric nitrogen into usable forms."),
        PracticeQuestion("agr-002", "Agriculture", "A key benefit of crop rotation is that it can:", listOf("Increase the same pest every season", "Help maintain soil fertility and interrupt pest cycles", "Remove all need for water", "Prevent all weeds permanently"), 1, "Rotating crops with different nutrient needs and pest relationships can support soil health and reduce recurring pest pressure.")
    )
}
