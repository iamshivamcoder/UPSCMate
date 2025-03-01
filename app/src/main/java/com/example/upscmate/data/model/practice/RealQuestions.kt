package com.example.upscmate.data.model.practice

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

// Sample questions list
val preliMockQuestions = listOf(
    // 2023 questions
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
        subject = "Art and Culture",
        topic = "Indian Art Forms"
    ),

    RealQuestion(
        id = 2,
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
        id = 3,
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
        id = 4,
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
        id = 5,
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
    ),

    // Add more questions here...
)