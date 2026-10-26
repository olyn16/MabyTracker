package com.mabytracker.app.appointments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppointmentScreen(viewModel: AppointmentViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Appointment")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.title_appointments),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (uiState.appointments.isEmpty()) {
                Text(text = "No upcoming appointments scheduled.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(uiState.appointments) { appointment ->
                        AppointmentCard(appointment = appointment, viewModel = viewModel)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddAppointmentDialog(
            onDismiss = { showDialog = false },
            onSave = { clinicName, dateMillis, time, notes ->
                viewModel.scheduleAppointment(clinicName, dateMillis, time, notes)
                showDialog = false
            }
        )
    }
}

@Composable
fun AppointmentCard(appointment: AppointmentEntity, viewModel: AppointmentViewModel) {
    // Format the Unix timestamp into a readable date string
    val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val dateString = formatter.format(Date(appointment.appointmentDate))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appointment.clinicName, style = MaterialTheme.typography.titleLarge)
                Text(text = "$dateString at ${appointment.appointmentTime}", style = MaterialTheme.typography.bodyMedium)
                if (!appointment.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Notes: ${appointment.notes}", style = MaterialTheme.typography.bodySmall)
                }
            }

            IconButton(onClick = { viewModel.deleteAppointment(appointment.appointmentId) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AddAppointmentDialog(onDismiss: () -> Unit, onSave: (String, Long, String, String) -> Unit) {
    var clinicName by remember { mutableStateOf("") }
    var appointmentDateStr by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.action_schedule)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = clinicName,
                    onValueChange = { clinicName = it },
                    label = { Text(stringResource(id = R.string.prompt_clinic_name)) }
                )
                com.mabytracker.app.ui.MabyDatePickerField(
                    label = "Appointment Date",
                    selectedDate = appointmentDateStr,
                    onDateSelected = { appointmentDateStr = it },
                    modifier = Modifier.fillMaxWidth()
                )
                com.mabytracker.app.ui.MabyTimePickerField(
                    label = stringResource(id = R.string.prompt_time),
                    selectedTime = time,
                    onTimeSelected = { time = it },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(id = R.string.prompt_notes)) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val millis = try { formatter.parse(appointmentDateStr)?.time } catch (e: Exception) { System.currentTimeMillis() } ?: System.currentTimeMillis()
                    onSave(clinicName, millis, time, notes)
                },
                enabled = clinicName.isNotBlank() && appointmentDateStr.isNotBlank() && time.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}