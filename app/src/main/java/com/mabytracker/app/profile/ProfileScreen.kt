package com.mabytracker.app.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mabytracker.app.R
import com.mabytracker.app.MabyBottomNavigation

// Defines which sub-screen we are currently looking at
enum class ProfileViewState { LIST, EDIT_MOTHER, ADD_BABY }

/**
 * Top-level screen. Owns the Scaffold + bottom navigation.
 * All actual UI lives in [ProfileContent].
 */
@Composable
fun ProfileScreen(viewModel: ProfileViewModel, navController: NavController) {
    Scaffold(
        bottomBar = { MabyBottomNavigation(navController = navController) }
    ) { paddingValues ->
        ProfileContent(
            viewModel = viewModel,
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

/**
 * The actual profile UI. Takes a modifier so the caller can apply
 * Scaffold insets (or anything else) to the outermost layout.
 */
@Composable
fun ProfileContent(
    viewModel: ProfileViewModel,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentView by remember { mutableStateOf(ProfileViewState.LIST) }

    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = modifier.fillMaxSize().padding(24.dp)) {
        when (currentView) {
            ProfileViewState.LIST -> {
                Text(
                    text = stringResource(id = R.string.title_my_profiles),
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Mother Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { currentView = ProfileViewState.EDIT_MOTHER },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = uiState.mother?.fullName ?: "Mother",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Tap to edit details",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Baby Cards — weight(1f) so it fills remaining space and
                // scrolls instead of overflowing when the list grows.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.babies) { baby ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = baby.name,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = baby.gender ?: "Unknown gender",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { currentView = ProfileViewState.ADD_BABY },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(id = R.string.action_add_baby_profile))
                }
            }

            ProfileViewState.EDIT_MOTHER -> {
                var dueDate by remember { mutableStateOf("") }
                var bloodType by remember { mutableStateOf("") }

                Text(
                    text = stringResource(id = R.string.title_mother_profile),
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(stringResource(id = R.string.prompt_due_date)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text(stringResource(id = R.string.prompt_blood_type)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        // In a real app, parse the string to a Long timestamp.
                        viewModel.updateMotherProfile(System.currentTimeMillis(), bloodType)
                        currentView = ProfileViewState.LIST
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(id = R.string.action_save_profile))
                }
            }

            ProfileViewState.ADD_BABY -> {
                var name by remember { mutableStateOf("") }
                var dob by remember { mutableStateOf("") }
                var gender by remember { mutableStateOf("") }

                Text(
                    text = stringResource(id = R.string.title_baby_profile),
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(id = R.string.prompt_baby_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text(stringResource(id = R.string.prompt_dob)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = { Text(stringResource(id = R.string.prompt_gender)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.saveBabyProfile(name, gender, System.currentTimeMillis())
                        currentView = ProfileViewState.LIST
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(id = R.string.action_save_profile))
                }
            }
        }
    }
}