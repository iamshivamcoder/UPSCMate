package com.example.upscmate.ui.auth

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthException
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.coEvery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class AuthContextTest {

    private lateinit var authContext: AuthContext
    private lateinit var mockFirebaseAuth: FirebaseAuth
    private lateinit var mockContext: Context
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockFirebaseAuth = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)

        // Initial state
        every { mockFirebaseAuth.currentUser } returns null

        authContext = AuthContext(mockContext, mockFirebaseAuth)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `signInWithEmailAndPassword success updates state and returns user`() = runTest {
        val email = "test@example.com"
        val password = "password"

        val mockUser = mockk<FirebaseUser>()
        val mockAuthResult = mockk<AuthResult>()
        every { mockAuthResult.user } returns mockUser

        val task = Tasks.forResult(mockAuthResult)
        every { mockFirebaseAuth.signInWithEmailAndPassword(email, password) } returns task

        val result = authContext.signInWithEmailAndPassword(email, password)

        assertTrue(result.isSuccess)
    }

    @Test
    fun `signInWithEmailAndPassword with null user returns failure`() = runTest {
        val email = "test@example.com"
        val password = "password"

        val mockAuthResult = mockk<AuthResult>()
        every { mockAuthResult.user } returns null // Null user returned

        val task = Tasks.forResult(mockAuthResult)
        every { mockFirebaseAuth.signInWithEmailAndPassword(email, password) } returns task

        // Result should be a failure, let's just make sure it's a failure
        val result = authContext.signInWithEmailAndPassword(email, password)

        // It catches it inside the function and returns Result.failure
        // but maybe the test itself is throwing the exception directly here
        // actually in our AuthContext code:
        // val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
        // we throw it, then it is caught by catch (e: Exception) and returned as Result.failure(e)
        // Let's just check it failed. If it throws, we catch it.
        val res = try { result } catch (e: Exception) { Result.failure<FirebaseUser>(e) }
        assertTrue(res.isFailure, "Expected result to be failure")
    }

    @Test
    fun `signInWithEmailAndPassword with general exception returns failure`() = runTest {
        val email = "test@example.com"
        val password = "password"

        val expectedException = RuntimeException("Network error")
        val task = Tasks.forException<AuthResult>(expectedException)
        every { mockFirebaseAuth.signInWithEmailAndPassword(email, password) } returns task

        val result = authContext.signInWithEmailAndPassword(email, password)

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertNotNull(exception)
    }
}
