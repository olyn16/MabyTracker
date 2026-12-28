package com.mabytracker.app.infantDevelopment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserSessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class InfantDevelopmentViewModel(
    private val repository: InfantDevelopmentRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(InfantDevelopmentUiState())
    val uiState: StateFlow<InfantDevelopmentUiState> = _uiState.asStateFlow()

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getGrowthRecords(userId)
            }.collect { growth ->
                _uiState.value = _uiState.value.copy(growthRecords = growth)
            }
        }
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getVaccinationRecords(userId)
            }.collect { vaccines ->
                _uiState.value = _uiState.value.copy(vaccinationRecords = vaccines, isLoading = false)
            }
        }
    }

    fun addGrowthRecord(weight: String, height: String, head: String) {
        val userId = currentUserId
        if (userId.isBlank()) return
        val parsedWeight = weight.trim().takeIf { it.isNotEmpty() }?.toFloatOrNull()
        val parsedHeight = height.trim().takeIf { it.isNotEmpty() }?.toFloatOrNull()
        val parsedHead = head.trim().takeIf { it.isNotEmpty() }?.toFloatOrNull()
        if (parsedWeight == null && parsedHeight == null && parsedHead == null) return

        viewModelScope.launch {
            val newRecord = GrowthEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = userId,
                date = System.currentTimeMillis(),
                weightKg = parsedWeight,
                heightCm = parsedHeight,
                headCircumferenceCm = parsedHead
            )
            repository.saveGrowthRecord(newRecord)
        }
    }

    fun addVaccination(name: String, dateMillis: Long, notes: String) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newVaccine = VaccinationEntity(
                recordId = UUID.randomUUID().toString(),
                motherId = userId,
                vaccineName = name.trim(),
                dateGiven = dateMillis,
                reactionNotes = notes.trim().ifBlank { null }
            )
            repository.saveVaccinationRecord(newVaccine)
        }
    }

    fun updateVaccination(record: VaccinationEntity, name: String, dateMillis: Long, notes: String) {
        viewModelScope.launch {
            val updatedVaccine = record.copy(
                vaccineName = name.trim(),
                dateGiven = dateMillis,
                reactionNotes = notes.trim().ifBlank { null }
            )
            repository.saveVaccinationRecord(updatedVaccine)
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