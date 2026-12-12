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

    // 1. The UI State
    // MutableStateFlow can be changed by the ViewModel.
    private val _uiState = MutableStateFlow<AuthState>(AuthState.Idle)

    // StateFlow is read-only. The UI will listen to this but cannot modify it directly.
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    // 2. The Actions
    fun register(name: String, email: String, password: String) {
        // viewModelScope ensures this background work cancels automatically if the screen is closed
        viewModelScope.launch {
            _uiState.value = AuthState.Loading

            // Validating FR01-UM requirement
            if (!isValidPassword(password)) {
                _uiState.value = AuthState.Error("Password must be at least 8 chars, with 1 letter and 1 number.")
                return@launch
            }

            // Ask the Model layer if the user already exists
            val existingUser = repository.getUserByEmail(email)
            if (existingUser != null) {
                _uiState.value = AuthState.Error("Email already registered.")
                return@launch
            }

            // Create the new user with "user_123" to match MainActivity's ViewModel initialization
            val newUser = UserEntity(
                userId = "user_123",
                fullName = name,
                email = email,
                passwordHash = password, // Placeholder for hashing
                phoneNumber = null,
                dateOfBirth = null,
                pregnancyStartDate = null,
                expectedDueDate = null, // We will update this later when we build the profile screen
                babyProfile = null
            )

            // Save via the Model layer
            repository.registerUser(newUser)
            sharedPreferences.edit().putBoolean("is_logged_in", true).apply()
            _uiState.value = AuthState.Success("Registration successful!")
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthState.Loading

            val user = repository.getUserByEmail(email)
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

    // 3. The Helper Functions
    private fun isValidPassword(password: String): Boolean {
        val hasLetter = password.any { it.isLetter() }
        val hasNumber = password.any { it.isDigit() }
        return password.length >= 8 && hasLetter && hasNumber
    }
}

// 4. The State Definition
// Sealed classes are like enums on steroids. They perfectly represent the different states a screen can be in.
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}