package com.mabytracker.app.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository,
    private val sharedPreferences: android.content.SharedPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)

    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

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
                userId = "user_123",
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
            sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
            _uiState.value = AuthState.Success("Registration successful!")
        }
    }

    fun clearError() {
        if (_uiState.value is AuthState.Error) {
            _uiState.value = AuthState.Idle
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading

            val trimmedEmail = email.trim()
            val user = repository.getUserByEmail(trimmedEmail)
                ?: repository.getUserById("user_123")?.takeIf { it.email.isBlank() || it.email.equals(trimmedEmail, ignoreCase = true) }

            if (user != null && user.passwordHash == password) {
                if (user.userId != "user_123") {
                    val updatedUser = user.copy(userId = "user_123")
                    repository.registerUser(updatedUser)
                }
                sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
                _uiState.value = AuthState.Success("Welcome back, ${user.fullName}!")
            } else {
                _uiState.value = AuthState.Error("Invalid email or password.")
            }
        }
    }

    fun logout() {
        sharedPreferences.edit().putBoolean("is_logged_in", false).apply()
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