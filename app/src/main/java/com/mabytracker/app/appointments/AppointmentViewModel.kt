package com.mabytracker.app.appointments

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
class AppointmentViewModel(
    private val repository: AppointmentRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    init {
        loadAppointments()
    }

    private fun loadAppointments() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getAppointments(userId)
            }.collect { appointmentList ->
                _uiState.value = AppointmentUiState(
                    isLoading = false,
                    appointments = appointmentList
                )
            }
        }
    }

    fun scheduleAppointment(clinicName: String, date: Long, time: String, notes: String) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newAppointment = AppointmentEntity(
                appointmentId = UUID.randomUUID().toString(),
                motherId = userId,
                clinicName = clinicName,
                appointmentDate = date,
                appointmentTime = time,
                notes = notes,
                isCompleted = false
            )
            repository.addAppointment(newAppointment)
        }
    }

    fun updateAppointment(
        appointmentId: String,
        clinicName: String,
        date: Long,
        time: String,
        notes: String,
        isCompleted: Boolean = false
    ) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val updated = AppointmentEntity(
                appointmentId = appointmentId,
                motherId = userId,
                clinicName = clinicName,
                appointmentDate = date,
                appointmentTime = time,
                notes = notes,
                isCompleted = isCompleted
            )
            repository.addAppointment(updated)
        }
    }

    fun markAsCompleted(appointment: AppointmentEntity) {
        viewModelScope.launch {
            // Copy the existing appointment but flip the completed status
            val updatedAppointment = appointment.copy(isCompleted = true)
            repository.addAppointment(updatedAppointment) // REPLACE strategy handles the update
        }
    }

    fun markAsUpcoming(appointment: AppointmentEntity) {
        viewModelScope.launch {
            val updatedAppointment = appointment.copy(isCompleted = false)
            repository.addAppointment(updatedAppointment)
        }
    }

    fun deleteAppointment(appointmentId: String) {
        viewModelScope.launch {
            repository.deleteAppointment(appointmentId)
        }
    }
}

// State Holder for the UI
data class AppointmentUiState(
    val isLoading: Boolean = true,
    val appointments: List<AppointmentEntity> = emptyList()
)