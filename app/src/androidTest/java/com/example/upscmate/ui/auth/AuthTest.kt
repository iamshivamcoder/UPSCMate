package com.example.upscmate.ui.auth

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.util.FirebaseEmulatorRule
import com.example.upscmate.util.TestData
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.google.common.truth.Truth.assertThat

@RunWith(AndroidJUnit4::class)
class AuthTest {

    @get:Rule
    val firebaseEmulatorRule = FirebaseEmulatorRule()

    @Test
    fun testUserRegistration() = runBlocking {
        val auth = FirebaseAuth.getInstance()
        val task = auth.createUserWithEmailAndPassword(TestData.TEST_USER_EMAIL, TestData.TEST_USER_PASSWORD)
        val result = task.await()
        assertThat(result.user).isNotNull()
    }

    @Test
    fun testUserLogin() = runBlocking {
        val auth = FirebaseAuth.getInstance()
        auth.createUserWithEmailAndPassword(TestData.TEST_USER_EMAIL, TestData.TEST_USER_PASSWORD).await()
        val task = auth.signInWithEmailAndPassword(TestData.TEST_USER_EMAIL, TestData.TEST_USER_PASSWORD)
        val result = task.await()
        assertThat(result.user).isNotNull()
    }
}
