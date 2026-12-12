package com.mabytracker.app.maternalHealth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FetalKickCounterScreen(viewModel: MaternalHealthViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Fetal Kick Counter",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- KICK COUNTER SECTION ---
        Text(text = stringResource(id = R.string.label_session_duration), style = MaterialTheme.typography.bodyLarge)

        // Format seconds into HH:MM:SS
        val hours = uiState.sessionDurationSeconds / 3600
        val minutes = (uiState.sessionDurationSeconds % 3600) / 60
        val seconds = uiState.sessionDurationSeconds % 60
        Text(
            text = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(if (uiState.isSessionActive) Color(0xFF4DD0E1) else Color.LightGray)
                .clickable(enabled = uiState.isSessionActive) {
                    viewModel.recordKick()
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${uiState.currentKickCount} / 10",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isSessionActive) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(text = stringResource(id = R.string.action_tap_to_count), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = stringResource(id = R.string.action_stop_save),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable { viewModel.stopAndSaveKickSession() }
                )
            }
        } else {
            Button(onClick = { viewModel.startKickSession() }) {
                Text(stringResource(id = R.string.action_start_session))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- RECENT LOGS SECTION ---
        Text(
            text = "Recent Kick Sessions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (uiState.kickRecords.isEmpty()) {
            Text(
                text = "No kick sessions recorded yet.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.kickRecords) { record ->
                    val formatter = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
                    val dateStr = formatter.format(Date(record.startTime))
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${record.totalKicks} Kicks Reached", fontWeight = FontWeight.Bold)
                                Text("$dateStr (${record.durationSeconds}s)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.deleteKickRecord(record.recordId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MaternalHealthScreen(
    maternalViewModel: MaternalHealthViewModel,
    profileViewModel: com.mabytracker.app.profile.ProfileViewModel
) {
    val uiState by maternalViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val motherHeightCm = profileState.mother?.heightCm

    var showAddDialog by remember { mutableStateOf(false) }
    var recordToEdit by remember { mutableStateOf<WellnessRecordEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Log Checkup") },
                text = { Text("Log Checkup") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            Text(
                text = "Maternal Health",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Routine Health & Vital Checkups",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Height indicator info banner
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mother Height: ${motherHeightCm?.let { "$it cm" } ?: "Not set (set in Profile)"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Routine Checkup History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            val routineRecords = remember(uiState.wellnessRecords) {
                uiState.wellnessRecords.filter { it.systolicBp != null || it.weightKg != null }
            }

            if (routineRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No routine checkup records yet.",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap 'Log Checkup' to record blood pressure, weight, and BMI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(routineRecords) { record ->
                        RoutineCheckupCard(
                            record = record,
                            onEdit = { recordToEdit = record },
                            onDelete = { maternalViewModel.deleteWellnessRecord(record.recordId) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        LogCheckupDialog(
            motherHeightCm = motherHeightCm,
            onDismiss = { showAddDialog = false },
            onSave = { systolic, diastolic, weight ->
                maternalViewModel.saveRoutineCheckup(
                    systolicBp = systolic,
                    diastolicBp = diastolic,
                    weightKg = weight,
                    motherHeightCm = motherHeightCm
                )
                showAddDialog = false
            }
        )
    }

    recordToEdit?.let { record ->
        EditCheckupDialog(
            record = record,
            motherHeightCm = motherHeightCm,
            onDismiss = { recordToEdit = null },
            onSave = { systolic, diastolic, weight ->
                maternalViewModel.updateRoutineCheckup(
                    recordId = record.recordId,
                    date = record.date,
                    systolicBp = systolic,
                    diastolicBp = diastolic,
                    weightKg = weight,
                    motherHeightCm = motherHeightCm
                )
                recordToEdit = null
            }
        )
    }
}

@Composable
fun RoutineCheckupCard(
    record: WellnessRecordEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a", Locale.getDefault()) }
    val dateStr = remember(record.date) { formatter.format(Date(record.date)) }

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Log", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Log", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Blood Pressure Box
                Surface(
                    modifier = Modifier.weight(1.1f),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Blood Pressure",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val bpText = if (record.systolicBp != null && record.diastolicBp != null) {
                            "${record.systolicBp}/${record.diastolicBp}"
                        } else "--"
                        Text(
                            text = bpText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "mmHg",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }

                // Weight Box
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Weight",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val weightText = record.weightKg?.let { "$it" } ?: "--"
                        Text(
                            text = weightText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "kg",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }

                // Dedicated BMI Box (separate space)
                Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "BMI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val bmiVal = record.bmi
                        val bmiText = bmiVal?.let { "$it" } ?: "--"
                        Text(
                            text = bmiText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val bmiStatus = bmiVal?.let {
                            when {
                                it < 18.5f -> "Underweight"
                                it < 25.0f -> "Normal"
                                it < 30.0f -> "Overweight"
                                else -> "Obese"
                            }
                        } ?: "Score"
                        Text(
                            text = bmiStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LogCheckupDialog(
    motherHeightCm: Float?,
    onDismiss: () -> Unit,
    onSave: (systolic: Int, diastolic: Int, weight: Float) -> Unit
) {
    var systolicText by remember { mutableStateOf("") }
    var diastolicText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }

    val calculatedBmi = remember(weightText, motherHeightCm) {
        val w = weightText.toFloatOrNull()
        if (w != null && motherHeightCm != null && motherHeightCm > 0f) {
            val hM = motherHeightCm / 100f
            val raw = w / (hM * hM)
            String.format(Locale.getDefault(), "%.1f", raw)
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Routine Checkup", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Checkup Date & Time will be recorded automatically as now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                // Blood Pressure Inputs
                Text(
                    text = "Mother Blood Pressure Reading",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = systolicText,
                        onValueChange = { systolicText = it },
                        label = { Text("Systolic (mmHg)") },
                        placeholder = { Text("e.g. 120") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = diastolicText,
                        onValueChange = { diastolicText = it },
                        label = { Text("Diastolic (mmHg)") },
                        placeholder = { Text("e.g. 80") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Weight Input
                Text(
                    text = "Mother Weight",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )

                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    placeholder = { Text("e.g. 62.5") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // BMI in its own dedicated space / card
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Body Mass Index (BMI)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (calculatedBmi != null) {
                            val bmiFloat = calculatedBmi.toFloatOrNull() ?: 0f
                            val category = when {
                                bmiFloat < 18.5f -> "Underweight"
                                bmiFloat < 25.0f -> "Normal weight"
                                bmiFloat < 30.0f -> "Overweight"
                                else -> "Obese"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$calculatedBmi kg/m²",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = category,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Computed automatically using registered height (${motherHeightCm} cm).",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        } else {
                            Text(
                                text = if (motherHeightCm == null || motherHeightCm <= 0f) {
                                    "Tip: Add mother's height in Profile to calculate BMI automatically."
                                } else {
                                    "Enter weight above to calculate BMI."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val systolic = systolicText.toIntOrNull()
            val diastolic = diastolicText.toIntOrNull()
            val weight = weightText.toFloatOrNull()
            val isValid = systolic != null && diastolic != null && weight != null

            Button(
                onClick = {
                    if (isValid && systolic != null && diastolic != null && weight != null) {
                        onSave(systolic, diastolic, weight)
                    }
                },
                enabled = isValid
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditCheckupDialog(
    record: WellnessRecordEntity,
    motherHeightCm: Float?,
    onDismiss: () -> Unit,
    onSave: (systolic: Int, diastolic: Int, weight: Float) -> Unit
) {
    val formatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a", Locale.getDefault()) }
    val dateStr = remember(record.date) { formatter.format(Date(record.date)) }

    var systolicText by remember(record) { mutableStateOf(record.systolicBp?.toString() ?: "") }
    var diastolicText by remember(record) { mutableStateOf(record.diastolicBp?.toString() ?: "") }
    var weightText by remember(record) { mutableStateOf(record.weightKg?.toString() ?: "") }

    val calculatedBmi = remember(weightText, motherHeightCm) {
        val w = weightText.toFloatOrNull()
        if (w != null && motherHeightCm != null && motherHeightCm > 0f) {
            val hM = motherHeightCm / 100f
            val raw = w / (hM * hM)
            String.format(Locale.getDefault(), "%.1f", raw)
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("View & Edit Checkup", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Date & Time Display
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Recorded Date & Time",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Blood Pressure Inputs
                Text(
                    text = "Mother Blood Pressure Reading",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = systolicText,
                        onValueChange = { systolicText = it },
                        label = { Text("Systolic (mmHg)") },
                        placeholder = { Text("e.g. 120") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = diastolicText,
                        onValueChange = { diastolicText = it },
                        label = { Text("Diastolic (mmHg)") },
                        placeholder = { Text("e.g. 80") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Weight Input
                Text(
                    text = "Mother Weight",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )

                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    placeholder = { Text("e.g. 62.5") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dedicated BMI Section (separate space)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Body Mass Index (BMI)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (calculatedBmi != null) {
                            val bmiFloat = calculatedBmi.toFloatOrNull() ?: 0f
                            val category = when {
                                bmiFloat < 18.5f -> "Underweight"
                                bmiFloat < 25.0f -> "Normal weight"
                                bmiFloat < 30.0f -> "Overweight"
                                else -> "Obese"
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$calculatedBmi kg/m²",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = category,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Computed automatically using registered height (${motherHeightCm} cm).",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        } else {
                            Text(
                                text = if (motherHeightCm == null || motherHeightCm <= 0f) {
                                    "Tip: Add mother's height in Profile to calculate BMI automatically."
                                } else {
                                    "Enter weight above to calculate BMI."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val systolic = systolicText.toIntOrNull()
            val diastolic = diastolicText.toIntOrNull()
            val weight = weightText.toFloatOrNull()
            val isValid = systolic != null && diastolic != null && weight != null

            Button(
                onClick = {
                    if (isValid && systolic != null && diastolic != null && weight != null) {
                        onSave(systolic, diastolic, weight)
                    }
                },
                enabled = isValid
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}