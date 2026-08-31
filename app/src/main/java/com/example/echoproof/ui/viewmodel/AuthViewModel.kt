package com.example.echoproof.ui.viewmodel

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.echoproof.R
import com.example.echoproof.data.local.PreferencesManager
import com.example.echoproof.data.repository.AuthRepository
import com.example.echoproof.data.repository.AuthUser
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    val currentUser: StateFlow<AuthUser?> = authRepository.currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun signIn(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.signIn(email, pass)
            _isLoading.value = false
            result.onSuccess {
                prefs.isOnboardingCompleted = true
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.message ?: "Authentication failed"
            }
        }
    }

    fun signUp(name: String, email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = authRepository.signUp(name, email, pass)
            _isLoading.value = false
            result.onSuccess {
                prefs.isOnboardingCompleted = true
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.message ?: "Registration failed"
            }
        }
    }

    fun signInWithGoogle(context: Context, onSuccess: () -> Unit) {
        if (_isLoading.value) return  // prevent duplicate requests
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false) // show all Google accounts, not just previously used
                    .setServerClientId(context.getString(R.string.default_web_client_id))
                    .setAutoSelectEnabled(false) // always show account picker
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val response = credentialManager.getCredential(context = context, request = request)
                val credential = response.credential
                if (credential is GoogleIdTokenCredential) {
                    val result = authRepository.signInWithGoogle(credential.idToken)
                    result.onSuccess {
                        prefs.isOnboardingCompleted = true
                        onSuccess()
                    }.onFailure { e ->
                        _errorMessage.value = e.message ?: "Google authentication failed. Please try again."
                    }
                } else {
                    _errorMessage.value = "Google authentication failed. Please try again."
                }
            } catch (e: GetCredentialCancellationException) {
                // User dismissed — not an error, just clear loading
                _errorMessage.value = null
            } catch (e: NoCredentialException) {
                _errorMessage.value = "No Google accounts found on this device."
            } catch (e: GetCredentialException) {
                _errorMessage.value = "Unable to connect. Please check your internet connection and try again."
            } catch (e: Exception) {
                _errorMessage.value = "Authentication service is currently unavailable."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        prefs.isOnboardingCompleted = true
        onSuccess()
    }

    fun signOut(onSuccess: () -> Unit) {
        authRepository.signOut()
        onSuccess()
    }
}
