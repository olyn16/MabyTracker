package com.mabytracker.app.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import java.text.SimpleDateFormat
import java.util.*

data class CalendarDay(
    val dayNum: Int?,
    val dateMillis: Long? = null,
    val hasAppointments: Boolean = false,
    val appointmentList: List<AppointmentEntity> = emptyList()
)

@Composable
fun AppointmentScreen(viewModel: AppointmentViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var viewingAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }
    var editingAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }

    var currentCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    val year = currentCalendar.get(Calendar.YEAR)
    val month = currentCalendar.get(Calendar.MONTH)

    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val monthYearStr = monthYearFormat.format(currentCalendar.time)

    val daysList = remember(year, month, uiState.appointments) {
        getDaysForMonth(year, month, uiState.appointments)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Appointment", tint = Color.White)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Month Header & Navigation Arrows
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthYearStr,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {
                            currentCalendar = (currentCalendar.clone() as Calendar).apply {
                                add(Calendar.MONTH, -1)
                            }
                        }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                        }
                        IconButton(onClick = {
                            currentCalendar = (currentCalendar.clone() as Calendar).apply {
                                add(Calendar.MONTH, 1)
                            }
                        }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                        }
                    }
                }
            }

            // Calendar Grid Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // Weekday headers
                        val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            weekdays.forEach { day ->
                                Text(
                                    text = day,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Gray,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        // Days grid (chunks of 7)
                        val weeks = daysList.chunked(7)
                        weeks.forEach { week ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                week.forEach { day ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (day.dayNum != null) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = "${day.dayNum}",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                if (day.hasAppointments) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        day.appointmentList.take(3).forEachIndexed { index, _ ->
                                                            val dotColor = when (index % 4) {
                                                                0 -> Color(0xFF795548) // Brown/purple
                                                                1 -> Color(0xFFFF9800) // Orange
                                                                2 -> Color(0xFF4CAF50) // Green
                                                                else -> Color(0xFF03A9F4) // Blue
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(6.dp)
                                                                    .clip(CircleShape)
                                                                    .background(dotColor)
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming Appointments Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Appointments",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { /* View all action */ }) {
                        Text("View All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Appointments List
            if (uiState.isLoading) {
                item {
                    CircularProgressIndicator(modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally))
                }
            } else if (uiState.appointments.isEmpty()) {
                item {
                    Text("No upcoming appointments scheduled.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            } else {
                items(uiState.appointments) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onClick = { viewingAppointment = appointment },
                        onEdit = { editingAppointment = appointment },
                        onDelete = { viewModel.deleteAppointment(appointment.appointmentId) }
                    )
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

    // View Appointment Details Dialog
    viewingAppointment?.let { appointment ->
        ViewAppointmentDetailsDialog(
            appointment = appointment,
            onDismiss = { viewingAppointment = null },
            onEdit = {
                val toEdit = viewingAppointment
                viewingAppointment = null
                editingAppointment = toEdit
            },
            onDelete = {
                viewModel.deleteAppointment(appointment.appointmentId)
                viewingAppointment = null
            }
        )
    }

    // Edit Appointment Details Dialog
    editingAppointment?.let { appointment ->
        EditAppointmentDialog(
            appointment = appointment,
            onDismiss = { editingAppointment = null },
            onSave = { clinicName, dateMillis, time, notes ->
                viewModel.updateAppointment(
                    appointmentId = appointment.appointmentId,
                    clinicName = clinicName,
                    date = dateMillis,
                    time = time,
                    notes = notes,
                    isCompleted = appointment.isCompleted
                )
                editingAppointment = null
            }
        )
    }
}

fun getDaysForMonth(year: Int, month: Int, appointments: List<AppointmentEntity>): List<CalendarDay> {
    val calendar = Calendar.getInstance().apply {
        set(year, month, 1)
    }
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val days = mutableListOf<CalendarDay>()

    for (i in 0 until firstDayOfWeek) {
        days.add(CalendarDay(dayNum = null))
    }

    for (day in 1..maxDaysInMonth) {
        val dayCalendar = Calendar.getInstance().apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStart = dayCalendar.timeInMillis
        val dayEnd = dayStart + 24 * 60 * 60 * 1000L

        val dayAppointments = appointments.filter { it.appointmentDate in dayStart until dayEnd }

        days.add(
            CalendarDay(
                dayNum = day,
                dateMillis = dayStart,
                hasAppointments = dayAppointments.isNotEmpty(),
                appointmentList = dayAppointments
            )
        )
    }

    while (days.size % 7 != 0) {
        days.add(CalendarDay(dayNum = null))
    }

    return days
}

@Composable
fun AppointmentCard(
    appointment: AppointmentEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val monthFormatter = SimpleDateFormat("MMM", Locale.getDefault())
    val dayFormatter = SimpleDateFormat("dd", Locale.getDefault())
    val dateObj = Date(appointment.appointmentDate)
    val monthStr = monthFormatter.format(dateObj).uppercase(Locale.getDefault())
    val dayStr = dayFormatter.format(dateObj)
    val notesText = if (!appointment.notes.isNullOrBlank()) appointment.notes else "Clinic Visit"

    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Date Badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthStr,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dayStr,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column {
                    Text(
                        text = appointment.clinicName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${appointment.appointmentTime}, $notesText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun ViewAppointmentDetailsDialog(
    appointment: AppointmentEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val fullDateFormatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    val dateStr = fullDateFormatter.format(Date(appointment.appointmentDate))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Appointment Details", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text("Clinic / Hospital", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(
                        text = appointment.clinicName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider()

                Column {
                    Text("Date & Time", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(
                        text = "$dateStr at ${appointment.appointmentTime}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                HorizontalDivider()

                Column {
                    Text("Notes / Purpose", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(
                        text = if (!appointment.notes.isNullOrBlank()) appointment.notes else "None provided",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                HorizontalDivider()

                Column {
                    Text("Status", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(
                        text = if (appointment.isCompleted) "Completed" else "Scheduled",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (appointment.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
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
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
fun EditAppointmentDialog(
    appointment: AppointmentEntity,
    onDismiss: () -> Unit,
    onSave: (clinicName: String, dateMillis: Long, time: String, notes: String) -> Unit
) {
    var clinicName by remember { mutableStateOf(appointment.clinicName) }
    val initialDateStr = remember(appointment.appointmentDate) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(appointment.appointmentDate))
    }
    var appointmentDateStr by remember { mutableStateOf(initialDateStr) }
    var time by remember { mutableStateOf(appointment.appointmentTime) }
    var notes by remember { mutableStateOf(appointment.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Appointment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = clinicName,
                    onValueChange = { clinicName = it },
                    label = { Text(stringResource(id = R.string.prompt_clinic_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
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
                    label = { Text(stringResource(id = R.string.prompt_notes)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val millis = try {
                        formatter.parse(appointmentDateStr)?.time
                    } catch (e: Exception) {
                        appointment.appointmentDate
                    } ?: appointment.appointmentDate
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
