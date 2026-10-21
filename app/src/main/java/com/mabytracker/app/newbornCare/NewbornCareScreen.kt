package com.mabytracker.app.newbornCare

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NewbornCareScreen(viewModel: NewbornCareViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var currentActivityType by remember { mutableStateOf("") }
    var currentActivityDetails by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(text = stringResource(id = R.string.title_todays_care), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // --- ACTION BUTTONS (Large & Easy to Tap) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    currentActivityType = "Feeding"
                    currentActivityDetails = ""
                    showDialog = true
                },
                modifier = Modifier.weight(1f).height(100.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(id = R.string.action_feeding))
            }

            Button(
                onClick = {
                    currentActivityType = "Diaper"
                    currentActivityDetails = ""
                    showDialog = true
                },
                modifier = Modifier.weight(1f).height(100.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(stringResource(id = R.string.action_diaper))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                currentActivityType = "Sleep"
                currentActivityDetails = ""
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text(stringResource(id = R.string.action_sleep))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- ACTIVITY LOGS ---
        Text(text = stringResource(id = R.string.title_activity_logs), style = MaterialTheme.typography.titleLarge)
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (uiState.records.isEmpty()) {
            Text("No activities logged yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.records) { record ->
                    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val timeStr = formatter.format(Date(record.startTime))

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(record.activityType, fontWeight = FontWeight.Bold)
                                Text("${record.activityDetails} • $timeStr", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteRecord(record.recordId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val detailLabel = when (currentActivityType) {
            "Feeding" -> stringResource(id = R.string.prompt_feeding_details)
            "Diaper" -> stringResource(id = R.string.prompt_diaper_details)
            else -> stringResource(id = R.string.prompt_sleep_details)
        }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Log $currentActivityType") },
            text = {
                OutlinedTextField(
                    value = currentActivityDetails,
                    onValueChange = { currentActivityDetails = it },
                    label = { Text(detailLabel) }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logActivity(currentActivityType, currentActivityDetails)
                        showDialog = false
                    },
                    enabled = currentActivityDetails.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}