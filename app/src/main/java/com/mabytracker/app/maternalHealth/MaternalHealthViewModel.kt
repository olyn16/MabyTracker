package com.mabytracker.app.maternalHealth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class MaternalHealthViewModel(
    private val repository: MaternalHealthRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaternalHealthUiState())
    val uiState: StateFlow<MaternalHealthUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            repository.getKickRecords(currentUserId).collect { kicks ->
                _uiState.value = _uiState.value.copy(kickRecords = kicks)
            }
        }
        viewModelScope.launch {
            repository.getWellnessRecords(currentUserId).collect { wellness ->
                _uiState.value = _uiState.value.copy(wellnessRecords = wellness, isLoading = false)
            }
        }
    }

    // Requirement FR01-KC: Start kick counting session with a single button[cite: 78]
    fun startKickSession() {
        _uiState.value = _uiState.value.copy(
            isSessionActive = true,
            currentKickCount = 0,
            sessionDurationSeconds = 0L
        )

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000) // Wait 1 second
                _uiState.value = _uiState.value.copy(
                    sessionDurationSeconds = _uiState.value.sessionDurationSeconds + 1
                )
            }
        }
    }

    // Requirement FR02-KC & FR03-KC: Record kicks up to 10 and display total time[cite: 78]
    fun recordKick() {
        if (!_uiState.value.isSessionActive) return

        val newCount = _uiState.value.currentKickCount + 1
        _uiState.value = _uiState.value.copy(currentKickCount = newCount)

        if (newCount >= 10) {
            stopAndSaveKickSession()
        }
    }

    fun stopAndSaveKickSession() {
        timerJob?.cancel()
        val duration = _uiState.value.sessionDurationSeconds
        val totalKicks = _uiState.value.currentKickCount

        _uiState.value = _uiState.value.copy(
            isSessionActive = false,
            currentKickCount = 0,
            sessionDurationSeconds = 0L
        )

        viewModelScope.launch {
            val newRecord = KickRecordEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                startTime = System.currentTimeMillis() - (duration * 1000),
                durationSeconds = duration,
                totalKicks = totalKicks
            )
            repository.saveKickRecord(newRecord)
        }
    }

    fun saveWellnessEntry(symptoms: String, notes: String) {
        viewModelScope.launch {
            val newEntry = WellnessRecordEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                date = System.currentTimeMillis(),
                symptoms = symptoms,
                extraNotes = notes.ifBlank { null }
            )
            repository.saveWellnessRecord(newEntry)
        }
    }

    fun deleteKickRecord(id: String) = viewModelScope.launch { repository.deleteKickRecord(id) }
    fun deleteWellnessRecord(id: String) = viewModelScope.launch { repository.deleteWellnessRecord(id) }
}

data class MaternalHealthUiState(
    val isLoading: Boolean = true,
    val kickRecords: List<KickRecordEntity> = emptyList(),
    val wellnessRecords: List<WellnessRecordEntity> = emptyList(),
    val isSessionActive: Boolean = false,
    val currentKickCount: Int = 0,
    val sessionDurationSeconds: Long = 0L
)