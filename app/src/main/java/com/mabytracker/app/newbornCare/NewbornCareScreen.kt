package com.mabytracker.app.newbornCare

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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

    // Dialog state variables
    // Feeding - Never prefill amounts to prevent accidental false logging
    var feedingMethod by remember { mutableStateOf("Formula Milk") }
    var feedAmount by remember { mutableStateOf("") }
    var feedUnit by remember { mutableStateOf("ml") }
    var feedingSide by remember { mutableStateOf("Left") }
    var feedingDuration by remember { mutableStateOf("") }

    // Diaper
    var diaperStatus by remember { mutableStateOf("Wet") }

    // Sleep - Never prefill amounts to prevent accidental false logging
    var sleepAmount by remember { mutableStateOf("") }
    var sleepUnit by remember { mutableStateOf("Hours") }
    var sleepType by remember { mutableStateOf("Night Sleep") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(text = stringResource(id = R.string.title_todays_care), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // ACTION BUTTONS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    currentActivityType = "Feeding"
                    feedAmount = ""
                    feedingDuration = ""
                    showDialog = true
                },
                modifier = Modifier.weight(1f).height(100.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(id = R.string.action_feeding), style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = {
                    currentActivityType = "Diaper"
                    diaperStatus = "Wet"
                    showDialog = true
                },
                modifier = Modifier.weight(1f).height(100.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text(stringResource(id = R.string.action_diaper), style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                currentActivityType = "Sleep"
                sleepAmount = ""
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text(stringResource(id = R.string.action_sleep), style = MaterialTheme.typography.titleMedium)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.activityType, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(record.activityDetails, style = MaterialTheme.typography.bodyMedium)
                                Text(timeStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.deleteRecord(record.recordId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Log $currentActivityType") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (currentActivityType) {
                        "Feeding" -> {
                            Text("Feeding Method", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            val methods = listOf("Formula Milk", "Expressed Breast Milk (EBM)", "Direct Breastfeeding")
                            methods.forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { feedingMethod = method }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = feedingMethod == method,
                                        onClick = { feedingMethod = method }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(method, style = MaterialTheme.typography.bodyMedium)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            if (feedingMethod == "Direct Breastfeeding") {
                                Text("Breast Side", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Left", "Right", "Both").forEach { side ->
                                        FilterChip(
                                            selected = feedingSide == side,
                                            onClick = { feedingSide = side },
                                            label = { Text(side) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Duration (Minutes)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                OutlinedTextField(
                                    value = feedingDuration,
                                    onValueChange = { feedingDuration = it },
                                    label = { Text("Enter duration (e.g. 15)") },
                                    placeholder = { Text("e.g. 15") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("10", "15", "20", "30").forEach { dur ->
                                        FilterChip(
                                            selected = feedingDuration == dur || feedingDuration == "$dur mins",
                                            onClick = { feedingDuration = dur },
                                            label = { Text("$dur mins") }
                                        )
                                    }
                                }
                            } else {
                                Text("Feed Size (Volume)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                OutlinedTextField(
                                    value = feedAmount,
                                    onValueChange = { feedAmount = it },
                                    label = { Text("Enter number (e.g. 90, 4)") },
                                    placeholder = { Text("e.g. 90") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("ml", "oz").forEach { unit ->
                                        FilterChip(
                                            selected = feedUnit == unit,
                                            onClick = { feedUnit = unit },
                                            label = { Text(unit) }
                                        )
                                    }
                                }
                            }
                        }

                        "Diaper" -> {
                            Text("Diaper Condition", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            val statuses = listOf(
                                "Wet",
                                "Soiled",
                                "Both",
                                "Dry"
                            )
                            statuses.forEach { status ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { diaperStatus = status }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = diaperStatus == status,
                                        onClick = { diaperStatus = status }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(status, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        "Sleep" -> {
                            Text("Sleep Duration", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            OutlinedTextField(
                                value = sleepAmount,
                                onValueChange = { sleepAmount = it },
                                label = { Text("Enter duration (e.g. 1, 1.5, 30)") },
                                placeholder = { Text("e.g. 2") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Hours", "Minutes").forEach { unit ->
                                    FilterChip(
                                        selected = sleepUnit == unit,
                                        onClick = { sleepUnit = unit },
                                        label = { Text(unit) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Sleep Type", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Nap", "Night Sleep").forEach { type ->
                                    FilterChip(
                                        selected = sleepType == type,
                                        onClick = { sleepType = type },
                                        label = { Text(type) }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                val isValid = when (currentActivityType) {
                    "Feeding" -> if (feedingMethod == "Direct Breastfeeding") {
                        feedingDuration.isNotBlank()
                    } else {
                        feedAmount.isNotBlank() && (feedAmount.toFloatOrNull() != null)
                    }
                    "Diaper" -> diaperStatus.isNotBlank()
                    "Sleep" -> sleepAmount.isNotBlank() && (sleepAmount.toFloatOrNull() != null)
                    else -> false
                }
                Button(
                    onClick = {
                        val formattedDuration = if (feedingDuration.endsWith("mins")) feedingDuration else "$feedingDuration mins"
                        val details = when (currentActivityType) {
                            "Feeding" -> if (feedingMethod == "Direct Breastfeeding") {
                                "$feedingMethod - $feedingSide ($formattedDuration)"
                            } else {
                                "$feedingMethod - $feedAmount $feedUnit"
                            }
                            "Diaper" -> diaperStatus
                            "Sleep" -> "$sleepAmount $sleepUnit - $sleepType"
                            else -> ""
                        }
                        viewModel.logActivity(currentActivityType, details)
                        showDialog = false
                    },
                    enabled = isValid
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}
