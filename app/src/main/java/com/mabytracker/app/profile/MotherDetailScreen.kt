package com.mabytracker.app.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.ui.MabyDatePickerField
import com.mabytracker.app.ui.MabyDropdownField
import com.mabytracker.app.ui.ProfileAvatarPicker
import com.mabytracker.app.ui.isDateInFuture
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MotherDetailScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToBabyDetails: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var icNumber by remember { mutableStateOf("") }
    var lnmp by remember { mutableStateOf("") }
    var edd by remember { mutableStateOf("") }
    var pregnancyCount by remember { mutableStateOf("") }
    var previousBirth by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var heightCm by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var emergencyContactName by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }
    var profileImageUri by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showIncompleteAlert by remember { mutableStateOf(false) }

    // Smart auto-calc hints & progressive disclosure
    var suggestedEddFromLmp by remember { mutableStateOf<String?>(null) }
    var autoCalcNote by remember { mutableStateOf<String?>(null) }
    var showOptionalSection by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val derivedDobMillis = remember(icNumber) { parseMalaysianIcDob(icNumber) }
    val derivedDobStr = remember(derivedDobMillis) {
        derivedDobMillis?.let { dateFormatter.format(Date(it)) }
    }

    LaunchedEffect(uiState.mother) {
        uiState.mother?.let { mother ->
            name = mother.fullName
            icNumber = mother.icNumber ?: ""
            lnmp = mother.lnmp?.let { dateFormatter.format(Date(it)) } ?: ""
            edd = mother.expectedDueDate?.let { dateFormatter.format(Date(it)) } ?: ""
            pregnancyCount = mother.pregnancyCount ?: ""
            previousBirth = mother.previousBirth ?: ""
            bloodGroup = mother.bloodType ?: ""
            heightCm = mother.heightCm?.toString() ?: ""
            allergies = mother.allergies ?: ""
            emergencyContactName = mother.emergencyContactName ?: ""
            emergencyContactPhone = mother.emergencyContactPhone ?: ""
            profileImageUri = mother.profileImageUri

            // Auto-expand optional details if the mother already saved any optional info
            if (pregnancyCount.isNotBlank() || previousBirth.isNotBlank() || heightCm.isNotBlank() ||
                allergies.isNotBlank() || emergencyContactName.isNotBlank() || emergencyContactPhone.isNotBlank()
            ) {
                showOptionalSection = true
            }
        }
    }

    val pregnancyCountOptions = listOf("1 (First Pregnancy)", "2", "3", "4", "5", "6+")
    val previousBirtOptions = listOf("0 (None)", "1", "2", "3", "4", "5+")
    val bloodOptions = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mother Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        if (uiState.babies.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Baby Profiles:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                uiState.babies.forEach { baby ->
                    AssistChip(
                        onClick = { onNavigateToBabyDetails(baby.id) },
                        label = { Text(baby.name) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "View ${baby.name}",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }

        ProfileAvatarPicker(
            imageUri = profileImageUri,
            onImageSelected = { profileImageUri = it }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // --- ESSENTIAL INFORMATION (Always Visible) ---
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = "Essential Details",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null
                },
                label = { Text("Full Name *") },
                placeholder = { Text("e.g. Nur Aisyah binti Ahmad") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = icNumber,
                onValueChange = {
                    if (it.length <= 12 && it.all { char -> char.isDigit() }) {
                        icNumber = it
                        errorMessage = null
                    }
                },
                label = { Text("IC Number *") },
                placeholder = { Text("e.g. 950412105678") },
                supportingText = derivedDobStr?.let {
                    { Text("Auto-detected Date of Birth: $it", color = MaterialTheme.colorScheme.primary) }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MabyDatePickerField(
                    label = "Last Period (LMP) *",
                    selectedDate = lnmp,
                    onDateSelected = { selectedLmp ->
                        lnmp = selectedLmp
                        errorMessage = null
                        val estimatedEdd = addDaysToDateString(selectedLmp, 280)
                        if (estimatedEdd != null) {
                            if (edd.isBlank()) {
                                edd = estimatedEdd
                                suggestedEddFromLmp = null
                                autoCalcNote = "Due Date (EDD) auto-calculated from LMP (+40 weeks). Tap EDD to adjust if needed."
                            } else if (edd != estimatedEdd) {
                                suggestedEddFromLmp = estimatedEdd
                                autoCalcNote = null
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    allowFutureDates = false
                )
                MabyDatePickerField(
                    label = "Due Date (EDD) *",
                    selectedDate = edd,
                    onDateSelected = { selectedEdd ->
                        edd = selectedEdd
                        errorMessage = null
                        suggestedEddFromLmp = null
                        if (lnmp.isBlank()) {
                            val estimatedLmp = addDaysToDateString(selectedEdd, -280)
                            val lmpMillis = estimatedLmp?.let {
                                try { dateFormatter.parse(it)?.time } catch (_: Exception) { null }
                            }
                            if (estimatedLmp != null && lmpMillis != null && !isDateInFuture(lmpMillis)) {
                                lnmp = estimatedLmp
                                autoCalcNote = "Last Period (LMP) auto-estimated from EDD (-40 weeks)."
                            }
                        } else {
                            autoCalcNote = null
                        }
                    },
                    modifier = Modifier.weight(1f),
                    allowFutureDates = true
                )
            }

            if (autoCalcNote != null) {
                Text(
                    text = autoCalcNote!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (suggestedEddFromLmp != null) {
                AssistChip(
                    onClick = {
                        edd = suggestedEddFromLmp!!
                        suggestedEddFromLmp = null
                        autoCalcNote = "Due Date updated to $edd (LMP + 40 weeks)."
                    },
                    label = { Text("Update EDD to $suggestedEddFromLmp (LMP + 40 wks)?") }
                )
            }

            MabyDropdownField(
                label = "Blood Type *",
                options = bloodOptions,
                selectedValue = bloodGroup,
                onValueChange = {
                    bloodGroup = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth()
            )

            // --- COLLAPSIBLE OPTIONAL MEDICAL DETAILS (Progressive Disclosure) ---
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showOptionalSection = !showOptionalSection },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Additional Medical Details (Optional)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Height, pregnancy history, allergies & emergency contact",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showOptionalSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (showOptionalSection) "Collapse" else "Expand"
                        )
                    }

                    AnimatedVisibility(visible = showOptionalSection) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                MabyDropdownField(
                                    label = "Pregnancy Count",
                                    options = pregnancyCountOptions,
                                    selectedValue = pregnancyCount,
                                    onValueChange = { pregnancyCount = it },
                                    modifier = Modifier.weight(1f)
                                )
                                MabyDropdownField(
                                    label = "Previous Births",
                                    options = previousBirtOptions,
                                    selectedValue = previousBirth,
                                    onValueChange = { previousBirth = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = heightCm,
                                onValueChange = { heightCm = it },
                                label = { Text("Height (cm)") },
                                placeholder = { Text("e.g. 160") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )

                            OutlinedTextField(
                                value = allergies,
                                onValueChange = { allergies = it },
                                label = { Text("Allergies") },
                                placeholder = { Text("e.g. Penicillin, Seafood, None") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = emergencyContactName,
                                    onValueChange = { emergencyContactName = it },
                                    label = { Text("Emergency Contact Name") },
                                    placeholder = { Text("e.g. Ahmad bin Ali") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = emergencyContactPhone,
                                    onValueChange = { emergencyContactPhone = it },
                                    label = { Text("Emergency Phone Number") },
                                    placeholder = { Text("e.g. 0123456789") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                                )
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (name.isBlank() || icNumber.isBlank() || lnmp.isBlank() || edd.isBlank() || bloodGroup.isBlank()) {
                        errorMessage = "Please complete all required fields"
                        showIncompleteAlert = true
                        return@Button
                    }
                    if (icNumber.length != 12) {
                        errorMessage = "IC Number must be exactly 12 digits."
                        return@Button
                    }

                    val parsedLnmp = try { dateFormatter.parse(lnmp)?.time } catch (_: Exception) { null }
                    val parsedEdd = try { dateFormatter.parse(edd)?.time } catch (_: Exception) { null }
                    if (parsedLnmp == null || parsedEdd == null) {
                        errorMessage = "Please complete all required fields"
                        showIncompleteAlert = true
                        return@Button
                    }
                    if (isDateInFuture(parsedLnmp)) {
                        errorMessage = "Last Period (LMP) date cannot be in the future."
                        return@Button
                    }

                    errorMessage = null
                    val parsedHeight = heightCm.toFloatOrNull()

                    viewModel.updateMotherProfile(
                        name = name.trim(),
                        icNumber = icNumber,
                        lnmpMillis = parsedLnmp,
                        eddMillis = parsedEdd,
                        pregnancyCount = pregnancyCount,
                        previousBirth = previousBirth,
                        bloodType = bloodGroup,
                        heightCm = parsedHeight,
                        allergies = allergies,
                        emergencyContactName = emergencyContactName,
                        emergencyContactPhone = emergencyContactPhone,
                        profileImageUri = profileImageUri,
                        dateOfBirthMillis = derivedDobMillis
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Profile")
            }
        }
    }

    if (showIncompleteAlert) {
        AlertDialog(
            onDismissRequest = { showIncompleteAlert = false },
            title = { Text("Incomplete Profile") },
            text = { Text("Please complete all required fields") },
            confirmButton = {
                TextButton(onClick = { showIncompleteAlert = false }) {
                    Text("OK")
                }
            }
        )
    }
}

private fun addDaysToDateString(dateStr: String, days: Int): String? {
    return try {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val parsed = formatter.parse(dateStr) ?: return null
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, days)
        }
        formatter.format(cal.time)
    } catch (_: Exception) {
        null
    }
}

private fun parseMalaysianIcDob(icNumber: String): Long? {
    if (icNumber.length != 12 || !icNumber.all { it.isDigit() }) return null
    val yy = icNumber.substring(0, 2).toIntOrNull() ?: return null
    val mm = icNumber.substring(2, 4).toIntOrNull() ?: return null
    val dd = icNumber.substring(4, 6).toIntOrNull() ?: return null
    if (mm !in 1..12 || dd !in 1..31) return null

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val currentTwoDigitYear = currentYear % 100
    val fullYear = if (yy <= currentTwoDigitYear) 2000 + yy else 1900 + yy

    val cal = Calendar.getInstance().apply {
        isLenient = false
        clear()
        set(fullYear, mm - 1, dd)
    }
    return try {
        val timeMillis = cal.timeInMillis
        if (isDateInFuture(timeMillis)) null else timeMillis
    } catch (_: Exception) {
        null
    }
}
