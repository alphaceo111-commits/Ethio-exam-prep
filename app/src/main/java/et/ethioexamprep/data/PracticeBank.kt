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
    val questions = listOf(
        PracticeQuestion("math-001", "Mathematics", "Solve: 3x + 5 = 20.", listOf("3", "5", "7", "15"), 1, "Subtract 5 from both sides: 3x = 15. Divide by 3, so x = 5."),
        PracticeQuestion("math-002", "Mathematics", "What is the gradient of y = 2x + 4?", listOf("4", "−2", "2", "6"), 2, "In y = mx + c, the coefficient m is the gradient. Here m = 2."),
        PracticeQuestion("eng-001", "English", "Choose the grammatically correct sentence.", listOf("She go to school.", "She goes to school.", "She going to school.", "She gone to school."), 1, "With a third-person singular subject in the simple present, the verb takes -s or -es."),
        PracticeQuestion("phy-001", "Physics", "What is the SI unit of force?", listOf("Joule", "Watt", "Newton", "Pascal"), 2, "Force is measured in newtons (N), named after Isaac Newton."),
        PracticeQuestion("chem-001", "Chemistry", "The atomic number of an element equals its number of:", listOf("Neutrons", "Protons", "Protons and neutrons", "Electron shells"), 1, "The atomic number is the number of protons in the nucleus."),
        PracticeQuestion("bio-001", "Biology", "Which organelle is the main site of aerobic respiration?", listOf("Ribosome", "Chloroplast", "Mitochondrion", "Golgi apparatus"), 2, "Mitochondria produce most cellular ATP through aerobic respiration."),
        PracticeQuestion("geo-001", "Geography", "Which line is at 0° latitude?", listOf("Prime Meridian", "Equator", "Tropic of Cancer", "Arctic Circle"), 1, "The Equator is the reference line for 0 degrees latitude."),
        PracticeQuestion("hist-001", "History", "A primary historical source is best described as:", listOf("A modern textbook summary", "Evidence created during the period studied", "A recent opinion article", "A fictional account"), 1, "Primary sources originate from the period or people being investigated."),
        PracticeQuestion("econ-001", "Economics", "If demand rises while supply stays constant, the equilibrium price generally:", listOf("Falls", "Rises", "Stays zero", "Cannot change"), 1, "An increase in demand shifts the demand curve right, generally raising equilibrium price.")
    )
}
