package com.mabytracker.app.appointments

import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val appointmentDao: AppointmentDao) {

    // Passing the Flow directly to the ViewModel for real-time UI updates
    fun getAppointments(motherId: String): Flow<List<AppointmentEntity>> {
        return appointmentDao.getAppointmentsForMother(motherId)
    }

    suspend fun addAppointment(appointment: AppointmentEntity) {
        appointmentDao.insertAppointment(appointment)
    }

    suspend fun deleteAppointment(appointmentId: String) {
        appointmentDao.deleteAppointment(appointmentId)
    }
}