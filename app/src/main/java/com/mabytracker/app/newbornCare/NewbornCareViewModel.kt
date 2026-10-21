package com.mabytracker.app.newbornCare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class NewbornCareViewModel(
    private val repository: NewbornCareRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewbornCareUiState())
    val uiState: StateFlow<NewbornCareUiState> = _uiState.asStateFlow()

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            // Collecting the Flow gives us the real-time daily summary requirement (FR04-NC)[cite: 79]
            repository.getRecords(currentUserId).collect { records ->
                _uiState.value = NewbornCareUiState(
                    isLoading = false,
                    records = records
                )
            }
        }
    }

    fun logActivity(activityType: String, details: String) {
        viewModelScope.launch {
            val newRecord = NewbornCareEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                activityType = activityType,
                startTime = System.currentTimeMillis(), // Logs the exact moment the button is pressed
                endTime = null,
                activityDetails = details
            )
            repository.saveRecord(newRecord)
        }
    }

    fun deleteRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteRecord(recordId)
        }
    }
}

data class NewbornCareUiState(
    val isLoading: Boolean = true,
    val records: List<NewbornCareEntity> = emptyList()
)