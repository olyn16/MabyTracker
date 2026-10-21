package com.mabytracker.app.medicationContraction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MedicationContractionViewModel(
    private val repository: MedicationContractionRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationContractionUiState())
    val uiState: StateFlow<MedicationContractionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var lastContractionStartTime: Long? = null

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getContractions(currentUserId).collect { contractions ->
                // Keep track of the most recent contraction to calculate the "frequency/interval" gap
                lastContractionStartTime = contractions.firstOrNull()?.startTime
                _uiState.value = _uiState.value.copy(contractions = contractions)
            }
        }
        viewModelScope.launch {
            repository.getMedications(currentUserId).collect { medications ->
                _uiState.value = _uiState.value.copy(medications = medications, isLoading = false)
            }
        }
    }

    // --- CONTRACTION TIMER LOGIC ---
    fun toggleContractionTimer() {
        if (_uiState.value.isTimerRunning) {
            stopAndSaveContraction()
        } else {
            startContraction()
        }
    }

    private fun startContraction() {
        _uiState.value = _uiState.value.copy(isTimerRunning = true, currentTimerSeconds = 0L)

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    currentTimerSeconds = _uiState.value.currentTimerSeconds + 1
                )
            }
        }
    }

    private fun stopAndSaveContraction() {
        timerJob?.cancel()
        val duration = _uiState.value.currentTimerSeconds
        val startTime = System.currentTimeMillis() - (duration * 1000)

        // Calculate interval (gap) if there was a previous contraction
        val interval = lastContractionStartTime?.let { previousStart ->
            (startTime - previousStart) / 1000 // interval in seconds
        }

        _uiState.value = _uiState.value.copy(isTimerRunning = false, currentTimerSeconds = 0L)

        viewModelScope.launch {
            val newContraction = ContractionEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                startTime = startTime,
                durationSeconds = duration,
                intervalSeconds = interval
            )
            repository.saveContraction(newContraction)
        }
    }

    // --- MEDICATION LOGIC ---
    fun addMedication(name: String, dosage: String, timeOfDay: String) {
        viewModelScope.launch {
            val newMed = MedicationEntity(
                medicationId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                name = name,
                dosage = dosage,
                timeOfDay = timeOfDay,
                isTaken = false
            )
            repository.saveMedication(newMed)
        }
    }

    fun toggleMedicationTaken(medication: MedicationEntity) {
        viewModelScope.launch {
            val updatedMed = medication.copy(isTaken = !medication.isTaken)
            repository.saveMedication(updatedMed)
        }
    }

    fun deleteContraction(id: String) = viewModelScope.launch { repository.deleteContraction(id) }
    fun deleteMedication(id: String) = viewModelScope.launch { repository.deleteMedication(id) }
}

data class MedicationContractionUiState(
    val isLoading: Boolean = true,
    val contractions: List<ContractionEntity> = emptyList(),
    val medications: List<MedicationEntity> = emptyList(),
    val isTimerRunning: Boolean = false,
    val currentTimerSeconds: Long = 0L
)