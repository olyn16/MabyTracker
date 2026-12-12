package com.mabytracker.app.infantDevelopment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class InfantDevelopmentViewModel(
    private val repository: InfantDevelopmentRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(InfantDevelopmentUiState())
    val uiState: StateFlow<InfantDevelopmentUiState> = _uiState.asStateFlow()

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            repository.getGrowthRecords(currentUserId).collect { growth ->
                _uiState.value = _uiState.value.copy(growthRecords = growth)
            }
        }
        viewModelScope.launch {
            repository.getVaccinationRecords(currentUserId).collect { vaccines ->
                _uiState.value = _uiState.value.copy(vaccinationRecords = vaccines, isLoading = false)
            }
        }
    }

    fun addGrowthRecord(weight: String, height: String, head: String) {
        viewModelScope.launch {
            val newRecord = GrowthEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                date = System.currentTimeMillis(),
                weightKg = weight.toFloatOrNull(),
                heightCm = height.toFloatOrNull(),
                headCircumferenceCm = head.toFloatOrNull()
            )
            repository.saveGrowthRecord(newRecord)
        }
    }

    fun addVaccination(name: String, dateMillis: Long, notes: String) {
        viewModelScope.launch {
            val newVaccine = VaccinationEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                vaccineName = name,
                dateGiven = dateMillis,
                reactionNotes = notes.ifBlank { null }
            )
            repository.saveVaccinationRecord(newVaccine)
        }
    }

    fun deleteGrowth(id: String) = viewModelScope.launch { repository.deleteGrowthRecord(id) }
    fun deleteVaccine(id: String) = viewModelScope.launch { repository.deleteVaccinationRecord(id) }
}

data class InfantDevelopmentUiState(
    val isLoading: Boolean = true,
    val growthRecords: List<GrowthEntity> = emptyList(),
    val vaccinationRecords: List<VaccinationEntity> = emptyList()
)