package com.example.upscmate.data.util

import android.content.Context
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestQuestionEntity
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for loading sample UPSC questions into the database
 */
@Singleton
class UPSCSampleDataLoader @Inject constructor(
    private val questionDao: QuestionDao,
    private val mockTestDao: MockTestDao
) {
    /**
     * Loads sample UPSC questions into the database
     */
    suspend fun loadSampleUPSCQuestions() = withContext(Dispatchers.IO) {
        // Create a mock test for UPSC Prelims 2020
        val mockTestId = createMockTest()
        
        // Add questions to the mock test
        addQuestionsToMockTest(mockTestId)
    }
    
    private suspend fun createMockTest(): Long {
        val mockTest = MockTestEntity(
            title = "UPSC CSE Prelims 2020 - GS Paper 1",
            description = "Sample questions from UPSC Civil Services Preliminary Examination 2020 (General Studies Paper 1)",
            duration = 120, // 2 hours in minutes
            totalQuestions = 20, // Limiting to 20 for sample
            marksPerQuestion = 2,
            negativeMarking = 0.33f, // 1/3rd negative marking
            difficulty = "MEDIUM",
            instructionsHtml = "<p>This test contains sample questions from UPSC CSE Prelims 2020.</p>" +
                "<p>Please read each question carefully and select the correct option.</p>" +
                "<p>There is negative marking of 1/3rd of the marks assigned to each question.</p>",
            passingPercentage = 40f
        )
        
        return mockTestDao.insertMockTest(mockTest)
    }
    
    private suspend fun addQuestionsToMockTest(mockTestId: Long) {
        // Question 1
        val q1 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 1,
            questionText = "Consider the following statements: " +
                "1. Aadhaar metadata cannot be stored for more than three months. " +
                "2. State cannot enter into any contract with private corporations for sharing of Aadhaar data. " +
                "3. Aadhaar is mandatory for obtaining insurance products. " +
                "4. Aadhaar is mandatory for getting benefits funded out of the Consolidated Fund of India. " +
                "Which of the statements given above is/are correct?",
            explanation = "Supreme Court had ruled that Aadhaar metadata can not be stored for more than six " +
                "months. This nullified the provision in the Act, which allowed storage of such data for five " +
                "years. Therefore, statement 1 is not correct. " +
                "The Supreme court in the Aadhaar verdict had defined the welfare schemes as those funded " +
                "from the consolidated fund of India. And it upheld the validity of Section 7 of the Aadhaar Act " +
                "which states that Central or State Governments can make possession of an Aadhaar " +
                "number or Aadhaar authentication mandatory for receipt of subsidies, benefits or services " +
                "funded out of the Consolidated Fund of India. Therefore, statement 4 is correct. " +
                "The same 2018 judgement also held making that Aadhaar mandatory for other services " +
                "apart from welfare schemes as unconstitutional. This includes availing financial services, " +
                "including insurance or even to prevent money laundering in such services. Subsequently, " +
                "IRDAI issued an advisory in January 2019 that clarified that aadhaar is not mandatory for " +
                "obtaining insurance and withdrew its earlier policy of 2017 to make Aadhaar mandatory in " +
                "insurance for preventing money laundering. Therefore, statement 3 is not correct. " +
                "Further, many sections of the Aadhaar Act were struck down. This includes the part of " +
                "section 57 which allowed providing private corporations to verify Aadhaar data which was " +
                "held unconstitutional. Therefore, statement 2 is correct.",
            subject = "Polity",
            topic = "Government Policies and Interventions",
            difficulty = "MEDIUM",
            options = listOf(
                "(a) 1 and 4 only",
                "(b) 2 and 4 only",
                "(c) 3 only",
                "(d) 1, 2 and 3 only"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q1)
        
        // Question 2
        val q2 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 2,
            questionText = "Rajya Sabha has equal powers with Lok Sabha in " +
                "(a) the matter of creating new All India Services " +
                "(b) amending the Constitution " +
                "(c) the removal of the government " +
                "(d) making cut motions",
            explanation = "Rajya Sabha has equal powers with Lok Sabha in the amendment of the constitutional bill. " +
                "Unlike money bill, the constitutional amendment bill has to be approved by both the houses " +
                "of Parliament with special majority. There is no provision of Joint Session in case of " +
                "disagreement, so, Lok Sabha cannot override the decision of Rajya Sabha. " +
                "However, in the matters of formation and removal of government, the Rajya Sabha has " +
                "unequal status with respect to Lok Sabha. Similarly, Rajya Sabha has less powers in the " +
                "matters of finance like making cut motions, passing money bill, etc. vis-a-vis Lok Sabha. " +
                "The Rajya Sabha has been given some special powers which it enjoys exclusively. This " +
                "includes power to authorise the Parliament to create new All-India Services common to both " +
                "the Centre and states (Article 312) by passing a resolution.",
            subject = "Polity",
            topic = "Parliament",
            difficulty = "MEDIUM",
            options = listOf(
                "(a) the matter of creating new All India Services",
                "(b) amending the Constitution",
                "(c) the removal of the government",
                "(d) making cut motions"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q2)
        
        // Question 3
        val q3 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 3,
            questionText = "With reference to the funds under Members of Parliament Local Area Development " +
                "Scheme (MPLADS), which of the following statements are correct? " +
                "1. MPLADS funds must be used to create durable assets like physical infrastructure for " +
                "health, education, etc. " +
                "2. A specified portion of each MP's fund must benefit SC/ST populations. " +
                "3. MPLADS funds are sanctioned on yearly basis and the unused funds cannot be " +
                "carried forward to the next year. " +
                "4. The district authority must inspect at least 10% of all works under implementation " +
                "every year. " +
                "Select the correct answer using the code given below:",
            explanation = "Following are the features of MPLAD scheme: " +
                "All works to meet locally felt infrastructure and development needs, with an emphasis on " +
                "creation of durable assets in the constituency are permissible under MPLADS except those " +
                "prohibited in Annexure-II of the guidelines of MPLAD. Therefore statement 1 is correct. " +
                "Development of Areas inhabited by Scheduled Caste and Scheduled Tribe: M.Ps are to " +
                "recommend every year, works costing at least 15 per cent of the MPLADS entitlement for " +
                "the year for areas inhabited by Scheduled Caste population and 7.5 per cent for areas " +
                "inhabited by S.T. population. In other words, out of an amount of Rs.5 crores, a M.P. shall " +
                "recommend for areas inhabited by S.C. population, Rs.75 lacs and Rs.37.5 lacs for areas " +
                "inhabited by S.T. population. In case there is insufficient tribal population in the area of Lok " +
                "Sabha Member, they may recommend this amount for the creation of community assets in " +
                "tribal areas outside of their constituency but within their State of election. In case a State " +
                "does not have S.T. inhabited areas, this amount may be utilized in S.C. Therefore, " +
                "statement 2 is correct. " +
                "MPLADS Funds are Non-lapsable: Funds released to the District Authority by the " +
                "Government of India are non-lapsable. Funds left in the district can be carried forward for " +
                "utilization in the subsequent years. Therefore, statement 3 is not correct. " +
                "Role of the District Authority: The District Authority's role has been outlined in different " +
                "paragraphs of the MPLAD Guidelines. The District Authority would be responsible for overall " +
                "coordination and supervision of the works under the scheme at the district level and inspect " +
                "at least 10% of the works under implementation every year. Therefore, statement 4 is " +
                "correct.",
            subject = "Polity",
            topic = "Government Policies",
            difficulty = "HARD",
            options = listOf(
                "(a) 1 and 2 only",
                "(b) 3 and 4 only",
                "(c) 1, 2 and 3 only",
                "(d) 1, 2 and 4 only"
            ),
            correctOptionIndex = 3 // Option (d) is correct
        )
        mockTestDao.insertMockTestQuestion(q3)
        
        // Add more questions here...
        // Question 4
        val q4 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 4,
            questionText = "Which one of the following categories of 'Fundamental Rights incorporates against " +
                "untouchability as a form of discrimination? " +
                "(a) Right against Exploitation " +
                "(b) Right to Freedom " +
                "(c) Right to Constitutional Remedies " +
                "(d) Right to Equality",
            explanation = "Untouchability as a form of discrimination goes against the notion of equality amongst " +
                "citizens irrespective of caste. Therefore, it has been incorporated under Article 17 as one of " +
                "the five rights under the spectrum of right to equality (Articles 14-18)",
            subject = "Polity",
            topic = "Fundamental Rights",
            difficulty = "EASY",
            options = listOf(
                "(a) Right against Exploitation",
                "(b) Right to Freedom",
                "(c) Right to Constitutional Remedies",
                "(d) Right to Equality"
            ),
            correctOptionIndex = 3 // Option (d) is correct
        )
        mockTestDao.insertMockTestQuestion(q4)
        
        // Question 5
        val q5 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 5,
            questionText = "In India, separation of judiciary from the executive is enjoined by " +
                "(a) the Preamble of the Constitution " +
                "(b) a Directive Principle of State Policy " +
                "(c) the Seventh Schedule " +
                "(d) the conventional practice",
            explanation = "Article 50 of the Indian Constitution recommends state to take efforts to separate the " +
                "judiciary from the executive in the public services of the State. The Criminal Procedure Code " +
                "(1973) has affected the separation of Judiciary from the Executive in pursuance of Article 50 " +
                "under the Directive Principles of State Policy.",
            subject = "Polity",
            topic = "Separation of Powers",
            difficulty = "MEDIUM",
            options = listOf(
                "(a) the Preamble of the Constitution",
                "(b) a Directive Principle of State Policy",
                "(c) the Seventh Schedule",
                "(d) the conventional practice"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q5)
    }
    
    // Helper function to create a mock test with additional questions
    suspend fun addMoreUPSCQuestions() = withContext(Dispatchers.IO) {
        // Create a new mock test with a different difficulty level
        val mockTestId = createEasyMockTest()
        
        // Add more questions
        addMoreQuestionsToMockTest(mockTestId)
    }
    
    private suspend fun createEasyMockTest(): Long {
        val mockTest = MockTestEntity(
            title = "UPSC CSE Practice Test - Easy",
            description = "Practice questions for UPSC Civil Services Examination (Easy Level)",
            duration = 60, // 1 hour in minutes
            totalQuestions = 15,
            marksPerQuestion = 2,
            negativeMarking = 0.33f,
            difficulty = "EASY",
            instructionsHtml = "<p>This is an easy difficulty practice test for UPSC CSE preparation.</p>" +
                "<p>The test contains 15 questions to be solved in 60 minutes.</p>",
            passingPercentage = 50f
        )
        
        return mockTestDao.insertMockTest(mockTest)
    }
    
    private suspend fun addMoreQuestionsToMockTest(mockTestId: Long) {
        // Add additional questions here..
    }
}