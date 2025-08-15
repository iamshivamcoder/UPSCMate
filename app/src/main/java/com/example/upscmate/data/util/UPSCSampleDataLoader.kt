package com.example.upscmate.data.util

import android.content.Context
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.dao.practice.QuestionDao
// Corrected imports for MockTestEntity and MockTestQuestionEntity
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.data.database.entity.practice.MockTestQuestionEntity
import com.example.upscmate.data.database.dao.practice.MockTestDao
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
        // Question 1
        val q1 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 1,
            questionText = "The Parliament of India can make laws on the subjects enumerated in " +
                "(a) Union List only " +
                "(b) Union and Concurrent Lists only " +
                "(c) State List only " +
                "(d) Union, State and Concurrent Lists",
            explanation = "According to the Constitution of India, the Parliament has exclusive powers to make " +
                "laws with respect to any of the matters enumerated in the Union List. Both Parliament and " +
                "State Legislature can make laws with respect to any of the matters enumerated in the " +
                "Concurrent List. In case of contradiction between Central and State laws on a subject in the " +
                "Concurrent List, the Central law prevails. The Parliament can also make laws on State List " +
                "subjects under specific circumstances like when Rajya Sabha passes a resolution, during " +
                "national emergency, etc.",
            subject = "Polity",
            topic = "Parliament",
            difficulty = "EASY",
            options = listOf(
                "(a) Union List only",
                "(b) Union and Concurrent Lists only",
                "(c) State List only",
                "(d) Union, State and Concurrent Lists"
            ),
            correctOptionIndex = 3 // Option (d) is correct
        )
        mockTestDao.insertMockTestQuestion(q1)
        
        // Question 2
        val q2 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 2,
            questionText = "The minimum age required to become the Prime Minister of India is " +
                "(a) 18 years " +
                "(b) 21 years " +
                "(c) 25 years " +
                "(d) 35 years",
            explanation = "The Constitution of India does not specify any minimum age requirement to become " +
                "the Prime Minister of India. However, to become a member of the Lok Sabha, the minimum " +
                "age required is 25 years. Since the Prime Minister is usually the leader of the majority " +
                "party in the Lok Sabha, the effective minimum age to become the Prime Minister of India " +
                "is 25 years.",
            subject = "Polity",
            topic = "Executive",
            difficulty = "EASY",
            options = listOf(
                "(a) 18 years",
                "(b) 21 years",
                "(c) 25 years",
                "(d) 35 years"
            ),
            correctOptionIndex = 2 // Option (c) is correct
        )
        mockTestDao.insertMockTestQuestion(q2)
        
        // Question 3
        val q3 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 3,
            questionText = "Who among the following is the Supreme Commander of the Indian Armed Forces? " +
                "(a) Prime Minister " +
                "(b) President " +
                "(c) Defence Minister " +
                "(d) Chief of Defence Staff",
            explanation = "As per Article 53(2) of the Constitution of India, the supreme command of the " +
                "Defence Forces of the Union is vested in the President of India. However, the President " +
                "exercises this power in accordance with the law. In practice, this power is exercised by " +
                "the Union Cabinet headed by the Prime Minister.",
            subject = "Polity",
            topic = "President",
            difficulty = "EASY",
            options = listOf(
                "(a) Prime Minister",
                "(b) President",
                "(c) Defence Minister",
                "(d) Chief of Defence Staff"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q3)
        
        // Question 4
        val q4 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 4,
            questionText = "Which of the following rivers flows through a rift valley? " +
                "(a) Godavari " +
                "(b) Krishna " +
                "(c) Narmada " +
                "(d) Mahanadi",
            explanation = "Narmada and Tapti rivers flow through rift valleys. The Narmada originates on " +
                "the western flank of the Amarkantak plateau in Madhya Pradesh and flows westwards " +
                "through a rift valley between the Satpura Range in the south and the Vindhya Range " +
                "in the north. The Godavari, Krishna, and Mahanadi rivers flow over the Deccan plateau " +
                "and not through rift valleys.",
            subject = "Geography",
            topic = "Indian Geography",
            difficulty = "EASY",
            options = listOf(
                "(a) Godavari",
                "(b) Krishna",
                "(c) Narmada",
                "(d) Mahanadi"
            ),
            correctOptionIndex = 2 // Option (c) is correct
        )
        mockTestDao.insertMockTestQuestion(q4)
        
        // Question 5
        val q5 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 5,
            questionText = "Which one of the following is NOT a group of Fundamental Rights guaranteed by " +
                "the Constitution of India? " +
                "(a) Right to Equality " +
                "(b) Right against Exploitation " +
                "(c) Right to Property " +
                "(d) Right to Freedom of Religion",
            explanation = "The Right to Property was originally included as a fundamental right under " +
                "Article 31 of the Constitution. However, the 44th Amendment Act, 1978 removed the " +
                "Right to Property from the list of Fundamental Rights and made it only a legal right " +
                "under Article 300A. The current six Fundamental Rights are: Right to Equality, Right " +
                "to Freedom, Right against Exploitation, Right to Freedom of Religion, Cultural and " +
                "Educational Rights, and Right to Constitutional Remedies.",
            subject = "Polity",
            topic = "Fundamental Rights",
            difficulty = "EASY",
            options = listOf(
                "(a) Right to Equality",
                "(b) Right against Exploitation",
                "(c) Right to Property",
                "(d) Right to Freedom of Religion"
            ),
            correctOptionIndex = 2 // Option (c) is correct
        )
        mockTestDao.insertMockTestQuestion(q5)
        
        // Question 6
        val q6 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 6,
            questionText = "Which of the following industries uses bauxite as a raw material? " +
                "(a) Iron and Steel Industry " +
                "(b) Aluminum Industry " +
                "(c) Cement Industry " +
                "(d) Paper Industry",
            explanation = "Bauxite is the primary raw material used in the production of aluminum. Bauxite " +
                "is an ore that contains a large amount of aluminum hydroxide (Al(OH)₃), along with " +
                "other compounds. The aluminum is extracted from bauxite through the Bayer process " +
                "followed by the Hall-Héroult process for electrolysis.",
            subject = "Geography",
            topic = "Industries",
            difficulty = "EASY",
            options = listOf(
                "(a) Iron and Steel Industry",
                "(b) Aluminum Industry",
                "(c) Cement Industry",
                "(d) Paper Industry"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q6)
        
        // Question 7
        val q7 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 7,
            questionText = "The famous Dilwara temples are located in " +
                "(a) Rajasthan " +
                "(b) Maharashtra " +
                "(c) Madhya Pradesh " +
                "(d) Tamil Nadu",
            explanation = "The Dilwara Temples are located in Mount Abu, Rajasthan. These Jain temples " +
                "are renowned for their extraordinary marble carvings and architectural splendor. They were " +
                "built between the 11th and 13th centuries AD by Vastupala and Tejpala, ministers of the " +
                "Solanki rulers of Gujarat.",
            subject = "History",
            topic = "Art and Culture",
            difficulty = "EASY",
            options = listOf(
                "(a) Rajasthan",
                "(b) Maharashtra",
                "(c) Madhya Pradesh",
                "(d) Tamil Nadu"
            ),
            correctOptionIndex = 0 // Option (a) is correct
        )
        mockTestDao.insertMockTestQuestion(q7)
        
        // Question 8
        val q8 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 8,
            questionText = "Which of the following is NOT a greenhouse gas? " +
                "(a) Carbon dioxide " +
                "(b) Methane " +
                "(c) Nitrogen " +
                "(d) Water vapor",
            explanation = "Nitrogen (N₂) is not a greenhouse gas. The main greenhouse gases in the Earth's " +
                "atmosphere are Carbon dioxide (CO₂), Methane (CH₄), Nitrous oxide (N₂O), Ozone (O₃), " +
                "and Water vapor (H₂O). These gases trap heat in the atmosphere, contributing to the " +
                "greenhouse effect. While nitrogen makes up about 78% of Earth's atmosphere, it does " +
                "not absorb infrared radiation and thus does not contribute directly to the greenhouse effect.",
            subject = "Environment",
            topic = "Climate Change",
            difficulty = "EASY",
            options = listOf(
                "(a) Carbon dioxide",
                "(b) Methane",
                "(c) Nitrogen",
                "(d) Water vapor"
            ),
            correctOptionIndex = 2 // Option (c) is correct
        )
        mockTestDao.insertMockTestQuestion(q8)
        
        // Question 9
        val q9 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 9,
            questionText = "Who among the following was the founder of the Brahmo Samaj? " +
                "(a) Raja Ram Mohan Roy " +
                "(b) Dayanand Saraswati " +
                "(c) Jyotiba Phule " +
                "(d) Ishwar Chandra Vidyasagar",
            explanation = "Raja Ram Mohan Roy founded the Brahmo Samaj on August 20, 1828, in Calcutta " +
                "(now Kolkata). It was one of the most influential religious movements of the Bengal " +
                "Renaissance of the 19th century. The Brahmo Samaj emphasized monotheism, rationalism, " +
                "and opposed idolatry, caste rigidity, and other social evils.",
            subject = "History",
            topic = "Modern India",
            difficulty = "EASY",
            options = listOf(
                "(a) Raja Ram Mohan Roy",
                "(b) Dayanand Saraswati",
                "(c) Jyotiba Phule",
                "(d) Ishwar Chandra Vidyasagar"
            ),
            correctOptionIndex = 0 // Option (a) is correct
        )
        mockTestDao.insertMockTestQuestion(q9)
        
        // Question 10
        val q10 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 10,
            questionText = "The term 'Fiscal Policy' refers to " +
                "(a) Money supply in the economy " +
                "(b) Government's revenue and expenditure policy " +
                "(c) Export-Import policy " +
                "(d) Bank's lending policy",
            explanation = "Fiscal policy refers to the use of government revenue and expenditure to " +
                "influence the economy. The main instruments of fiscal policy are government taxation " +
                "and expenditure. Changes in the level and composition of taxation and government " +
                "spending can affect aggregate demand, resource allocation, and income distribution.",
            subject = "Economics",
            topic = "Fiscal Policy",
            difficulty = "EASY",
            options = listOf(
                "(a) Money supply in the economy",
                "(b) Government's revenue and expenditure policy",
                "(c) Export-Import policy",
                "(d) Bank's lending policy"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q10)
        
        // Question 11
        val q11 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 11,
            questionText = "The term 'Chipko Movement' is related to " +
                "(a) Protection of wildlife " +
                "(b) Conservation of forests " +
                "(c) Conservation of water " +
                "(d) Protection of human rights",
            explanation = "The Chipko Movement was a forest conservation movement where villagers, " +
                "especially women, hugged trees to prevent their cutting by contractors. It began in the " +
                "1970s in Uttarakhand (then part of Uttar Pradesh) and was led by environmental activist " +
                "Sundarlal Bahuguna. The name 'Chipko' comes from the Hindi word meaning 'to hug' or " +
                "'to cling to', as the protesters hugged the trees to prevent their felling.",
            subject = "Environment",
            topic = "Environmental Movements",
            difficulty = "EASY",
            options = listOf(
                "(a) Protection of wildlife",
                "(b) Conservation of forests",
                "(c) Conservation of water",
                "(d) Protection of human rights"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q11)
        
        // Question 12
        val q12 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 12,
            questionText = "Which of the following is NOT a member of BRICS? " +
                "(a) Brazil " +
                "(b) Russia " +
                "(c) Indonesia " +
                "(d) China",
            explanation = "BRICS is an acronym for an association of five major emerging national economies: " +
                "Brazil, Russia, India, China, and South Africa. The grouping was originally known as BRIC " +
                "before the inclusion of South Africa in 2010. Indonesia is not a part of BRICS; it is a member " +
                "of other groups such as ASEAN and G20.",
            subject = "International Relations",
            topic = "International Organizations",
            difficulty = "EASY",
            options = listOf(
                "(a) Brazil",
                "(b) Russia",
                "(c) Indonesia",
                "(d) China"
            ),
            correctOptionIndex = 2 // Option (c) is correct
        )
        mockTestDao.insertMockTestQuestion(q12)
        
        // Question 13
        val q13 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 13,
            questionText = "Which of the following is the highest gallantry award in India during peacetime? " +
                "(a) Param Vir Chakra " +
                "(b) Ashok Chakra " +
                "(c) Kirti Chakra " +
                "(d) Shaurya Chakra",
            explanation = "The Ashok Chakra is India's highest peacetime military decoration awarded for " +
                "valor, courageous action or self-sacrifice away from the battlefield. It is the peace time " +
                "equivalent of the Param Vir Chakra, which is India's highest military decoration awarded " +
                "for the highest degree of valor or self-sacrifice in the presence of the enemy.",
            subject = "General Knowledge",
            topic = "Awards and Honors",
            difficulty = "EASY",
            options = listOf(
                "(a) Param Vir Chakra",
                "(b) Ashok Chakra",
                "(c) Kirti Chakra",
                "(d) Shaurya Chakra"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q13)
        
        // Question 14
        val q14 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 14,
            questionText = "Who among the following is known as the 'Father of the Indian Constitution'? " +
                "(a) Jawaharlal Nehru " +
                "(b) Mahatma Gandhi " +
                "(c) Sardar Vallabhbhai Patel " +
                "(d) Dr. B.R. Ambedkar",
            explanation = "Dr. B.R. Ambedkar is known as the 'Father of the Indian Constitution'. He was " +
                "the Chairman of the Constitution Drafting Committee formed by the Constituent Assembly " +
                "to draft the Constitution of India. His expertise in constitutional law and economics made " +
                "him a vital figure in the framing of the Constitution. He is also known for his contributions " +
                "to social reforms and the upliftment of backward classes in India.",
            subject = "Polity",
            topic = "Constitution",
            difficulty = "EASY",
            options = listOf(
                "(a) Jawaharlal Nehru",
                "(b) Mahatma Gandhi",
                "(c) Sardar Vallabhbhai Patel",
                "(d) Dr. B.R. Ambedkar"
            ),
            correctOptionIndex = 3 // Option (d) is correct
        )
        mockTestDao.insertMockTestQuestion(q14)
        
        // Question 15
        val q15 = MockTestQuestionEntity(
            mockTestId = mockTestId,
            orderNumber = 15,
            questionText = "Which of the following is the largest planet in our Solar System? " +
                "(a) Earth " +
                "(b) Jupiter " +
                "(c) Saturn " +
                "(d) Neptune",
            explanation = "Jupiter is the largest planet in our Solar System. It has a diameter of about " +
                "139,822 km, which is over 11 times the diameter of Earth. Jupiter is primarily composed " +
                "of hydrogen and helium and is classified as a gas giant. It has the most prominent system " +
                "of planetary rings in the Solar System, along with having 79 known moons.",
            subject = "Science",
            topic = "Astronomy",
            difficulty = "EASY",
            options = listOf(
                "(a) Earth",
                "(b) Jupiter",
                "(c) Saturn",
                "(d) Neptune"
            ),
            correctOptionIndex = 1 // Option (b) is correct
        )
        mockTestDao.insertMockTestQuestion(q15)
    }
}