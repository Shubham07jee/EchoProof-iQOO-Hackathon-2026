package com.example.echoproof.data.repository

import com.example.echoproof.data.local.PreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class AuthUser(
    val uid: String,
    val email: String,
    val name: String,
    val photoUrl: String? = null,
    val isBiometricEnabled: Boolean = false
)

class AuthRepository(private val prefs: PreferencesManager) {

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _currentUser = MutableStateFlow<AuthUser?>(
        firebaseAuth.currentUser?.toAuthUser()
    )
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        // Keep StateFlow in sync with Firebase auth state changes (handles session restore, sign-out)
        firebaseAuth.addAuthStateListener { auth ->
            _currentUser.value = auth.currentUser?.toAuthUser()
        }
    }

    suspend fun signIn(email: String, pass: String): Result<AuthUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
            val user = result.user?.toAuthUser()
                ?: return Result.failure(Exception("Authentication failed"))
            persistUserLocally(user)
            Result.success(user)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("No account found with this email address"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Incorrect email or password"))
        } catch (e: Exception) {
            Result.failure(Exception(friendlyMessage(e)))
        }
    }

    suspend fun signUp(name: String, email: String, pass: String): Result<AuthUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
            val firebaseUser = result.user
                ?: return Result.failure(Exception("Registration failed"))
            // Set display name on Firebase profile
            val profileUpdate = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            firebaseUser.updateProfile(profileUpdate).await()
            val user = AuthUser(
                uid = firebaseUser.uid,
                email = firebaseUser.email ?: email,
                name = name,
                photoUrl = null,
                isBiometricEnabled = false
            )
            persistUserLocally(user)
            Result.success(user)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("An account with this email already exists"))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid email address format"))
        } catch (e: Exception) {
            Result.failure(Exception(friendlyMessage(e)))
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<AuthUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            val user = result.user?.toAuthUser()
                ?: return Result.failure(Exception("Google authentication failed"))
            persistUserLocally(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(friendlyMessage(e)))
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
        _currentUser.value = null
        prefs.isOnboardingCompleted = false
        prefs.firebaseUid = null
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private fun persistUserLocally(user: AuthUser) {
        prefs.userEmail = user.email
        prefs.userName = user.name
        prefs.firebaseUid = user.uid
    }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(
        uid = uid,
        email = email ?: prefs.userEmail ?: "",
        name = displayName?.takeIf { it.isNotBlank() }
            ?: prefs.userName
            ?: email?.substringBefore("@")
            ?: "EchoProof Agent",
        photoUrl = photoUrl?.toString(),
        isBiometricEnabled = prefs.biometricLockEnabled
    )

    private fun friendlyMessage(e: Exception): String = when {
        e.message?.contains("network", ignoreCase = true) == true ->
            "Unable to connect. Please check your internet connection and try again."
        e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true ->
            "Authentication service is currently unavailable."
        else -> e.message ?: "Authentication failed. Please try again."
    }
}
