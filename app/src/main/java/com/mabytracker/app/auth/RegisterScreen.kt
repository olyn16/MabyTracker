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
fun RegisterScreen(viewModel: AuthViewModel, onNavigateToLogin: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = stringResource(id = R.string.action_register), style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(id = R.string.prompt_name)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(id = R.string.prompt_email)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(id = R.string.prompt_password)) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text(stringResource(id = R.string.prompt_confirm_password)) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        // Show local password mismatch error if it exists
        passwordError?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (uiState) {
            is AuthState.Loading -> CircularProgressIndicator()
            is AuthState.Error -> {
                val errorMessage = (uiState as AuthState.Error).message
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))

                RegisterButton(name, email, password, confirmPassword, viewModel) { error ->
                    passwordError = error
                }
            }
            is AuthState.Success -> {
                val successMessage = (uiState as AuthState.Success).message
                Text(text = successMessage, color = MaterialTheme.colorScheme.primary)
            }
            else -> {
                RegisterButton(name, email, password, confirmPassword, viewModel) { error ->
                    passwordError = error
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToLogin) {
            Text(stringResource(id = R.string.nav_to_login))
        }
    }
}

@Composable
fun RegisterButton(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    viewModel: AuthViewModel,
    onError: (String?) -> Unit
) {
    val mismatchError = stringResource(id = R.string.error_password_mismatch)

    Button(
        onClick = {
            if (password != confirmPassword) {
                onError(mismatchError)
            } else {
                onError(null)
                viewModel.register(name, email, password)
            }
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(id = R.string.action_register))
    }
}