package com.cropguard.ai.presentation.screens.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.R
import com.cropguard.ai.domain.usecase.auth.LoginUseCase
import com.cropguard.ai.domain.usecase.auth.SignInWithGoogleUseCase
import com.cropguard.ai.domain.usecase.auth.SignInAnonymouslyUseCase
import com.cropguard.ai.util.validation.InputSanitizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.cropguard.ai.data.security.BiometricAuthManager
import com.cropguard.ai.data.security.EncryptedPrefsManager
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import androidx.fragment.app.FragmentActivity
import javax.inject.Inject

/**
 * UI state for the login screen.
 */
sealed class LoginUiState {
    data class Content(
        val email: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val isBiometricAvailable: Boolean = false,
        @StringRes val errorMessageRes: Int? = null
    ) : LoginUiState()
}

/**
 * ViewModel for the login screen using StateFlow-based UI state.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signInAnonymouslyUseCase: SignInAnonymouslyUseCase,
    private val biometricAuthManager: BiometricAuthManager,
    private val encryptedPrefsManager: EncryptedPrefsManager
) : ViewModel() {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    private val _uiState: MutableStateFlow<LoginUiState.Content> =
        MutableStateFlow(LoginUiState.Content())
    val uiState: StateFlow<LoginUiState.Content> = _uiState

    init {
        val hasCredentials = encryptedPrefsManager.getEmail() != null && encryptedPrefsManager.getPassword() != null
        _uiState.update { it.copy(isBiometricAvailable = hasCredentials && biometricAuthManager.canAuthenticate()) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = inputSanitizer.sanitizeText(value)) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value) }
    }

    fun onLoginClicked(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (!emailRegex.matches(current.email.trim())) {
            _uiState.update { it.copy(errorMessageRes = R.string.auth_error_invalid_email) }
            return
        }
        if (current.password.length < 8) {
            _uiState.update {
                it.copy(errorMessageRes = R.string.auth_error_password_short)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                loginUseCase(
                    email = current.email,
                    password = current.password
                )
                encryptedPrefsManager.saveCredentials(current.email, current.password)
                onSuccess()
            } catch (e: Exception) {
                val errorRes = when (e) {
                    is FirebaseAuthInvalidCredentialsException -> R.string.auth_error_wrong_password
                    is FirebaseAuthInvalidUserException -> R.string.auth_error_user_not_found
                    is FirebaseNetworkException -> R.string.auth_error_network
                    else -> R.string.error_unexpected
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = errorRes
                    )
                }
            }
        }
    }

    fun onGoogleIdTokenReceived(idToken: String?, onSuccess: () -> Unit) {
        if (idToken.isNullOrBlank()) {
            _uiState.update { it.copy(errorMessageRes = R.string.error_unexpected) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                signInWithGoogleUseCase(idToken)
                onSuccess()
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = R.string.error_unexpected
                    )
                }
            }
        }
    }

    fun onGuestSignInClicked(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageRes = null) }
            try {
                signInAnonymouslyUseCase()
                onSuccess()
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessageRes = R.string.error_unexpected
                    )
                }
            }
        }
    }

    fun onBiometricLoginClicked(activity: FragmentActivity, onSuccess: () -> Unit) {
        biometricAuthManager.authenticate(
            activity = activity,
            title = "Biometric Login",
            subtitle = "Use your fingerprint to log in",
            onSuccess = {
                val email = encryptedPrefsManager.getEmail()
                val password = encryptedPrefsManager.getPassword()
                if (email != null && password != null) {
                    viewModelScope.launch {
                        _uiState.update { it.copy(isLoading = true) }
                        try {
                            loginUseCase(email, password)
                            onSuccess()
                        } catch (e: Exception) {
                            _uiState.update { it.copy(isLoading = false, errorMessageRes = R.string.auth_error_session_expired) }
                        }
                    }
                }
            },
            onError = { _ ->
                _uiState.update { it.copy(errorMessageRes = R.string.error_unexpected) }
            }
        )
    }
}
