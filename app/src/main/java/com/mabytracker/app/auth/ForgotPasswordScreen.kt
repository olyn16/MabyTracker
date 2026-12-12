package com.mabytracker.app.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    LaunchedEffect(isSubmitted) {
        if (isSubmitted) {
            kotlinx.coroutines.delay(2000) // Wait exactly 2 seconds
            onNavigateToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
            text = "Enter the email associated with your account and we will send a link to reset your password.",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Email Field
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Email", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Submit Button
        Button(
            onClick = {
                // In a production environment, this calls your ViewModel to send a reset email
                isSubmitted = true
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = email.isNotBlank() && !isSubmitted
        ) {
            Text(if (isSubmitted) "Link Sent!" else "Send Reset Link", fontSize = 18.sp)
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