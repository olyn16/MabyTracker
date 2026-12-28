package com.mabytracker.app.newbornCare

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NewbornCareScreen(viewModel: NewbornCareViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<NewbornCareEntity?>(null) }
    var currentActivityType by remember { mutableStateOf("") }

    // Dialog state variables - nothing pre-selected so user chooses explicitly
    var feedingMethod by remember { mutableStateOf("") }
    var feedAmount by remember { mutableStateOf("") }
    var feedUnit by remember { mutableStateOf("") }
    var feedingSide by remember { mutableStateOf("") }
    var feedingDuration by remember { mutableStateOf("") }

    // Diaper
    var diaperStatus by remember { mutableStateOf("") }

    // Sleep
    var sleepAmount by remember { mutableStateOf("") }
    var sleepUnit by remember { mutableStateOf("") }
    var sleepType by remember { mutableStateOf("") }

    // Selected side for live breastfeeding timer
    var timerSide by remember { mutableStateOf("Left") }

    // Last logged entry of each type (from user's own history — never hardcoded)
    val lastFeeding = remember(uiState.records) { uiState.records.firstOrNull { it.activityType == "Feeding" } }
    val lastDiaper = remember(uiState.records) { uiState.records.firstOrNull { it.activityType == "Diaper" } }
    val lastSleep = remember(uiState.records) { uiState.records.firstOrNull { it.activityType == "Sleep" } }
    val quickRepeatEntries = remember(lastFeeding, lastDiaper, lastSleep) {
        listOfNotNull(lastFeeding, lastDiaper, lastSleep)
    }

    fun buildCareFeedback(activityType: String, details: String): String {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayCount = uiState.records.count {
            it.startTime >= startOfToday && it.activityType == activityType
        } + 1
        return when (activityType) {
            "Feeding" -> {
                val nextCal = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 3) }
                val nextStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(nextCal.time)
                "Feed saved ($todayCount today) • Next feed around $nextStr"
            }
            "Diaper" -> "Diaper saved ($details) • $todayCount changes today"
            "Sleep" -> "Sleep saved ($details) • $todayCount logs today"
            else -> "Logged: $activityType ($details)"
        }
    }

    fun showUndoSnackbar(activityType: String, details: String, recordId: String) {
        val message = buildCareFeedback(activityType, details)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.deleteRecord(recordId)
            }
        }
    }

    fun populateFromRecord(record: NewbornCareEntity) {
        when (record.activityType) {
            "Feeding" -> {
                val details = record.activityDetails
                val directMatch = Regex("^Direct Breastfeeding\\s*-\\s*(Left|Right|Both)\\s*\\((.+?)\\s*mins?\\)$")
                    .find(details)
                val volumeMatch = Regex("^(Formula Milk|Expressed Breast Milk \\(EBM\\))\\s*-\\s*([0-9.]+)\\s*(ml|oz)$")
                    .find(details)
                if (directMatch != null) {
                    feedingMethod = "Direct Breastfeeding"
                    feedingSide = directMatch.groupValues[1]
                    feedingDuration = directMatch.groupValues[2].trim()
                    feedAmount = ""
                    feedUnit = ""
                } else if (volumeMatch != null) {
                    feedingMethod = volumeMatch.groupValues[1]
                    feedAmount = volumeMatch.groupValues[2]
                    feedUnit = volumeMatch.groupValues[3]
                    feedingSide = ""
                    feedingDuration = ""
                }
            }
            "Diaper" -> {
                val validStatuses = listOf("Wet", "Soiled", "Both", "Dry")
                diaperStatus = if (record.activityDetails in validStatuses) record.activityDetails else ""
            }
            "Sleep" -> {
                val sleepMatch = Regex("^([0-9.]+)\\s*(Hours|Minutes)\\s*-\\s*(Nap|Night Sleep)$")
                    .find(record.activityDetails)
                if (sleepMatch != null) {
                    sleepAmount = sleepMatch.groupValues[1]
                    sleepUnit = sleepMatch.groupValues[2]
                    sleepType = sleepMatch.groupValues[3]
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.title_todays_care),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 1-TAP REPEAT LAST QUICK LOG CHIPS (learned from user's own history)
            if (quickRepeatEntries.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "1-Tap Repeat Last",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickRepeatEntries.forEach { entry ->
                                AssistChip(
                                    onClick = {
                                        viewModel.logActivity(
                                            activityType = entry.activityType,
                                            details = entry.activityDetails
                                        ) { id ->
                                            showUndoSnackbar(entry.activityType, entry.activityDetails, id)
                                        }
                                    },
                                    label = { Text("${entry.activityType}: ${entry.activityDetails}") }
                                )
                            }
                        }
                    }
                }
            }

            // MANUAL ACTION BUTTONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            editingRecord = null
                            currentActivityType = "Feeding"
                            feedingMethod = ""
                            feedAmount = ""
                            feedUnit = ""
                            feedingSide = ""
                            feedingDuration = ""
                            showDialog = true
                        },
                        modifier = Modifier.weight(1f).height(84.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(id = R.string.action_feeding), style = MaterialTheme.typography.titleMedium)
                    }

                    Button(
                        onClick = {
                            editingRecord = null
                            currentActivityType = "Diaper"
                            diaperStatus = ""
                            showDialog = true
                        },
                        modifier = Modifier.weight(1f).height(84.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text(stringResource(id = R.string.action_diaper), style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        editingRecord = null
                        currentActivityType = "Sleep"
                        sleepAmount = ""
                        sleepUnit = ""
                        sleepType = ""
                        showDialog = true
                    },
                    modifier = Modifier.fillMaxWidth().height(68.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text(stringResource(id = R.string.action_sleep), style = MaterialTheme.typography.titleMedium)
                }
            }

            // LIVE TIMERS FOR SLEEP & BREASTFEEDING (Zero mental math at 3 AM)
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Care Timers",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Sleep Timer Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bedtime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Sleep Timer", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (uiState.isSleepTimerRunning) {
                                            formatElapsed(uiState.sleepTimerSeconds)
                                        } else {
                                            "Tap Start when baby sleeps"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (uiState.isSleepTimerRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.toggleSleepTimer { id, details ->
                                        showUndoSnackbar("Sleep", details, id)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.isSleepTimerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                                )
                            ) {
                                Icon(
                                    imageVector = if (uiState.isSleepTimerRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (uiState.isSleepTimerRunning) "Stop & Save" else "Start")
                            }
                        }

                        HorizontalDivider()

                        // Breastfeeding Timer Row
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Breastfeeding Timer", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (uiState.isBreastfeedTimerRunning) {
                                            "${uiState.breastfeedSide} • ${formatElapsed(uiState.breastfeedTimerSeconds)}"
                                        } else {
                                            "Pick side & tap Start"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (uiState.isBreastfeedTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = {
                                        viewModel.toggleBreastfeedTimer(timerSide) { id, details ->
                                            showUndoSnackbar("Feeding", details, id)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (uiState.isBreastfeedTimerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isBreastfeedTimerRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (uiState.isBreastfeedTimerRunning) "Stop & Save" else "Start")
                                }
                            }
                            if (!uiState.isBreastfeedTimerRunning) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Left", "Right", "Both").forEach { side ->
                                        FilterChip(
                                            selected = timerSide == side,
                                            onClick = { timerSide = side },
                                            label = { Text(side) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- ACTIVITY LOGS HEADER ---
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = stringResource(id = R.string.title_activity_logs), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
            }

            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (uiState.records.isEmpty()) {
                item {
                    Text("No activities logged yet.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(uiState.records, key = { it.recordId }) { record ->
                    val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val timeStr = formatter.format(Date(record.startTime))

                    val openEditDialog = {
                        editingRecord = record
                        currentActivityType = record.activityType
                        feedingMethod = ""
                        feedAmount = ""
                        feedUnit = ""
                        feedingSide = ""
                        feedingDuration = ""
                        diaperStatus = ""
                        sleepAmount = ""
                        sleepUnit = ""
                        sleepType = ""
                        populateFromRecord(record)
                        showDialog = true
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openEditDialog() }
                    ) {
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = openEditDialog) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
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
    }

    if (showDialog) {
        val lastSameType = when (currentActivityType) {
            "Feeding" -> lastFeeding
            "Diaper" -> lastDiaper
            "Sleep" -> lastSleep
            else -> null
        }

        AlertDialog(
            onDismissRequest = {
                showDialog = false
                editingRecord = null
            },
            title = { Text(if (editingRecord != null) "Edit $currentActivityType" else "Log $currentActivityType") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Personalized "Use Last Settings" shortcut (only for new logs when user has prior history)
                    if (editingRecord == null && lastSameType != null) {
                        AssistChip(
                            onClick = { populateFromRecord(lastSameType) },
                            leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Use last: ${lastSameType.activityDetails}") }
                        )
                    }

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
                            when (feedingMethod) {
                                "Direct Breastfeeding" -> {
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("10", "15", "20", "30").forEach { dur ->
                                            FilterChip(
                                                selected = feedingDuration == dur || feedingDuration == "$dur mins",
                                                onClick = { feedingDuration = dur },
                                                label = { Text("$dur mins") }
                                            )
                                        }
                                    }
                                }
                                "Formula Milk", "Expressed Breast Milk (EBM)" -> {
                                    Text("Unit", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("ml", "oz").forEach { unit ->
                                            FilterChip(
                                                selected = feedUnit == unit,
                                                onClick = { feedUnit = unit },
                                                label = { Text(unit) }
                                            )
                                        }
                                    }

                                    Text("Feed Size (Volume)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    val step = if (feedUnit == "oz") 0.5f else 10f
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                val current = feedAmount.toFloatOrNull() ?: 0f
                                                val next = (current - step).coerceAtLeast(0f)
                                                feedAmount = formatNumeric(next)
                                            }
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                        }
                                        OutlinedTextField(
                                            value = feedAmount,
                                            onValueChange = { feedAmount = it },
                                            label = { Text("Amount") },
                                            placeholder = { Text(if (feedUnit == "oz") "e.g. 4" else "e.g. 90") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                val current = feedAmount.toFloatOrNull() ?: 0f
                                                feedAmount = formatNumeric(current + step)
                                            }
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase")
                                        }
                                    }

                                    val presets = if (feedUnit == "oz") listOf("2", "3", "4", "5") else listOf("60", "90", "120", "150")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        presets.forEach { preset ->
                                            FilterChip(
                                                selected = feedAmount == preset,
                                                onClick = {
                                                    feedAmount = preset
                                                    if (feedUnit.isBlank()) feedUnit = "ml"
                                                },
                                                label = { Text(if (feedUnit.isBlank()) "$preset ml" else "$preset $feedUnit") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "Diaper" -> {
                            Text("Diaper Condition", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            val statuses = listOf("Wet", "Soiled", "Both", "Dry")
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
                            Text("Unit", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Hours", "Minutes").forEach { unit ->
                                    FilterChip(
                                        selected = sleepUnit == unit,
                                        onClick = { sleepUnit = unit },
                                        label = { Text(unit) }
                                    )
                                }
                            }

                            Text("Sleep Duration", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            OutlinedTextField(
                                value = sleepAmount,
                                onValueChange = { sleepAmount = it },
                                label = { Text("Enter duration") },
                                placeholder = { Text(if (sleepUnit == "Minutes") "e.g. 30" else "e.g. 2") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            val sleepPresets = if (sleepUnit == "Minutes") listOf("20", "30", "45", "60") else listOf("0.5", "1", "1.5", "2")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                sleepPresets.forEach { preset ->
                                    FilterChip(
                                        selected = sleepAmount == preset,
                                        onClick = {
                                            sleepAmount = preset
                                            if (sleepUnit.isBlank()) sleepUnit = "Hours"
                                        },
                                        label = { Text(if (sleepUnit == "Minutes") "${preset}m" else "${preset}h") }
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
                    "Feeding" -> feedingMethod.isNotBlank() && if (feedingMethod == "Direct Breastfeeding") {
                        feedingSide.isNotBlank() && feedingDuration.isNotBlank()
                    } else {
                        feedAmount.isNotBlank() && (feedAmount.toFloatOrNull() != null) && feedUnit.isNotBlank()
                    }
                    "Diaper" -> diaperStatus.isNotBlank()
                    "Sleep" -> sleepAmount.isNotBlank() && (sleepAmount.toFloatOrNull() != null) && sleepUnit.isNotBlank() && sleepType.isNotBlank()
                    else -> false
                }
                Button(
                    onClick = {
                        val trimmedDuration = feedingDuration.trim()
                        val formattedDuration = if (trimmedDuration.endsWith("mins")) trimmedDuration else "$trimmedDuration mins"
                        val details = when (currentActivityType) {
                            "Feeding" -> if (feedingMethod == "Direct Breastfeeding") {
                                "$feedingMethod - $feedingSide ($formattedDuration)"
                            } else {
                                "$feedingMethod - ${feedAmount.trim()} $feedUnit"
                            }
                            "Diaper" -> diaperStatus
                            "Sleep" -> "${sleepAmount.trim()} $sleepUnit - $sleepType"
                            else -> ""
                        }
                        val target = editingRecord
                        if (target != null) {
                            viewModel.updateRecord(target, details)
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar("Entry updated successfully")
                            }
                        } else {
                            val typeToSave = currentActivityType
                            viewModel.logActivity(typeToSave, details) { id ->
                                showUndoSnackbar(typeToSave, details, id)
                            }
                        }
                        editingRecord = null
                        showDialog = false
                    },
                    enabled = isValid
                ) { Text(if (editingRecord != null) "Save Changes" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    editingRecord = null
                    showDialog = false
                }) { Text("Cancel") }
            }
        )
    }
}

private fun formatElapsed(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
}

private fun formatNumeric(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString() else String.format(Locale.US, "%.1f", value)
}
