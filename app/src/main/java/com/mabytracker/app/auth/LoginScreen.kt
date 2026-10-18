package com.mabytracker.app.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R

@Composable
fun LoginScreen(viewModel: AuthViewModel, onNavigateToRegister: () -> Unit) {
    // 1. Observe the ViewModel's state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 2. Local state for what the user is typing right now
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // 3. The actual UI layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "MabyTracker", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Reacting to the State we defined in the ViewModel
        when (uiState) {
            is AuthState.Loading -> {
                CircularProgressIndicator() // Show a loading spinner
            }
            is AuthState.Error -> {
                val errorMessage = (uiState as AuthState.Error).message
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
                LoginButton(email, password, viewModel)
            }
            is AuthState.Success -> {
                val successMessage = (uiState as AuthState.Success).message
                Text(text = successMessage, color = MaterialTheme.colorScheme.primary)
                // Here is where you would navigate to the Home Screen!
            }
            else -> {
                LoginButton(email, password, viewModel)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text(stringResource(id = R.string.nav_to_register))
        }
    }
}

@Composable
fun LoginButton(email: String, password: String, viewModel: AuthViewModel) {
    Button(
        onClick = { viewModel.login(email, password) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Log in")
    }
}