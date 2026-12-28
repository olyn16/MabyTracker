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
import com.mabytracker.app.ui.isDateInFuture
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BabyDetailScreen(viewModel: ProfileViewModel, babyId: String?, onNavigateBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var babyName by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var birthWeight by remember { mutableStateOf("") }
    var birthLength by remember { mutableStateOf("") }
    var birthHeadCircumference by remember { mutableStateOf("") }
    var babyBloodType by remember { mutableStateOf("") }
    var profileImageUri by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }

    val genderOptions = listOf("Male", "Female")
    val bloodOptions = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown")

    LaunchedEffect(babyId, uiState.babyEntities) {
        if (babyId != null) {
            uiState.babyEntities.find { it.babyId == babyId }?.let { baby ->
                babyName = baby.name
                dateOfBirth = baby.dateOfBirth?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: ""
                gender = baby.gender ?: ""
                birthWeight = baby.birthWeightKg?.toString() ?: ""
                birthLength = baby.birthLengthCm?.toString() ?: ""
                birthHeadCircumference = baby.birthHeadCircumferenceCm?.toString() ?: ""
                babyBloodType = baby.bloodType ?: ""
                profileImageUri = baby.profileImageUri
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(if (babyId == null) "Baby Profile" else "Baby Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        ProfileAvatarPicker(
            imageUri = profileImageUri,
            onImageSelected = { profileImageUri = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = babyName,
                onValueChange = { babyName = it },
                label = { Text("Baby Name") },
                placeholder = { Text("e.g. Baby Adam") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MabyDatePickerField(
                    label = "Date of Birth",
                    selectedDate = dateOfBirth,
                    onDateSelected = {
                        dateOfBirth = it
                        errorMessage = null
                    },
                    modifier = Modifier.weight(1f),
                    allowFutureDates = false
                )
                MabyDropdownField(label = "Gender", options = genderOptions, selectedValue = gender, onValueChange = { gender = it }, modifier = Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = birthWeight,
                    onValueChange = { birthWeight = it },
                    label = { Text("Birth Weight (kg)") },
                    placeholder = { Text("e.g. 3.2") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = birthLength,
                    onValueChange = { birthLength = it },
                    label = { Text("Birth Length (cm)") },
                    placeholder = { Text("e.g. 50") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = birthHeadCircumference,
                    onValueChange = { birthHeadCircumference = it },
                    label = { Text("Head Circ. (cm)") },
                    placeholder = { Text("e.g. 34") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                MabyDropdownField(label = "Blood Type", options = bloodOptions, selectedValue = babyBloodType, onValueChange = { babyBloodType = it }, modifier = Modifier.weight(1f))
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    val parsedDob = try { formatter.parse(dateOfBirth)?.time } catch (_: Exception) { null }
                    if (parsedDob == null) {
                        errorMessage = "Please select a valid Date of Birth."
                        return@Button
                    }
                    if (isDateInFuture(parsedDob)) {
                        errorMessage = "Date of Birth cannot be in the future."
                        return@Button
                    }
                    errorMessage = null

                    val weightVal = birthWeight.toFloatOrNull()
                    val lengthVal = birthLength.toFloatOrNull()
                    val headVal = birthHeadCircumference.toFloatOrNull()

                    viewModel.saveOrUpdateBabyProfile(
                        babyId = babyId,
                        name = babyName,
                        gender = gender,
                        dob = parsedDob,
                        weight = weightVal,
                        length = lengthVal,
                        headCircumference = headVal,
                        bloodType = babyBloodType,
                        profileImageUri = profileImageUri
                    )
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = babyName.isNotBlank() && dateOfBirth.isNotBlank() && gender.isNotBlank()
            ) {
                Text("Save Profile")
            }

            if (babyId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Baby Profile")
                }
            }
        }
    }

    if (showDeleteDialog && babyId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Baby Profile") },
            text = { Text("Are you sure you want to delete this baby profile? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteBaby(babyId) {
                            onNavigateBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
