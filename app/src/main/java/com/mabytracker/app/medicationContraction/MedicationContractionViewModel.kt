package com.mabytracker.app.medicationContraction

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserSessionManager
import com.mabytracker.app.notifications.NotificationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class MedicationContractionViewModel(
    private val repository: MedicationContractionRepository,
    private val sessionManager: UserSessionManager,
    private val appContext: Context
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(MedicationContractionUiState())
    val uiState: StateFlow<MedicationContractionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var lastContractionStartTime: Long? = null

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                timerJob?.cancel()
                lastContractionStartTime = null
                _uiState.value = _uiState.value.copy(
                    isTimerRunning = false,
                    currentTimerSeconds = 0L
                )
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getContractions(userId)
            }.collect { contractions ->
                val todaysLatest = contractions.firstOrNull { isToday(it.startTime) }
                lastContractionStartTime = todaysLatest?.startTime
                _uiState.value = _uiState.value.copy(contractions = contractions)
            }
        }
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getMedications(userId)
            }.collect { medications ->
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

        // Calculate interval (gap) only if there was a previous contraction earlier today
        val interval = lastContractionStartTime
            ?.takeIf { isToday(it) }
            ?.let { previousStart ->
                ((startTime - previousStart) / 1000).coerceAtLeast(0L)
            }

        _uiState.value = _uiState.value.copy(isTimerRunning = false, currentTimerSeconds = 0L)

        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newContraction = ContractionEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = userId,
                startTime = startTime,
                durationSeconds = duration,
                intervalSeconds = interval
            )
            repository.saveContraction(newContraction)
        }
    }

    // --- MEDICATION LOGIC ---
    fun addMedication(name: String, dosage: String, timeOfDay: String) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newMed = MedicationEntity(
                medicationId = UUID.randomUUID().toString(),
                motherId = userId,
                name = name.trim(),
                dosage = dosage.trim(),
                timeOfDay = timeOfDay.trim(),
                isTaken = false
            )
            repository.saveMedication(newMed)
            NotificationHelper.scheduleMedicationReminder(
                context = appContext,
                medicationId = newMed.medicationId,
                name = newMed.name,
                dosage = newMed.dosage,
                timeOfDay = newMed.timeOfDay
            )
        }
    }

    fun toggleMedicationTaken(medication: MedicationEntity) {
        viewModelScope.launch {
            val updatedMed = medication.copy(isTaken = !medication.isTaken)
            repository.saveMedication(updatedMed)
        }
    }

    fun deleteContraction(id: String) = viewModelScope.launch { repository.deleteContraction(id) }

    fun deleteMedication(id: String) = viewModelScope.launch {
        repository.deleteMedication(id)
        NotificationHelper.cancelMedicationReminder(appContext, id)
    }

    private fun isToday(timestampMillis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }
}

data class MedicationContractionUiState(
    val isLoading: Boolean = true,
    val contractions: List<ContractionEntity> = emptyList(),
    val medications: List<MedicationEntity> = emptyList(),
    val isTimerRunning: Boolean = false,
    val currentTimerSeconds: Long = 0L
)