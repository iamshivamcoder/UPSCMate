package com.example.upscmate.data.model.practice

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