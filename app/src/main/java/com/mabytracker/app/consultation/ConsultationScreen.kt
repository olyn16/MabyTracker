package com.mabytracker.app.consultation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ConsultationScreen(viewModel: ConsultationViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<ConsultationEntity?>(null) }
    var viewingQuestion by remember { mutableStateOf<ConsultationEntity?>(null) }

    var showAddJournalDialog by remember { mutableStateOf(false) }
    var editingJournal by remember { mutableStateOf<ConsultationEntity?>(null) }
    var viewingJournal by remember { mutableStateOf<ConsultationEntity?>(null) }

    val questionsList = remember(uiState.notes) {
        uiState.notes.filter { it.type != "JOURNAL" }
    }
    val journalList = remember(uiState.notes) {
        uiState.notes.filter { it.type == "JOURNAL" }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        showAddQuestionDialog = true
                    } else {
                        showAddJournalDialog = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Default.Add else Icons.Default.Edit,
                        contentDescription = if (selectedTab == 0) "Add Question" else "Write Note"
                    )
                },
                text = {
                    Text(if (selectedTab == 0) "Add Question" else "New Note")
                },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Questions & Notes",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Questions (${questionsList.size})", fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Notes (${journalList.size})", fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (selectedTab == 0) {
                // Questions Tab Content
                if (questionsList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No questions added yet. Tap + Add Question to prepare for your next visit.",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(questionsList, key = { it.noteId }) { note ->
                            QuestionCard(
                                note = note,
                                onClick = { viewingQuestion = note },
                                onEdit = { editingQuestion = note },
                                onDelete = { viewModel.deleteNote(note.noteId) },
                                onUpdateAnswer = { ans -> viewModel.updateAnswer(note, ans) }
                            )
                        }
                    }
                }
            } else {
                // Casual Journaling / Notes Tab Content
                if (journalList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "My Notes",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No personal journal entries yet.\nTap 'New Note' to start free-range journaling.",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(journalList, key = { it.noteId }) { note ->
                            JournalEntryCard(
                                note = note,
                                onClick = { viewingJournal = note },
                                onEdit = { editingJournal = note },
                                onDelete = { viewModel.deleteNote(note.noteId) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs for Questions
    if (showAddQuestionDialog) {
        AddQuestionDialog(
            onDismiss = { showAddQuestionDialog = false },
            onSave = { question, extraNotes ->
                viewModel.addQuestion(question, extraNotes)
                showAddQuestionDialog = false
            }
        )
    }

    viewingQuestion?.let { note ->
        ViewQuestionDialog(
            note = note,
            onDismiss = { viewingQuestion = null },
            onEdit = {
                val target = viewingQuestion
                viewingQuestion = null
                editingQuestion = target
            },
            onDelete = {
                viewModel.deleteNote(note.noteId)
                viewingQuestion = null
            }
        )
    }

    editingQuestion?.let { note ->
        EditQuestionDialog(
            note = note,
            onDismiss = { editingQuestion = null },
            onSave = { q, extra, ans ->
                viewModel.updateQuestion(note, q, extra, ans)
                editingQuestion = null
            }
        )
    }

    // Dialogs for Journaling
    if (showAddJournalDialog) {
        JournalEditorDialog(
            title = "New Note",
            initialTitle = "",
            initialContent = "",
            onDismiss = { showAddJournalDialog = false },
            onSave = { titleText, contentText ->
                viewModel.addJournalEntry(content = contentText, title = titleText)
                showAddJournalDialog = false
            }
        )
    }

    viewingJournal?.let { note ->
        ViewJournalDialog(
            note = note,
            onDismiss = { viewingJournal = null },
            onEdit = {
                val target = viewingJournal
                viewingJournal = null
                editingJournal = target
            },
            onDelete = {
                viewModel.deleteNote(note.noteId)
                viewingJournal = null
            }
        )
    }

    editingJournal?.let { note ->
        JournalEditorDialog(
            title = "Edit Note",
            initialTitle = note.title ?: "",
            initialContent = note.question,
            onDismiss = { editingJournal = null },
            onSave = { titleText, contentText ->
                viewModel.updateJournalEntry(note = note, content = contentText, title = titleText)
                editingJournal = null
            }
        )
    }
}

@Composable
fun QuestionCard(
    note: ConsultationEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onUpdateAnswer: (String) -> Unit
) {
    var doctorAnswer by remember { mutableStateOf(note.answer ?: "") }
    val timeFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(note.timestamp) { timeFormatter.format(Date(note.timestamp)) }

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Q: ${note.question}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Created: $formattedTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Question", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Question", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (!note.extraNotes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Notes: ${note.extraNotes}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!note.answer.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Doctor's Answer:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = note.answer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                OutlinedTextField(
                    value = doctorAnswer,
                    onValueChange = { doctorAnswer = it },
                    label = { Text(stringResource(id = R.string.prompt_doctor_answer)) },
                    placeholder = { Text("e.g. Normal; monitor and rest") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (doctorAnswer.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { onUpdateAnswer(doctorAnswer) }) {
                        Text(stringResource(id = R.string.action_save_answer))
                    }
                }
            }
        }
    }
}

@Composable
fun JournalEntryCard(
    note: ConsultationEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(note.timestamp) { timeFormatter.format(Date(note.timestamp)) }
    val displayTitle = if (!note.title.isNullOrBlank()) note.title else "Personal Journal"

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Note", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Note", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note.question,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ViewQuestionDialog(
    note: ConsultationEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(note.timestamp) { timeFormatter.format(Date(note.timestamp)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Question Details", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = "Recorded: $formattedTime", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                HorizontalDivider()
                Column {
                    Text(text = "Question", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(text = note.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
                if (!note.extraNotes.isNullOrBlank()) {
                    HorizontalDivider()
                    Column {
                        Text(text = "Additional Context / Notes", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Text(text = note.extraNotes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                HorizontalDivider()
                Column {
                    Text(text = "Doctor's Answer", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(
                        text = if (!note.answer.isNullOrBlank()) note.answer else "Pending doctor consultation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (!note.answer.isNullOrBlank()) MaterialTheme.colorScheme.primary else Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
fun EditQuestionDialog(
    note: ConsultationEntity,
    onDismiss: () -> Unit,
    onSave: (question: String, extraNotes: String, answer: String?) -> Unit
) {
    var question by remember { mutableStateOf(note.question) }
    var extraNotes by remember { mutableStateOf(note.extraNotes ?: "") }
    var answer by remember { mutableStateOf(note.answer ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Question", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(stringResource(id = R.string.prompt_question)) },
                    placeholder = { Text("e.g. Is mild swelling normal at 32 weeks?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text(stringResource(id = R.string.prompt_extra_notes)) },
                    placeholder = { Text("e.g. Started yesterday evening") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text(stringResource(id = R.string.prompt_doctor_answer)) },
                    placeholder = { Text("e.g. Normal; elevate feet and monitor BP") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(question, extraNotes, answer) },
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

@Composable
fun ViewJournalDialog(
    note: ConsultationEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatter = remember { SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(note.timestamp) { timeFormatter.format(Date(note.timestamp)) }
    val displayTitle = if (!note.title.isNullOrBlank()) note.title else "Personal Journal"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = displayTitle, fontWeight = FontWeight.Bold)
                Text(text = formattedTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = note.question,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 22.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
fun JournalEditorDialog(
    title: String,
    initialTitle: String,
    initialContent: String,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    var noteTitle by remember { mutableStateOf(initialTitle) }
    var noteContent by remember { mutableStateOf(initialContent) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Title (Optional)") },
                    placeholder = { Text("e.g. Morning thoughts, kicks felt") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    label = { Text("My Notes") },
                    placeholder = { Text("Type your notes here....") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteTitle, noteContent) },
                enabled = noteContent.isNotBlank()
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
                    label = { Text(stringResource(id = R.string.prompt_question)) },
                    placeholder = { Text("e.g. Is mild swelling normal at 32 weeks?") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text(stringResource(id = R.string.prompt_extra_notes)) },
                    placeholder = { Text("e.g. Started yesterday evening") },
                    modifier = Modifier.fillMaxWidth()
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