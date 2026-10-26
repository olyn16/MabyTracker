package com.mabytracker.app.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MotherDetailScreen(viewModel: ProfileViewModel, onNavigateBack: () -> Unit) {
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

    LaunchedEffect(uiState.mother) {
        uiState.mother?.let { mother ->
            name = mother.fullName
            icNumber = mother.icNumber ?: ""
            lnmp = mother.lnmp?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: ""
            edd = mother.expectedDueDate?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: ""
            pregnancyCount = mother.pregnancyCount ?: ""
            previousBirth = mother.previousBirth ?: ""
            bloodGroup = mother.bloodType ?: ""
            heightCm = mother.heightCm?.toString() ?: ""
            allergies = mother.allergies ?: ""
            emergencyContactName = mother.emergencyContactName ?: ""
            emergencyContactPhone = mother.emergencyContactPhone ?: ""
            profileImageUri = mother.profileImageUri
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

        // Profile Avatar Picker (CRUD Image from Gallery)
        ProfileAvatarPicker(
            imageUri = profileImageUri,
            onImageSelected = { profileImageUri = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(
                value = icNumber,
                onValueChange = { if (it.length <= 12 && it.all { char -> char.isDigit() }) icNumber = it },
                label = { Text("IC Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MabyDatePickerField(label = "Last Period (LMP)", selectedDate = lnmp, onDateSelected = { lnmp = it }, modifier = Modifier.weight(1f))
                MabyDatePickerField(label = "Due Date (EDD)", selectedDate = edd, onDateSelected = { edd = it }, modifier = Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MabyDropdownField(label = "Pregnancy Count", options = pregnancyCountOptions, selectedValue = pregnancyCount, onValueChange = { pregnancyCount = it }, modifier = Modifier.weight(1f))
                MabyDropdownField(label = "Previous Births", options = previousBirtOptions, selectedValue = previousBirth, onValueChange = { previousBirth = it }, modifier = Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MabyDropdownField(label = "Blood Type", options = bloodOptions, selectedValue = bloodGroup, onValueChange = { bloodGroup = it }, modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = heightCm,
                    onValueChange = { heightCm = it },
                    label = { Text("Height (cm)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies (e.g., Penicillin, Seafood)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = emergencyContactName,
                    onValueChange = { emergencyContactName = it },
                    label = { Text("Emergency Contact Name") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = emergencyContactPhone,
                    onValueChange = { emergencyContactPhone = it },
                    label = { Text("Emergency Phone Number") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (icNumber.isNotBlank() && icNumber.length != 12) {
                        errorMessage = "IC Number must be exactly 12 digits."
                        return@Button
                    }
                    errorMessage = null

                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val parsedLnmp = try { formatter.parse(lnmp)?.time } catch (e: Exception) { null }
                    val parsedEdd = try { formatter.parse(edd)?.time } catch (e: Exception) { null }
                    val parsedHeight = heightCm.toFloatOrNull()

                    viewModel.updateMotherProfile(
                        name = name,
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
                        profileImageUri = profileImageUri
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Profile")
            }
        }
    }
}
