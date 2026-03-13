package com.example.upscmate.ui.auth

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.tasks.await

/**
 * Authentication state for the app
 * This class provides authentication functionality using Firebase Auth
 * The await() extension function is imported from kotlinx.coroutines.tasks
 * for converting Firebase Tasks to Kotlin coroutines
 */
data class AuthState(
    val isLoggedIn: Boolean = false,
    val isAnonymous: Boolean = false,
    val user: FirebaseUser? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isNewUser: Boolean = false
)

/**
 * Authentication context for managing authentication state across the app
 * Fix has been applied to this class
 */
@Singleton
class AuthContext @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseAuth: FirebaseAuth
) {
    // State flow for the auth state
    private val _authState = MutableStateFlow(
        AuthState(
            isLoggedIn = firebaseAuth.currentUser != null,
            isAnonymous = firebaseAuth.currentUser?.isAnonymous ?: false,
            user = firebaseAuth.currentUser
        )
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Initialize the auth context
    init {
        setupAuthStateListener()
    }

    // Set up a listener for authentication state changes
    private fun setupAuthStateListener() {
        firebaseAuth.addAuthStateListener { auth ->
            val user = auth.currentUser
            _authState.value = _authState.value.copy(
                isLoggedIn = user != null,
                isAnonymous = user?.isAnonymous ?: false,
                user = user,
                isLoading = false
            )
            if (user != null) {
                Timber.d("User logged in: ${user.uid}, isAnonymous: ${user.isAnonymous}")
            } else {
                Timber.d("User logged out")
            }
        }
    }

    // Sign in with email and password
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Timber.e(e, "Firebase auth error signing in with email and password")
            _authState.value = _authState.value.copy(isLoading = false, error = e.message)
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Unknown error signing in with email and password")
            _authState.value = _authState.value.copy(isLoading = false, error = "An unexpected error occurred.")
            Result.failure(e)
        }
    }

    // Register with email and password
    suspend fun registerWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null, isNewUser = true)
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Timber.e(e, "Firebase auth error registering with email and password")
            _authState.value = _authState.value.copy(isLoading = false, error = e.message, isNewUser = false)
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Unknown error registering with email and password")
            _authState.value = _authState.value.copy(isLoading = false, error = "An unexpected error occurred.", isNewUser = false)
            Result.failure(e)
        }
    }

    // Sign in anonymously
    suspend fun signInAnonymously(): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Timber.e(e, "Firebase auth error signing in anonymously")
            _authState.value = _authState.value.copy(isLoading = false, error = e.message)
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Unknown error signing in anonymously")
            _authState.value = _authState.value.copy(isLoading = false, error = "An unexpected error occurred.")
            Result.failure(e)
        }
    }

    // Sign out
    fun signOut() {
        firebaseAuth.signOut()
        _authState.value = AuthState(isLoading = false)
        Timber.d("User signed out")
    }

    // Reset password
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Error resetting password")
            Result.failure(e)
        }
    }

    // Convert anonymous account to permanent account
    suspend fun convertAnonymousAccount(email: String, password: String): Result<FirebaseUser> {
        val currentUser = firebaseAuth.currentUser ?: return Result.failure(Exception("No user logged in"))
        
        if (!currentUser.isAnonymous) {
            return Result.failure(Exception("User is not anonymous"))
        }
        
        return try {
            val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email, password)
            val result = currentUser.linkWithCredential(credential).await()
            val convertedUser = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(convertedUser)
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Timber.e(e, "Firebase auth error converting anonymous account")
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Unknown error converting anonymous account")
            Result.failure(e)
        }
    }

    // Check if user is signed in
    fun isUserSignedIn(): Boolean = firebaseAuth.currentUser != null

    // Check if user is anonymous
    fun isUserAnonymous(): Boolean = firebaseAuth.currentUser?.isAnonymous ?: false

    // Get current user
    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
}

/**
 * Composable function to provide access to the AuthContext
 */
@Composable
fun rememberAuthState(authContext: AuthContext): State<AuthState> {
    val state = remember { mutableStateOf(authContext.authState.value) }
    
    DisposableEffect(authContext) {
        val job = kotlinx.coroutines.MainScope().launch {
            authContext.authState.collect { newState ->
                state.value = newState
            }
        }
        
        onDispose {
            job.cancel()
        }
    }
    
    return state
}