package com.mabytracker.app.consultation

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

@Composable
fun ConsultationScreen(viewModel: ConsultationViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Question") },
                text = { Text(stringResource(id = R.string.action_add_question)) },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.title_consultation),
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (uiState.notes.isEmpty()) {
                Text(text = "No questions added yet. Tap + to prepare for your next visit.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(uiState.notes) { note ->
                        ConsultationCard(note = note, viewModel = viewModel)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddQuestionDialog(
            onDismiss = { showDialog = false },
            onSave = { question, extraNotes ->
                viewModel.addQuestion(question, extraNotes)
                showDialog = false
            }
        )
    }
}

@Composable
fun ConsultationCard(note: ConsultationEntity, viewModel: ConsultationViewModel) {
    var doctorAnswer by remember { mutableStateOf(note.answer ?: "") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Q: ${note.question}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.deleteNote(note.noteId) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (!note.extraNotes.isNullOrBlank()) {
                Text(text = "Notes: ${note.extraNotes}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // If an answer exists, display it. If not, show an input field to record it during the visit.
            if (!note.answer.isNullOrBlank()) {
                Text(text = "Doctor's Answer:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(text = note.answer, style = MaterialTheme.typography.bodyMedium)
            } else {
                OutlinedTextField(
                    value = doctorAnswer,
                    onValueChange = { doctorAnswer = it },
                    label = { Text(stringResource(id = R.string.prompt_doctor_answer)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (doctorAnswer.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.updateAnswer(note, doctorAnswer) }) {
                        Text(stringResource(id = R.string.action_save_answer))
                    }
                }
            }
        }
    }
}

@Composable
fun AddQuestionDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var question by remember { mutableStateOf("") }
    var extraNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.action_add_question)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(stringResource(id = R.string.prompt_question)) }
                )
                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text(stringResource(id = R.string.prompt_extra_notes)) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(question, extraNotes) },
                enabled = question.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}