package com.mabytracker.app.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.ui.MabyDatePickerField
import com.mabytracker.app.ui.MabyDropdownField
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Mother Detail", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            value = icNumber,
            onValueChange = { if (it.length <= 12 && it.all { char -> char.isDigit() }) icNumber = it },
            label = { Text("IC Number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MabyDatePickerField(label = "Last Period (LMP)", selectedDate = lnmp, onDateSelected = { lnmp = it }, modifier = Modifier.weight(1f))
            MabyDatePickerField(label = "Due Date (EDD)", selectedDate = edd, onDateSelected = { edd = it }, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MabyDropdownField(label = "Pregnancy Count", options = pregnancyCountOptions, selectedValue = pregnancyCount, onValueChange = { pregnancyCount = it }, modifier = Modifier.weight(1f))
            MabyDropdownField(label = "Previous Births", options = previousBirtOptions, selectedValue = previousBirth, onValueChange = { previousBirth = it }, modifier = Modifier.weight(1f))
        }

        MabyDropdownField(label = "Blood Type", options = bloodOptions, selectedValue = bloodGroup, onValueChange = { bloodGroup = it }, modifier = Modifier.fillMaxWidth())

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
                if (icNumber.length != 12) {
                    errorMessage = "IC Number must be exactly 12 digits."
                    return@Button
                }
                errorMessage = null

                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val parsedLnmp = try { formatter.parse(lnmp)?.time } catch (e: Exception) { null }
                val parsedEdd = try { formatter.parse(edd)?.time } catch (e: Exception) { null }

                viewModel.updateMotherProfile(
                    name = name,
                    icNumber = icNumber,
                    lnmpMillis = parsedLnmp,
                    eddMillis = parsedEdd,
                    pregnancyCount = pregnancyCount,
                    previousBirth = previousBirth,
                    bloodType = bloodGroup
                )
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Save Record")
        }
    }
}

