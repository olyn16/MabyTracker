package com.mabytracker.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mabytracker.app.appointments.AppointmentViewModel
import com.mabytracker.app.consultation.ConsultationViewModel
import com.mabytracker.app.medicationContraction.MedicationContractionViewModel
import com.mabytracker.app.newbornCare.NewbornCareViewModel
import com.mabytracker.app.profile.ProfileViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavController,
    appointmentViewModel: AppointmentViewModel? = null,
    medViewModel: MedicationContractionViewModel? = null,
    consultationViewModel: ConsultationViewModel? = null,
    newbornCareViewModel: NewbornCareViewModel? = null,
    profileViewModel: ProfileViewModel? = null
) {
    val appointmentState by appointmentViewModel?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val medState by medViewModel?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val consultationState by consultationViewModel?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val newbornCareState by newbornCareViewModel?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val profileState by profileViewModel?.uiState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }

    val motherName = profileState?.mother?.fullName?.trim()?.takeIf { it.isNotBlank() }
    val primaryBaby = profileState?.babies?.firstOrNull()
    val babyName = primaryBaby?.name?.trim()?.takeIf { it.isNotBlank() }

    val nextAppointment = appointmentState?.appointments?.firstOrNull { !it.isCompleted }
    // Get active medications
    val medications = medState?.medications.orEmpty()
    // Get doctor questions
    val questions = consultationState?.notes.orEmpty()

    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayCareRecords = remember(newbornCareState?.records, startOfToday) {
        newbornCareState?.records.orEmpty().filter { it.startTime >= startOfToday }
    }
    val todayFeedings = remember(todayCareRecords) { todayCareRecords.filter { it.activityType == "Feeding" } }
    val todayDiapers = remember(todayCareRecords) { todayCareRecords.filter { it.activityType == "Diaper" } }
    val todaySleeps = remember(todayCareRecords) { todayCareRecords.filter { it.activityType == "Sleep" } }
    val latestActivity = remember(todayCareRecords) { todayCareRecords.maxByOrNull { it.startTime } }
    val lastFeedingRecord = remember(newbornCareState?.records) {
        newbornCareState?.records.orEmpty().firstOrNull { it.activityType == "Feeding" }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(scaffoldPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val expectedDueDate = profileState?.mother?.expectedDueDate
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = if (motherName != null) "Welcome back, $motherName!" else "Welcome to MabyTracker!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (babyName != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tracking care for $babyName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    } else if (expectedDueDate != null && expectedDueDate > 0L) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val todayCal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        val dueCal = Calendar.getInstance().apply {
                            timeInMillis = expectedDueDate
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        val daysRemaining = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(dueCal.timeInMillis - todayCal.timeInMillis).toInt()
                        Text(
                            text = if (daysRemaining > 0) "Pregnancy Journey • $daysRemaining days to due date" else "Pregnancy Journey • Due date reached",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pregnancy & Maternal Health Tracker",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        if (primaryBaby == null) {
            item {
                val expectedDueDate = profileState?.mother?.expectedDueDate
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("mother_details") },
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Due Date Countdown",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = { navController.navigate("mother_details") }) {
                                Text(if (expectedDueDate != null && expectedDueDate > 0L) "Edit EDD" else "Set EDD")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (expectedDueDate != null && expectedDueDate > 0L) {
                            val todayCal = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val dueCal = Calendar.getInstance().apply {
                                timeInMillis = expectedDueDate
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val diffMillis = dueCal.timeInMillis - todayCal.timeInMillis
                            val daysRemaining = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()
                            val weeksRemaining = daysRemaining / 7
                            val extraDays = daysRemaining % 7

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (daysRemaining > 0) {
                                        Text(
                                            text = "$daysRemaining",
                                            fontSize = 42.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Days to Go",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "$weeksRemaining weeks and $extraDays days remaining",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else if (daysRemaining == 0) {
                                        Text(
                                            text = "Due Today! 🎉",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Your baby's expected arrival day is here!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = "${-daysRemaining} Days",
                                            fontSize = 36.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Text(
                                            text = "Past Estimated Due Date",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Baby could arrive any moment now. Stay prepared!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Estimated Due Date:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = dateFormatter.format(Date(expectedDueDate)),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            val lnmp = profileState?.mother?.lnmp
                            if (lnmp != null && lnmp > 0L) {
                                val gestDiff = todayCal.timeInMillis - lnmp
                                val gestDays = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(gestDiff).toInt()
                                if (gestDays >= 0) {
                                    val gestWeeks = gestDays / 7
                                    val gestExtra = gestDays % 7
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Gestational Age:",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = "Week $gestWeeks + $gestExtra days",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No Due Date Set Yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Set your expected due date in Mother's Profile to start your countdown.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(onClick = { navController.navigate("mother_details") }) {
                                        Text("Set Due Date")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (primaryBaby != null) {
            item {
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("newborn_care") }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ChildCare,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (babyName != null) "$babyName's Daily Care" else "Baby Daily Care Summary",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(onClick = { navController.navigate("newborn_care") }) {
                                Text("Track Care")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        if (todayCareRecords.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Feeding metric box
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Feeding", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${todayFeedings.size} feeds",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Diaper metric box
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Diapers", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${todayDiapers.size} changes",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Sleep metric box
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Sleep", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${todaySleeps.size} logs",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            latestActivity?.let { last ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Latest: ${last.activityType} • ${last.activityDetails} (${timeFormatter.format(Date(last.startTime))})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = "No care activities logged today. Tap to track feeding, diaper, and sleep.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (newbornCareViewModel != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                fun quickLog(type: String, details: String) {
                                    newbornCareViewModel.logActivity(type, details) { createdId ->
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Logged: $type ($details)",
                                                actionLabel = "Undo",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                newbornCareViewModel.deleteRecord(createdId)
                                            }
                                        }
                                    }
                                }

                                AssistChip(
                                    onClick = { quickLog("Diaper", "Wet") },
                                    label = { Text("+ Wet Diaper") }
                                )
                                AssistChip(
                                    onClick = { quickLog("Diaper", "Soiled") },
                                    label = { Text("+ Soiled Diaper") }
                                )
                                lastFeedingRecord?.let { lastFeed ->
                                    AssistChip(
                                        onClick = { quickLog("Feeding", lastFeed.activityDetails) },
                                        label = { Text("+ Repeat Feed") }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Upcoming Appointments Card
        item {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("appointments") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Upcoming Appointments",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { navController.navigate("appointments") }) {
                            Text("View All")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (nextAppointment != null) {
                        val dateStr = dateFormatter.format(Date(nextAppointment.appointmentDate))
                        Text(
                            text = "Clinic: ${nextAppointment.clinicName}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Date: $dateStr at ${nextAppointment.appointmentTime}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!nextAppointment.notes.isNullOrBlank()) {
                            Text(
                                text = "Notes: ${nextAppointment.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "No upcoming appointments scheduled. Tap to add one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Active Medication Reminders Card
        item {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("medication_contraction") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MedicalServices,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Medications & Reminders",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { navController.navigate("medication_contraction") }) {
                            Text("Manage")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (medications.isNotEmpty()) {
                        medications.take(3).forEach { med ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = med.isTaken,
                                        onCheckedChange = { medViewModel?.toggleMedicationTaken(med) }
                                    )
                                    Text(
                                        text = "${med.name} (${med.dosage})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (med.isTaken) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                        textDecoration = if (med.isTaken) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }
                                Text(
                                    text = med.timeOfDay,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No active medications logged.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. My Questions (Consultation Checklist)
        item {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("consultation") }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.QuestionAnswer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Questions for Doctor",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = { navController.navigate("consultation") }) {
                            Text("Prepare")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val unansweredQuestions = questions.filter { it.answer.isNullOrBlank() }
                    if (unansweredQuestions.isNotEmpty()) {
                        unansweredQuestions.take(3).forEach { q ->
                            Text(
                                text = "• ${q.question}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        Text(
                            text = "No pending questions for your next visit.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    }
}
