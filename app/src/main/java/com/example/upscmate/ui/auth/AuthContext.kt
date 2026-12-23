package com.example.upscmate.ui.auth

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Authentication state for the app
 * This class provides authentication functionality using Firebase Auth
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
 */
@Singleton
class AuthContext @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseAuth: FirebaseAuth
) {
    private val _authState = MutableStateFlow(
        AuthState(
            isLoggedIn = firebaseAuth.currentUser != null,
            isAnonymous = firebaseAuth.currentUser?.isAnonymous ?: false,
            user = firebaseAuth.currentUser
        )
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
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

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    fun dispose() {
        firebaseAuth.removeAuthStateListener(authStateListener)
    }

    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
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

    suspend fun registerWithEmailAndPassword(email: String, password: String): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null, isNewUser = true)
            val result = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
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

    suspend fun signInAnonymously(): Result<FirebaseUser> {
        return try {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            val result = firebaseAuth.signInAnonymously().await()
            val user = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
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

    fun signOut() {
        firebaseAuth.signOut()
        _authState.value = AuthState(isLoading = false)
        Timber.d("User signed out")
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error resetting password")
            Result.failure(e)
        }
    }

    suspend fun convertAnonymousAccount(email: String, password: String): Result<FirebaseUser> {
        val currentUser = firebaseAuth.currentUser ?: return Result.failure(Exception("No user logged in"))
        if (!currentUser.isAnonymous) {
            return Result.failure(Exception("User is not anonymous"))
        }
        return try {
            val credential = com.google.firebase.auth.EmailAuthProvider.getCredential(email.trim(), password)
            val result = currentUser.linkWithCredential(credential).await()
            val convertedUser = result.user ?: throw com.google.firebase.auth.FirebaseAuthException("auth/null-user", "User is null")
            Result.success(convertedUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Timber.e(e, "Firebase auth error converting anonymous account")
            Result.failure(e)
        } catch (e: Exception) {
            Timber.e(e, "Unknown error converting anonymous account")
            Result.failure(e)
        }
    }

    fun isUserSignedIn(): Boolean = firebaseAuth.currentUser != null

    fun isUserAnonymous(): Boolean = firebaseAuth.currentUser?.isAnonymous ?: false

    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
}

/**
 * Composable helper that safely collects AuthContext state without leaking MainScope.
 */
@Composable
fun rememberAuthState(authContext: AuthContext): State<AuthState> {
    return authContext.authState.collectAsStateWithLifecycle()
}