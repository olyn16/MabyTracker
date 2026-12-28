package com.mabytracker.app.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AuthViewModel(
    private val repository: AuthRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)

    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow<ForgotPasswordState>(ForgotPasswordState.Idle)
    val forgotPasswordState: StateFlow<ForgotPasswordState> = _forgotPasswordState.asStateFlow()

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading

            if (name.isBlank() || email.isBlank() || password.isBlank()) {
                _uiState.value = AuthState.Error("Please fill in all required details")
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                _uiState.value = AuthState.Error("Please enter a valid email address.")
                return@launch
            }

            if (!isValidPassword(password)) {
                _uiState.value = AuthState.Error("Password must be at least 8 characters long and contain both letters and numbers.")
                return@launch
            }

            val existingUser = repository.getUserByEmail(email.trim())
            if (existingUser != null) {
                _uiState.value = AuthState.Error("Email already registered.")
                return@launch
            }

            val newUser = UserEntity(
                userId = UUID.randomUUID().toString(),
                fullName = name.trim(),
                email = email.trim(),
                passwordHash = password,
                phoneNumber = null,
                dateOfBirth = null,
                pregnancyStartDate = null,
                expectedDueDate = null,
                babyProfile = null
            )

            repository.registerUser(newUser)
            sessionManager.clearRememberedCredentials()
            sessionManager.setActiveUser(newUser.userId)
            _uiState.value = AuthState.Success("Registration successful!")
        }
    }

    fun clearError() {
        if (_uiState.value is AuthState.Error) {
            _uiState.value = AuthState.Idle
        }
    }

    fun isRememberMeEnabled(): Boolean = sessionManager.isRememberMeEnabled
    fun getRememberedEmail(): String = sessionManager.rememberedEmail
    fun getRememberedPassword(): String = sessionManager.rememberedPassword
    fun clearRememberedCredentials() = sessionManager.clearRememberedCredentials()

    fun login(email: String, password: String, rememberMe: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading

            val trimmedEmail = email.trim()
            val user = repository.getUserByEmail(trimmedEmail)
                ?: repository.getUserById(UserSessionManager.LEGACY_USER_ID)
                    ?.takeIf { it.email.isBlank() || it.email.equals(trimmedEmail, ignoreCase = true) }

            if (user != null && user.passwordHash == password) {
                if (rememberMe) {
                    sessionManager.saveRememberedCredentials(trimmedEmail, password)
                } else {
                    sessionManager.clearRememberedCredentials()
                }
                sessionManager.setActiveUser(user.userId)
                _uiState.value = AuthState.Success("Welcome back, ${user.fullName}!")
            } else {
                _uiState.value = AuthState.Error("Invalid email or password.")
            }
        }
    }

    fun checkEmailForPasswordReset(email: String) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()

            if (trimmedEmail.isBlank()) {
                _forgotPasswordState.value = ForgotPasswordState.Error("Please enter your email address.")
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                _forgotPasswordState.value = ForgotPasswordState.Error("Please enter a valid email address.")
                return@launch
            }

            _forgotPasswordState.value = ForgotPasswordState.Loading

            val user = repository.getUserByEmail(trimmedEmail)
            if (user != null) {
                _forgotPasswordState.value = ForgotPasswordState.EmailVerified(user.email)
            } else {
                _forgotPasswordState.value = ForgotPasswordState.Error("Email not registered.")
            }
        }
    }

    fun resetPassword(email: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()

            if (newPassword.isBlank() || confirmPassword.isBlank()) {
                _forgotPasswordState.value = ForgotPasswordState.Error(
                    message = "Please fill in both password fields.",
                    verifiedEmail = trimmedEmail
                )
                return@launch
            }

            if (!isValidPassword(newPassword)) {
                _forgotPasswordState.value = ForgotPasswordState.Error(
                    message = "Password must be at least 8 characters long and contain both letters and numbers.",
                    verifiedEmail = trimmedEmail
                )
                return@launch
            }

            if (newPassword != confirmPassword) {
                _forgotPasswordState.value = ForgotPasswordState.Error(
                    message = "Passwords do not match.",
                    verifiedEmail = trimmedEmail
                )
                return@launch
            }

            _forgotPasswordState.value = ForgotPasswordState.Loading

            val user = repository.getUserByEmail(trimmedEmail)
            if (user == null) {
                _forgotPasswordState.value = ForgotPasswordState.Error("Email not registered.")
                return@launch
            }

            repository.updatePassword(user.userId, newPassword)
            if (sessionManager.isRememberMeEnabled &&
                sessionManager.rememberedEmail.equals(trimmedEmail, ignoreCase = true)
            ) {
                sessionManager.saveRememberedCredentials(trimmedEmail, newPassword)
            }
            _forgotPasswordState.value = ForgotPasswordState.PasswordResetSuccess("Password updated successfully!")
        }
    }

    fun clearForgotPasswordError() {
        val currentState = _forgotPasswordState.value
        if (currentState is ForgotPasswordState.Error) {
            val verifiedEmail = currentState.verifiedEmail
            _forgotPasswordState.value = if (verifiedEmail != null) {
                ForgotPasswordState.EmailVerified(verifiedEmail)
            } else {
                ForgotPasswordState.Idle
            }
        }
    }

    fun resetForgotPasswordState() {
        _forgotPasswordState.value = ForgotPasswordState.Idle
    }

    fun logout() {
        sessionManager.clearSession()
        _uiState.value = AuthState.Idle
    }

    private fun isValidPassword(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasNumber = password.any { it.isDigit() }
        return password.length >= 8 && hasLetter && hasNumber
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class ForgotPasswordState {
    object Idle : ForgotPasswordState()
    object Loading : ForgotPasswordState()
    data class EmailVerified(val email: String) : ForgotPasswordState()
    data class PasswordResetSuccess(val message: String) : ForgotPasswordState()
    data class Error(val message: String, val verifiedEmail: String? = null) : ForgotPasswordState()
}