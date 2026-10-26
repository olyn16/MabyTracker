package com.mabytracker.app.infantDevelopment

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InfantDevelopmentScreen(viewModel: InfantDevelopmentViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf(stringResource(id = R.string.tab_growth), stringResource(id = R.string.tab_vaccines))

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (selectedTabIndex == 0) {
                GrowthTab(uiState, viewModel)
            } else {
                VaccinationTab(uiState, viewModel)
            }
        }
    }
}

@Composable
fun GrowthTab(uiState: InfantDevelopmentUiState, viewModel: InfantDevelopmentViewModel) {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var head by remember { mutableStateOf("") }

    val latestRecord = uiState.growthRecords.lastOrNull()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Latest Metrics Cards
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Last Weight", style = MaterialTheme.typography.labelMedium)
                    Text("${latestRecord?.weightKg ?: "--"} kg", style = MaterialTheme.typography.titleLarge)
                }
            }
            OutlinedCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Last Height", style = MaterialTheme.typography.labelMedium)
                    Text("${latestRecord?.heightCm ?: "--"} cm", style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Simple Custom Bar Chart for Weight
        if (uiState.growthRecords.isNotEmpty()) {
            Text("Weight History Chart", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            val weights = uiState.growthRecords.mapNotNull { it.weightKg }
            val maxWeight = weights.maxOrNull() ?: 10f
            val primaryColor = MaterialTheme.colorScheme.primary

            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp).padding(16.dp)) {
                val barWidth = size.width / (weights.size * 2)

                weights.forEachIndexed { index, weightValue ->
                    val barHeight = (weightValue / maxWeight) * size.height
                    val xOffset = (index * 2 * barWidth) + (barWidth / 2)
                    val yOffset = size.height - barHeight

                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(xOffset, yOffset),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Input Form
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("kg") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("cm") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = head, onValueChange = { head = it }, label = { Text("head cm") }, modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                viewModel.addGrowthRecord(weight, height, head)
                weight = ""; height = ""; head = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(id = R.string.action_log_measurements))
        }
    }
}

@Composable
fun VaccinationTab(uiState: InfantDevelopmentUiState, viewModel: InfantDevelopmentViewModel) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Vaccine")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.vaccinationRecords) { vaccine ->
                val dateStr = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(vaccine.dateGiven))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(vaccine.vaccineName, fontWeight = FontWeight.Bold)
                            Text("Given: $dateStr", style = MaterialTheme.typography.bodySmall)
                            if (!vaccine.reactionNotes.isNullOrBlank()) {
                                Text("Notes: ${vaccine.reactionNotes}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { viewModel.deleteVaccine(vaccine.recordId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var dateStr by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Log Vaccination") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(id = R.string.prompt_vaccine_name)) }, singleLine = true)
                    com.mabytracker.app.ui.MabyDatePickerField(
                        label = "Date Given",
                        selectedDate = dateStr,
                        onDateSelected = { dateStr = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val millis = try { formatter.parse(dateStr)?.time } catch (e: Exception) { System.currentTimeMillis() } ?: System.currentTimeMillis()
                        viewModel.addVaccination(name, millis, notes)
                        showDialog = false
                    },
                    enabled = name.isNotBlank() && dateStr.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}