package com.mabytracker.app.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.ui.MabyDatePickerField
import com.mabytracker.app.ui.MabyDropdownField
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
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(if (babyId == null) "Register New Baby" else "Baby Health Record", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        OutlinedTextField(value = babyName, onValueChange = { babyName = it }, label = { Text("Baby Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MabyDatePickerField(label = "Date of Birth", selectedDate = dateOfBirth, onDateSelected = { dateOfBirth = it }, modifier = Modifier.weight(1f))
            MabyDropdownField(label = "Gender", options = genderOptions, selectedValue = gender, onValueChange = { gender = it }, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = birthWeight, onValueChange = { birthWeight = it }, label = { Text("Birth Weight (kg)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(value = birthLength, onValueChange = { birthLength = it }, label = { Text("Birth Length (cm)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = birthHeadCircumference, onValueChange = { birthHeadCircumference = it }, label = { Text("Head Circ. (cm)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            MabyDropdownField(label = "Blood Type", options = bloodOptions, selectedValue = babyBloodType, onValueChange = { babyBloodType = it }, modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val parsedDob = try { formatter.parse(dateOfBirth)?.time } catch (_: Exception) { System.currentTimeMillis() } ?: System.currentTimeMillis()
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
                    bloodType = babyBloodType
                )
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = babyName.isNotBlank() && dateOfBirth.isNotBlank() && gender.isNotBlank()
        ) {
            Text("Save Record")
        }
    }
}
