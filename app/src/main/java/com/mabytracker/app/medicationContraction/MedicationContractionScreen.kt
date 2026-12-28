package com.mabytracker.app.medicationContraction

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MedicationContractionScreen(viewModel: MedicationContractionViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showMedDialog by remember { mutableStateOf(false) }

    val timeFormatter = remember { SimpleDateFormat("dd MMM yyyy • hh:mm:ss a", Locale.getDefault()) }
    val todaysContractions = remember(uiState.contractions) {
        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR)
        val currentDay = now.get(Calendar.DAY_OF_YEAR)
        uiState.contractions.filter { contraction ->
            val cal = Calendar.getInstance().apply { timeInMillis = contraction.startTime }
            cal.get(Calendar.YEAR) == currentYear && cal.get(Calendar.DAY_OF_YEAR) == currentDay
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // --- CONTRACTION TIMER SECTION ---
        Text(text = stringResource(id = R.string.title_contraction_timer), style = MaterialTheme.typography.bodyLarge)

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Timer Display
                val minutes = uiState.currentTimerSeconds / 60
                val seconds = uiState.currentTimerSeconds % 60
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = if (uiState.isTimerRunning) "RECORDING..." else stringResource(id = R.string.status_ready_to_start),
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.toggleContractionTimer() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isTimerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (uiState.isTimerRunning) stringResource(id = R.string.action_stop_timer) else stringResource(id = R.string.action_start_timer))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Today's Contraction History", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Today's Contraction Logs
            if (todaysContractions.isEmpty()) {
                item {
                    Text(
                        text = "No contractions recorded today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            } else {
                items(todaysContractions, key = { it.recordId }) { contraction ->
                    val timestampStr = timeFormatter.format(Date(contraction.startTime))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = timestampStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Duration: ${contraction.durationSeconds} secs", fontWeight = FontWeight.Bold)
                                val intervalText = contraction.intervalSeconds?.let { "${it / 60}m ${it % 60}s apart" } ?: "First recorded today"
                                Text("Frequency: $intervalText", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteContraction(contraction.recordId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // --- MEDICATION SECTION HEADER ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = stringResource(id = R.string.title_medication_reminders), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { showMedDialog = true }) {
                        Text(stringResource(id = R.string.action_add_new))
                    }
                }
                Divider(modifier = Modifier.padding(bottom = 8.dp))
            }

            // Medication Logs
            items(uiState.medications, key = { it.medicationId }) { med ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = med.isTaken,
                            onCheckedChange = { viewModel.toggleMedicationTaken(med) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(med.name, fontWeight = FontWeight.Bold)
                            Text("${med.timeOfDay}, ${med.dosage}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.deleteMedication(med.medicationId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }

    if (showMedDialog) {
        AddMedicationDialog(
            onDismiss = { showMedDialog = false },
            onSave = { name, dosage, time ->
                viewModel.addMedication(name, dosage, time)
                showMedDialog = false
                Toast.makeText(
                    context,
                    "Reminder saved & notification scheduled for $time",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

@Composable
fun AddMedicationDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.action_add_new)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(id = R.string.prompt_medication_name)) },
                    placeholder = { Text("e.g. Folic Acid") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text(stringResource(id = R.string.prompt_dosage)) },
                    placeholder = { Text("e.g. 5mg (1 tablet)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                com.mabytracker.app.ui.MabyTimePickerField(
                    label = stringResource(id = R.string.prompt_time_of_day),
                    selectedTime = time,
                    onTimeSelected = { time = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, dosage, time) },
                enabled = name.isNotBlank() && dosage.isNotBlank() && time.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}