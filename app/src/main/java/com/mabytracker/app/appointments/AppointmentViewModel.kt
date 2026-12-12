package com.mabytracker.app.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class AppointmentViewModel(
    private val repository: AppointmentRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()

    init {
        loadAppointments()
    }

    private fun loadAppointments() {
        viewModelScope.launch {
            repository.getAppointments(currentUserId).collect { appointmentList ->
                _uiState.value = AppointmentUiState(
                    isLoading = false,
                    appointments = appointmentList
                )
            }
        }
    }

    fun scheduleAppointment(clinicName: String, date: Long, time: String, notes: String) {
        viewModelScope.launch {
            val newAppointment = AppointmentEntity(
                appointmentId = UUID.randomUUID().toString(),
                motherId = currentUserId,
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
        viewModelScope.launch {
            val updated = AppointmentEntity(
                appointmentId = appointmentId,
                motherId = currentUserId,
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