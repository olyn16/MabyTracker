package com.mabytracker.app.auth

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
import kotlinx.coroutines.delay

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var hasAttemptedReset by remember { mutableStateOf(false) }

    val forgotPasswordState by viewModel.forgotPasswordState.collectAsStateWithLifecycle()

    val verifiedEmail = when (val state = forgotPasswordState) {
        is ForgotPasswordState.EmailVerified -> state.email
        is ForgotPasswordState.Error -> state.verifiedEmail
        else -> null
    }
    val isEmailVerified = verifiedEmail != null
    val isSuccess = forgotPasswordState is ForgotPasswordState.PasswordResetSuccess
    val isLoading = forgotPasswordState is ForgotPasswordState.Loading

    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetForgotPasswordState()
        }
    }

    LaunchedEffect(forgotPasswordState) {
        if (forgotPasswordState is ForgotPasswordState.PasswordResetSuccess) {
            delay(1500)
            onNavigateToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Reset Password",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.DarkGray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = when {
                isSuccess -> "Your password has been updated. Redirecting to login..."
                isEmailVerified -> "Account found! Enter a new password for your account."
                else -> "Enter your registered email address to reset your password."
            },
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Email Field
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Email", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (isEmailVerified) {
                    Text(
                        text = "Change",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            newPassword = ""
                            confirmPassword = ""
                            hasAttemptedReset = false
                            viewModel.resetForgotPasswordState()
                        }
                    )
                }
            }
            OutlinedTextField(
                value = verifiedEmail ?: email,
                onValueChange = {
                    email = it
                    viewModel.clearForgotPasswordError()
                },
                placeholder = { Text("e.g. aisyah@email.com") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isEmailVerified && !isSuccess && !isLoading
            )
        }

        if (isEmailVerified) {
            Spacer(modifier = Modifier.height(16.dp))

            // New Password Field
            val isPasswordBlank = hasAttemptedReset && newPassword.isBlank()
            val isPasswordInvalid = hasAttemptedReset && newPassword.isNotBlank() &&
                (newPassword.length < 8 || !newPassword.any { it.isLetter() } || !newPassword.any { it.isDigit() })
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("New Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        viewModel.clearForgotPasswordError()
                    },
                    placeholder = { Text("Min. 8 chars (letters & numbers)") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    isError = isPasswordBlank || isPasswordInvalid,
                    supportingText = when {
                        isPasswordBlank -> { { Text("New password is required", color = MaterialTheme.colorScheme.error) } }
                        isPasswordInvalid -> { { Text("Min 8 chars with letters & numbers", color = MaterialTheme.colorScheme.error) } }
                        else -> null
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm New Password Field
            val isConfirmBlank = hasAttemptedReset && confirmPassword.isBlank()
            val isConfirmMismatch = (hasAttemptedReset && confirmPassword != newPassword) ||
                (confirmPassword.isNotEmpty() && confirmPassword != newPassword)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Confirm New Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        viewModel.clearForgotPasswordError()
                    },
                    placeholder = { Text("Re-enter your new password") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    isError = isConfirmBlank || isConfirmMismatch,
                    supportingText = when {
                        isConfirmBlank -> { { Text("Confirm password is required", color = MaterialTheme.colorScheme.error) } }
                        isConfirmMismatch -> { { Text("Passwords do not match", color = MaterialTheme.colorScheme.error) } }
                        else -> null
                    }
                )
            }
        }

        if (forgotPasswordState is ForgotPasswordState.Error) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = (forgotPasswordState as ForgotPasswordState.Error).message,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        } else if (forgotPasswordState is ForgotPasswordState.PasswordResetSuccess) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = (forgotPasswordState as ForgotPasswordState.PasswordResetSuccess).message,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Submit Button
        Button(
            onClick = {
                if (isEmailVerified) {
                    hasAttemptedReset = true
                    viewModel.resetPassword(
                        email = verifiedEmail,
                        newPassword = newPassword,
                        confirmPassword = confirmPassword
                    )
                } else {
                    viewModel.checkEmailForPasswordReset(email)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading && !isSuccess && (isEmailVerified || email.isNotBlank())
        ) {
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
                isSuccess -> Text("Password Updated!", fontSize = 18.sp)
                isEmailVerified -> Text("Reset Password", fontSize = 18.sp)
                else -> Text("Verify Email", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Back to Login Link
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Remember your password? ", fontSize = 16.sp)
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
