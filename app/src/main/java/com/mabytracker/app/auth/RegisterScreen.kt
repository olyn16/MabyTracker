package com.mabytracker.app.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Header[cite: 1]
        Text(
            text = "Create Account",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.DarkGray,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Name Field[cite: 1]
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Name", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Email Field[cite: 1]
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Email", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Password Field[cite: 1]
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm Password Field[cite: 1]
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Confirm Password", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Register Button[cite: 1]
        Button(
            onClick = {
                if (password == confirmPassword) {
                    viewModel.register(email, password, name)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Register", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Login Link[cite: 1]
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already have an account? ", fontSize = 16.sp)
            Text(
                text = "Log In",
                color = MaterialTheme.colorScheme.primary, // Retains your pink theme
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
    }
}