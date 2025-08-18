package com.example.upscmate.data.model.practice

import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.model.ValidationResult

// From MockTest.kt
data class MockQuestion(
    val id: Long,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val marks: Int = 2,
    val subject: String,
    val topic: String,
    val difficulty: String
)

data class MockTest(
    val id: Long,
    val title: String,
    val duration: Int, // in minutes
    val difficulty: String,
    val totalQuestions: Int,
    val totalMarks: Int,
    val questions: List<MockQuestion>
)

data class MockTestAttempt(
    val testId: Long,
    val answers: MutableMap<Int, Int>, // questionIndex to selectedOptionIndex
    val startTime: Long,
    var timeRemaining: Int // in minutes
)

data class MockTestResult(
    val testId: Long,
    val score: Int,
    val totalMarks: Int,
    val timeTaken: Int, // in minutes
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val unattempted: Int,
    val questionWiseAnalysis: List<QuestionAnalysis>
)

data class QuestionAnalysis(
    val questionId: Long,
    val correct: Boolean,
    val timeTaken: Int, // in seconds
    val selectedOption: Int?,
    val correctOption: Int
)

// From RealQuestions.kt
data class RealQuestion(
    val id: Long,
    val year: Int,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val subject: String,
    val topic: String,
    val paperNumber: Int = 1  // 1 for GS-I, 2 for CSAT
)

// From Questions2023.kt
// Questions from UPSC CSE Prelims 2023
val questions2023 = listOf(
    RealQuestion(
        id = 1,
        year = 2023,
        questionText = "With reference to Kalamkari art, consider the following statements:\n" +
                      "1. The art involves hand-painting and block-printing on cotton textile.\n" +
                      "2. Natural dyes are used in Kalamkari painting.\n" +
                      "3. It originated in Tamil Nadu.\n" +
                      "Which of the statements given above are correct?",
        options = listOf(
            "1 and 2 only",
            "2 and 3 only",
            "1 and 3 only",
            "1, 2 and 3"
        ),
        correctOptionIndex = 0,
        explanation = "Kalamkari art originated in Andhra Pradesh, not Tamil Nadu. It involves both hand-painting and block-printing on cotton textile using natural dyes.",
        subject = "Art & Culture",
        topic = "Indian Art Forms"
    ),

    RealQuestion(
        id = 2,
        year = 2023,
        questionText = "Consider the following statements:\n" +
                      "1. 'District Mineral Foundation' is a statutory body.\n" +
                      "2. It is established by State Governments through their legislation.\n" +
                      "3. Its objective is to work for the interest and benefit of persons affected by mining-related operations.\n" +
                      "Which of the statements given above is/are correct?",
        options = listOf(
            "1 and 2 only",
            "2 only",
            "1 and 3 only",
            "1, 2 and 3"
        ),
        correctOptionIndex = 2,
        explanation = "District Mineral Foundation (DMF) is a statutory body established under Section 9B of Mines and Minerals (Development and Regulation) Act, 1957. It works for the interest and benefit of persons and areas affected by mining-related operations. It's established through central legislation, not state.",
        subject = "Economy",
        topic = "Mining Sector"
    ),

    RealQuestion(
        id = 3,
        year = 2023,
        questionText = "Consider the following statements:\n" +
                      "1. The percentage of women in the National Assembly of Pakistan is higher than that in the Lok Sabha in India.\n" +
                      "2. The percentage of women in the National Parliament of Sri Lanka is higher than that in the Lok Sabha in India.\n" +
                      "Which of the statements given above is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 0,
        explanation = "Pakistan has a quota system ensuring higher women representation (about 20%) in their National Assembly compared to India's Lok Sabha (around 14%). Sri Lanka has lower women representation than India.",
        subject = "Polity",
        topic = "Women Representation"
    ),

    RealQuestion(
        id = 4,
        year = 2023,
        questionText = "Consider the following statements about PM-PRANAM scheme:\n" +
                      "1. It aims to incentivize states to promote use of alternative fertilizers.\n" +
                      "2. It was launched as a sub-scheme under PM-KISAN.\n" +
                      "Which of the statements given above is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 0,
        explanation = "PM-PRANAM (Programme for Reduction of Nitrogen in Agriculture and Monitoring) aims to reduce the use of chemical fertilizers and incentivize states to promote alternative fertilizers. It is not a sub-scheme under PM-KISAN.",
        subject = "Environment",
        topic = "Government Schemes"
    ),

    RealQuestion(
        id = 5,
        year = 2023,
        questionText = "With reference to Indian economy, consider the following statements:\n" +
                      "1. Foreign Portfolio Investment (FPI) is more stable than Foreign Direct Investment (FDI).\n" +
                      "2. FDI flows have been consistently increasing in the last five years.\n" +
                      "Which of the above statements is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 1,
        explanation = "FDI is considered more stable than FPI as it involves long-term investment in physical assets. FPI can be withdrawn quickly, making it more volatile. FDI flows have shown an increasing trend in recent years.",
        subject = "Economy",
        topic = "Foreign Investment"
    ),

    RealQuestion(
        id = 6,
        year = 2023,
        questionText = "Consider the following statements about National Investigation Agency (NIA):\n" +
                      "1. It was established after the Mumbai terror attacks in 2008.\n" +
                      "2. It deals with terror-related crimes across states without special permission from states.\n" +
                      "Which of the above statements is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 2,
        explanation = "Both statements are correct. NIA was established in 2009 after the 26/11 Mumbai attacks. Under the NIA Act, the agency can investigate terror cases across states without seeking permission from states.",
        subject = "Polity",
        topic = "Security Agencies"
    ),

    RealQuestion(
        id = 7,
        year = 2023,
        questionText = "With reference to dark energy, which of the following statements is correct?",
        options = listOf(
            "It is responsible for expansion of the Universe.",
            "It is a force that holds the nuclei of atoms together.",
            "It is a form of matter that interacts only gravitationally.",
            "It prevents the escape of light from black holes."
        ),
        correctOptionIndex = 0,
        explanation = "Dark energy is a hypothetical form of energy that is thought to permeate all of space and tends to accelerate the expansion of the universe. It is the most accepted hypothesis to explain the observations that the universe appears to be expanding at an accelerating rate.",
        subject = "Science & Technology",
        topic = "Space Science"
    ),

    RealQuestion(
        id = 8,
        year = 2023,
        questionText = "Consider the following statements about Particularly Vulnerable Tribal Groups (PVTGs):\n" +
                      "1. They are classified based on recommendations of the Dhebar Commission.\n" +
                      "2. Forest Rights Act provides habitat rights for PVTGs.\n" +
                      "Which of the above statements is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 2,
        explanation = "PVTGs were classified based on Dhebar Commission report (1973). The Forest Rights Act, 2006 specifically provides for recognition of habitat rights of PVTGs, in addition to other forest rights.",
        subject = "Society",
        topic = "Vulnerable Groups"
    ),

    RealQuestion(
        id = 9,
        year = 2023,
        questionText = "Which of the following is the best description of 'INS Vikrant', recently in news?",
        options = listOf(
            "Nuclear-powered submarine",
            "Indigenous aircraft carrier",
            "Stealth destroyer",
            "Missile frigate"
        ),
        correctOptionIndex = 1,
        explanation = "INS Vikrant is India\'s first indigenous aircraft carrier. It was commissioned into the Indian Navy in September 2022. It\'s the largest warship ever built in India\'s maritime history.",
        subject = "Current Affairs",
        topic = "Defense"
    ),

    RealQuestion(
        id = 10,
        year = 2023,
        questionText = "The term 'Gellen cuff' seen in news refers to:",
        options = listOf(
            "A device to measure blood pressure accurately",
            "A new type of handcuff for law enforcement",
            "A protective gear for athletes",
            "A newly discovered marine species"
        ),
        correctOptionIndex = 0,
        explanation = "The Gellen cuff is a calibration tool used to ensure accurate blood pressure measurements. It helps validate the accuracy of automated blood pressure monitoring devices.",
        subject = "Science & Technology",
        topic = "Medical Technology"
    )

    // Continue with more 2023 questions...
)


// From RealQuestions.kt (preliMockQuestions val)
// Sample questions list
val preliMockQuestions = listOf(
    // 2023 questions (already listed in questions2023, but keeping structure from original file)
    RealQuestion(
        id = 1, // Note: ID conflict with questions2023. Real applications might need unique ID generation or prefixing.
        year = 2023,
        questionText = "With reference to Kalamkari art, consider the following statements:\n" +
                      "1. The art involves hand-painting and block-printing on cotton textile.\n" +
                      "2. Natural dyes are used in Kalamkari painting.\n" +
                      "3. It originated in Tamil Nadu.\n" +
                      "Which of the statements given above are correct?",
        options = listOf(
            "1 and 2 only",
            "2 and 3 only",
            "1 and 3 only",
            "1, 2 and 3"
        ),
        correctOptionIndex = 0,
        explanation = "Kalamkari art originated in Andhra Pradesh, not Tamil Nadu. It involves both hand-painting and block-printing on cotton textile using natural dyes.",
        subject = "Art and Culture",
        topic = "Indian Art Forms"
    ),

    RealQuestion(
        id = 2, // Note: ID conflict
        year = 2023,
        questionText = "Consider the following statements about PM PRANAM scheme:\n" +
                      "1. It aims to reduce the use of chemical fertilizers in agriculture.\n" +
                      "2. Under this scheme, states will get financial incentives for achieving reduction in fertilizer use.\n" +
                      "Which of the statements given above is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 2,
        explanation = "PM PRANAM (Program for Restoration, Awareness, Nourishment and Amelioration of Mother Earth) aims to reduce the use of chemical fertilizers and incentivize states that promote alternative fertilizers and balanced use of chemical fertilizers.",
        subject = "Environment",
        topic = "Government Schemes"
    ),

    // 2022 questions
    RealQuestion(
        id = 3,  // Note: ID conflict
        year = 2022,
        questionText = "Consider the following statements:\n" +
                      "1. Mahatma Gandhi was the founder of Sabarmati Ashram.\n" +
                      "2. Sabarmati Ashram is now a national monument.\n" +
                      "Which of the statements given above is/are correct?",
        options = listOf(
            "1 only",
            "2 only",
            "Both 1 and 2",
            "Neither 1 nor 2"
        ),
        correctOptionIndex = 1,
        explanation = "Sabarmati Ashram was founded by Mahatma Gandhi in 1917 and was declared a national monument in 1951.",
        subject = "Modern History",
        topic = "Indian Freedom Movement"
    ),

    RealQuestion(
        id = 4, // Note: ID conflict
        year = 2022,
        questionText = "Among the following crops, which one is the most important anthropogenic source of both methane and nitrous oxide?",
        options = listOf(
            "Cotton",
            "Rice",
            "Sugarcane",
            "Wheat"
        ),
        correctOptionIndex = 1,
        explanation = "Rice cultivation is a significant anthropogenic source of both methane (through anaerobic decomposition in flooded fields) and nitrous oxide (through nitrogen fertilizer use).",
        subject = "Environment",
        topic = "Climate Change"
    ),

    // 2021 questions
    RealQuestion(
        id = 5, // Note: ID conflict
        year = 2021,
        questionText = "Which of the following is not included in the assets of a commercial bank in India?",
        options = listOf(
            "Advances",
            "Deposits",
            "Investments",
            "Money at call and short notice"
        ),
        correctOptionIndex = 1,
        explanation = "Deposits are liabilities for a commercial bank, not assets. Assets include advances, investments, and money at call and short notice.",
        subject = "Economy",
        topic = "Banking"
    )
    // Add more questions here...
)


// From MockTestConfig.kt
data class MockTestConfig(
    val enableProgressiveCaching: Boolean = false,
    val maxCachedQuestions: Int = 50,
    val questionCacheTimeout: Long = 30 * 60 * 1000,  // 30 minutes
    val enableBackgroundPreloading: Boolean = false
)

// From QuestionValidation.kt
object QuestionValidation {
    fun validateQuestion(question: QuestionEntity): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (question.questionText.isBlank()) {
            errors.add("Question text cannot be empty")
        }
        
        if (question.difficulty !in 1..5) {
            errors.add("Difficulty must be between 1 and 5")
        }
        
        if (question.marks <= 0) {
            errors.add("Marks must be greater than 0")
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
    
    fun validateOptions(options: List<QuestionOptionEntity>): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (options.isEmpty()) {
            errors.add("At least one option is required")
        }
        
        val hasCorrectAnswer = options.any { it.isCorrect }
        if (!hasCorrectAnswer) {
            errors.add("At least one correct answer is required")
        }
        
        options.forEach { option ->
            if (option.optionText.isBlank()) {
                errors.add("Option text cannot be empty")
            }
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
}

// From PrelimsQuestionBank.kt
object PrelimsQuestionBank {
    // Subject Categories for easy filtering
    val subjects = listOf(
        "History",
        "Geography",
        "Polity",
        "Economy",
        "Environment",
        "Science & Technology",
        "Current Affairs",
        "Art & Culture"
    )
    
    // Years available
    val years = listOf(2023, 2022, 2021, 2020, 2019, 2018)

    // All questions in a single list
    val allQuestions = listOf(
        // 2023 questions
        RealQuestion(
            id = 1, // Note: ID conflict with questions2023 and preliMockQuestions.
            year = 2023,
            questionText = "With reference to Kalamkari art, consider the following statements:\n" +
                      "1. The art involves hand-painting and block-printing on cotton textile.\n" +
                      "2. Natural dyes are used in Kalamkari painting.\n" +
                      "3. It originated in Tamil Nadu.\n" +
                      "Which of the statements given above are correct?",
            options = listOf(
                "1 and 2 only",
                "2 and 3 only",
                "1 and 3 only",
                "1, 2 and 3"
            ),
            correctOptionIndex = 0,
            explanation = "Kalamkari art originated in Andhra Pradesh, not Tamil Nadu. It involves both hand-painting and block-printing on cotton textile using natural dyes.",
            subject = "Art & Culture",
            topic = "Indian Art Forms"
        )
        // Add more questions...
    )

    // Helper functions for filtering
    fun getQuestionsByYear(year: Int) = allQuestions.filter { it.year == year }
    
    fun getQuestionsBySubject(subject: String) = allQuestions.filter { it.subject == subject }
    
    fun getQuestionsByYearAndSubject(year: Int, subject: String) = 
        allQuestions.filter { it.year == year && it.subject == subject }

    fun getRandomQuestions(count: Int) = allQuestions.shuffled().take(count)
    
    fun getRandomQuestionsByYear(year: Int, count: Int) = 
        getQuestionsByYear(year).shuffled().take(count)
    
    fun getRandomQuestionsBySubject(subject: String, count: Int) = 
        getQuestionsBySubject(subject).shuffled().take(count)
}
