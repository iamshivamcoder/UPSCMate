package com.example.upscmate.data.remote

import com.example.upscmate.domain.mapper.practice.QuestionMapper
import com.example.upscmate.domain.model.practice.Question
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseQuestionRepository @Inject constructor(
    firestore: FirebaseFirestore,
    private val mapper: QuestionMapper
) {
    private val questionsCollection = firestore.collection("questions")
    private val optionsCollection = firestore.collection("questionOptions")

    suspend fun addQuestion(question: Question): String {
        // First add the question
        val questionMap = hashMapOf<String, Any>( // Ensure values are Any
            "text" to question.text,
            "topicId" to question.topicId,
            "difficulty" to question.difficulty,
            "createdAt" to System.currentTimeMillis(),
            "lastUpdatedAt" to System.currentTimeMillis()
        )
        question.explanation?.let { questionMap["explanation"] = it } // Add only if not null
        
        val docRef = questionsCollection.add(questionMap).await()
        val questionId = docRef.id
        
        // Then add each option
        question.options.forEachIndexed { index, option ->
            val optionMap = hashMapOf(
                "questionId" to questionId,
                "text" to option,
                "isCorrect" to (index == question.correctOptionIndex),
                "optionIndex" to index
            )
            optionsCollection.add(optionMap).await()
        }
        
        return questionId
    }
    
    suspend fun getAllQuestions(): List<Question> {
        val questionsSnapshot = questionsCollection.orderBy("createdAt", Query.Direction.DESCENDING).get().await()
        val questions = mutableListOf<Question>()
        
        for (questionDoc in questionsSnapshot.documents) {
            val questionId = questionDoc.id
            val questionData = questionDoc.data ?: continue
            
            // Fetch options for this question
            val optionsSnapshot = optionsCollection
                .whereEqualTo("questionId", questionId)
                .orderBy("optionIndex")
                .get()
                .await()
                
            val options = optionsSnapshot.documents.mapNotNull { it.getString("text") }
            val correctIndex = optionsSnapshot.documents.indexOfFirst { 
                it.getBoolean("isCorrect") == true 
            }
            
            if (options.isNotEmpty() && correctIndex >= 0) {
                questions.add(
                    Question(
                        id = questionId,
                        text = questionData["text"] as String,
                        options = options,
                        topicId = (questionData["topicId"] as Number).toLong(),
                        difficulty = (questionData["difficulty"] as Number).toInt(),
                        correctOptionIndex = correctIndex,
                        explanation = questionData["explanation"] as? String,
                        index = 0,
                        selectedOption = null
                    )
                )
            }
        }
        
        return questions
    }

    suspend fun getQuestionsByTopic(topicId: Long): List<Question> {
        val questionsSnapshot = questionsCollection
            .whereEqualTo("topicId", topicId)
            .get()
            .await()

        val questions = mutableListOf<Question>()

        for (questionDoc in questionsSnapshot.documents) {
            val questionId = questionDoc.id
            val questionData = questionDoc.data ?: continue

            // Fetch options for this question
            val optionsSnapshot = optionsCollection
                .whereEqualTo("questionId", questionId)
                .orderBy("optionIndex")
                .get()
                .await()

            val options = optionsSnapshot.documents.mapNotNull { it.getString("text") }
            val correctIndex = optionsSnapshot.documents.indexOfFirst {
                it.getBoolean("isCorrect") == true
            }

            if (options.isNotEmpty() && correctIndex >= 0) {
                questions.add(
                    Question(
                        id = questionId,
                        text = questionData["text"] as String,
                        options = options,
                        topicId = (questionData["topicId"] as Number).toLong(),
                        difficulty = (questionData["difficulty"] as Number).toInt(),
                        correctOptionIndex = correctIndex,
                        explanation = questionData["explanation"] as? String,
                        index = 0,
                        selectedOption = null
                    )
                )
            }
        }

        return questions
    }

    suspend fun updateQuestion(question: Question) {
        val questionMap = mutableMapOf<String, Any>()
        questionMap["text"] = question.text
        questionMap["topicId"] = question.topicId
        questionMap["difficulty"] = question.difficulty
        question.explanation?.let { questionMap["explanation"] = it } // Add only if not null
        questionMap["lastUpdatedAt"] = System.currentTimeMillis()
        
        questionsCollection.document(question.id).update(questionMap).await()
        
        // Update options by deleting old ones and adding new ones
        // First delete existing options
        val existingOptions = optionsCollection
            .whereEqualTo("questionId", question.id)
            .get()
            .await()
            
        for (optionDoc in existingOptions.documents) {
            optionsCollection.document(optionDoc.id).delete().await()
        }
        
        // Add new options
        question.options.forEachIndexed { index, option ->
            val optionMap = hashMapOf(
                "questionId" to question.id,
                "text" to option,
                "isCorrect" to (index == question.correctOptionIndex),
                "optionIndex" to index
            )
            optionsCollection.add(optionMap).await()
        }
    }
    
    suspend fun deleteQuestion(questionId: String) {
        // Delete options first
        val options = optionsCollection
            .whereEqualTo("questionId", questionId)
            .get()
            .await()
            
        for (optionDoc in options.documents) {
            optionsCollection.document(optionDoc.id).delete().await()
        }
        
        // Then delete the question
        questionsCollection.document(questionId).delete().await()
    }
}
