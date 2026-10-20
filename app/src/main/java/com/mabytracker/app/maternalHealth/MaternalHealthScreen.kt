package com.mabytracker.app.maternalHealth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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
fun MaternalHealthScreen(viewModel: MaternalHealthViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var symptomsText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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

        // Big Circular Kick Button mimicking your design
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

        // --- SYMPTOMS SECTION ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = symptomsText,
                onValueChange = { symptomsText = it },
                label = { Text(stringResource(id = R.string.prompt_add_symptoms)) },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    viewModel.saveWellnessEntry(symptomsText, "")
                    symptomsText = "" // Clear the field after saving
                },
                enabled = symptomsText.isNotBlank()
            ) {
                Text(stringResource(id = R.string.action_add))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- RECENT LOGS SECTION ---
        Text(
            text = stringResource(id = R.string.title_recent_logs),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Display Kick Records
            items(uiState.kickRecords) { record ->
                val formatter = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                val dateStr = formatter.format(Date(record.startTime))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${record.totalKicks} Kicks", fontWeight = FontWeight.Bold)
                            Text("$dateStr • ${record.durationSeconds} secs", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.deleteKickRecord(record.recordId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }

            // Display Wellness Records
            items(uiState.wellnessRecords) { record ->
                val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
                val dateStr = formatter.format(Date(record.date))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Symptom: ${record.symptoms}", fontWeight = FontWeight.Bold)
                            Text(dateStr, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.deleteWellnessRecord(record.recordId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}