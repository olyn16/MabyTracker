package com.mabytracker.app.infantDevelopment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.mabytracker.app.profile.ProfileViewModel
import com.mabytracker.app.ui.MabyDatePickerField
import com.mabytracker.app.ui.isDateInFuture
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VaccinationScreen(
    viewModel: InfantDevelopmentViewModel,
    profileViewModel: ProfileViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val baby = profileState.babyEntities.firstOrNull()
    val babyName = baby?.name ?: "Baby Profile (None)"

    var showVaccineDialog by remember { mutableStateOf(false) }
    var editingVaccine by remember { mutableStateOf<VaccinationEntity?>(null) }
    var vaccineName by remember { mutableStateOf("") }
    var vaccineDate by remember { mutableStateOf("") }
    var vaccineNotes by remember { mutableStateOf("") }
    var vaccineDateError by remember { mutableStateOf<String?>(null) }

    val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val inputDateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    // Standard Malaysian KKM Schedule Items
    data class KkmVaccine(val age: String, val vaccine: String, val desc: String)
    val kkmSchedule = listOf(
        KkmVaccine("At Birth", "BCG & Hep B (1)", "Tuberculosis & Hepatitis B"),
        KkmVaccine("1 Month", "Hepatitis B (2)", "Hepatitis B booster"),
        KkmVaccine("2 Months", "DTaP / IPV / Hib (1)", "Pentavalent & Polio"),
        KkmVaccine("3 Months", "DTaP / IPV / Hib (2)", "Pentavalent & Polio"),
        KkmVaccine("5 Months", "DTaP / IPV / Hib (3)", "Pentavalent & Polio"),
        KkmVaccine("6 Months", "Hepatitis B (3)", "Hepatitis B final dose"),
        KkmVaccine("9 Months", "Measles (MMR 1)", "Measles immunization"),
        KkmVaccine("12 Months", "MMR (1) / JE", "Japanese Encephalitis & MMR"),
        KkmVaccine("18 Months", "DTaP Booster & MMR (2)", "Booster shots")
    )

    Scaffold(
        floatingActionButton = {
            if (baby != null) {
                FloatingActionButton(
                    onClick = {
                        editingVaccine = null
                        vaccineName = ""
                        vaccineDate = ""
                        vaccineNotes = ""
                        vaccineDateError = null
                        showVaccineDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Vaccine", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = babyName,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (baby == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("No Baby Profile Created Yet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Please go to the Profile tab to add your baby's profile. Vaccinations will reflect once created.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            // Title Header: Vaccination
            item {
                Text(
                    text = "Vaccination",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Text("Logged Records (KKM Standard)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Age", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text("Vaccine", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text("Date Given", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.width(64.dp))
                        }

                        HorizontalDivider()

                        if (uiState.vaccinationRecords.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                Text("No records logged yet. Tap + to add.", color = Color.Gray)
                            }
                        } else {
                            uiState.vaccinationRecords.forEachIndexed { index, vaccine ->
                                val dateStr = dateFormatter.format(Date(vaccine.dateGiven))
                                val calculatedAge = calculateAgeAtAdministration(baby?.dateOfBirth, vaccine.dateGiven)
                                val openEditVaccineDialog = {
                                    editingVaccine = vaccine
                                    vaccineName = vaccine.vaccineName
                                    vaccineDate = inputDateFormatter.format(Date(vaccine.dateGiven))
                                    vaccineNotes = vaccine.reactionNotes ?: ""
                                    vaccineDateError = null
                                    showVaccineDialog = true
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openEditVaccineDialog() }
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(calculatedAge, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 13.sp)
                                    Text(vaccine.vaccineName, modifier = Modifier.weight(1.2f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(dateStr, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = openEditVaccineDialog,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteVaccine(vaccine.recordId) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                if (index < uiState.vaccinationRecords.size - 1) {
                                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Malaysian National Immunisation Schedule (KKM Checklist)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Tap items to mark as received / update records", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        kkmSchedule.forEachIndexed { index, item ->
                            val matchedRecord = uiState.vaccinationRecords.find { it.vaccineName.contains(item.vaccine, ignoreCase = true) }
                            val isReceived = matchedRecord != null

                            if (index > 0) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.3f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = baby != null) {
                                        if (isReceived) {
                                            matchedRecord?.let { viewModel.deleteVaccine(it.recordId) }
                                        } else {
                                            viewModel.addVaccination(item.vaccine, System.currentTimeMillis(), "Checked via KKM Checklist")
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (isReceived) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isReceived) Color(0xFF4CAF50) else Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.vaccine,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isReceived) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                            textDecoration = if (isReceived) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Text(
                                            text = item.desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isReceived) Color.LightGray else Color.Gray
                                        )
                                    }
                                }
                                Text(
                                    text = item.age,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isReceived) Color.Gray else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVaccineDialog) {
        AlertDialog(
            onDismissRequest = {
                showVaccineDialog = false
                editingVaccine = null
                vaccineDateError = null
            },
            title = { Text(if (editingVaccine != null) "Edit Vaccination" else "Log Vaccination") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = vaccineName,
                        onValueChange = { vaccineName = it },
                        label = { Text("Vaccine Name (e.g. BCG, Polio, MMR)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MabyDatePickerField(
                        label = "Date Given",
                        selectedDate = vaccineDate,
                        onDateSelected = {
                            vaccineDate = it
                            vaccineDateError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        allowFutureDates = false
                    )
                    if (vaccineDateError != null) {
                        Text(
                            text = vaccineDateError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = vaccineNotes,
                        onValueChange = { vaccineNotes = it },
                        label = { Text("Notes / Reaction (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val millis = try { inputDateFormatter.parse(vaccineDate)?.time } catch (_: Exception) { null }
                        if (millis == null) {
                            vaccineDateError = "Please select a valid date."
                            return@Button
                        }
                        if (isDateInFuture(millis)) {
                            vaccineDateError = "Vaccination date cannot be in the future."
                            return@Button
                        }
                        vaccineDateError = null
                        val target = editingVaccine
                        if (target != null) {
                            viewModel.updateVaccination(target, vaccineName, millis, vaccineNotes)
                        } else {
                            viewModel.addVaccination(vaccineName, millis, vaccineNotes)
                        }
                        showVaccineDialog = false
                        editingVaccine = null
                        vaccineName = ""
                        vaccineDate = ""
                        vaccineNotes = ""
                    },
                    enabled = vaccineName.isNotBlank() && vaccineDate.isNotBlank()
                ) { Text(if (editingVaccine != null) "Save Changes" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showVaccineDialog = false
                    editingVaccine = null
                    vaccineDateError = null
                }) { Text("Cancel") }
            }
        )
    }
}

fun calculateAgeAtAdministration(dobMillis: Long?, givenMillis: Long): String {
    if (dobMillis == null || dobMillis == 0L) return "Given"
    val diffMillis = givenMillis - dobMillis
    val diffDays = diffMillis / (24 * 60 * 60 * 1000L)
    if (diffDays <= 3) return "At Birth"
    val diffWeeks = diffDays / 7
    if (diffWeeks <= 4) return "$diffWeeks weeks"
    val diffMonths = diffDays / 30
    if (diffMonths < 12) return "$diffMonths months"
    val diffYears = diffMonths / 12
    val remainingMonths = diffMonths % 12
    return if (remainingMonths == 0L) "$diffYears years" else "$diffYears years $remainingMonths months"
}
