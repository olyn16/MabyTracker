package com.mabytracker.app.auth

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var hasAttemptedSubmit by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header
        Text(
            text = "Create Account",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.DarkGray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Name Field
        val isNameError = hasAttemptedSubmit && name.isBlank()
        Column(modifier = Modifier.fillMaxWidth()) {
            Row {
                Text("Name", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(" *", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Nur Aisyah") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = isNameError,
                supportingText = if (isNameError) {
                    { Text("Name is required", color = MaterialTheme.colorScheme.error) }
                } else null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Email Field
        val isEmailBlank = hasAttemptedSubmit && email.isBlank()
        val isEmailFormatInvalid = hasAttemptedSubmit && email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
        val isEmailError = isEmailBlank || isEmailFormatInvalid
        Column(modifier = Modifier.fillMaxWidth()) {
            Row {
                Text("Email", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(" *", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("e.g. aisyah@email.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = isEmailError,
                supportingText = if (isEmailBlank) {
                    { Text("Email is required", color = MaterialTheme.colorScheme.error) }
                } else if (isEmailFormatInvalid) {
                    { Text("Invalid email address format", color = MaterialTheme.colorScheme.error) }
                } else null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Password Field
        val isPasswordBlank = hasAttemptedSubmit && password.isBlank()
        val isPasswordFormatInvalid = hasAttemptedSubmit && password.isNotBlank() && (password.length < 8 || !password.any { it.isLetter() } || !password.any { it.isDigit() })
        val isPasswordError = isPasswordBlank || isPasswordFormatInvalid
        Column(modifier = Modifier.fillMaxWidth()) {
            Row {
                Text("Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(" *", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Min. 8 chars (letters & numbers)") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = isPasswordError,
                supportingText = if (isPasswordBlank) {
                    { Text("Password is required", color = MaterialTheme.colorScheme.error) }
                } else if (isPasswordFormatInvalid) {
                    { Text("Min 8 chars with letters & numbers", color = MaterialTheme.colorScheme.error) }
                } else null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm Password Field
        val isConfirmPasswordBlank = hasAttemptedSubmit && confirmPassword.isBlank()
        val isConfirmPasswordMismatch = (hasAttemptedSubmit && confirmPassword != password) || (confirmPassword.isNotEmpty() && confirmPassword != password)
        val isConfirmPasswordError = isConfirmPasswordBlank || isConfirmPasswordMismatch
        Column(modifier = Modifier.fillMaxWidth()) {
            Row {
                Text("Confirm Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(" *", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = { Text("Re-enter your password") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                isError = isConfirmPasswordError,
                supportingText = if (isConfirmPasswordBlank) {
                    { Text("Confirm Password is required", color = MaterialTheme.colorScheme.error) }
                } else if (isConfirmPasswordMismatch) {
                    { Text("Passwords do not match", color = MaterialTheme.colorScheme.error) }
                } else null
            )
        }

        if (uiState is AuthState.Error) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = (uiState as AuthState.Error).message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Register Button
        Button(
            onClick = {
                hasAttemptedSubmit = true
                val isNameValid = name.isNotBlank()
                val isEmailValid = email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                val isPasswordValid = password.isNotBlank() && password.length >= 8 && password.any { it.isLetter() } && password.any { it.isDigit() }
                val isConfirmPasswordValid = confirmPassword.isNotBlank() && confirmPassword == password

                if (isNameValid && isEmailValid && isPasswordValid && isConfirmPasswordValid) {
                    viewModel.register(name.trim(), email.trim(), password)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = uiState !is AuthState.Loading
        ) {
            if (uiState is AuthState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Register", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Login Link
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already have an account? ", fontSize = 16.sp)
            Text(
                text = "Log In",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}
