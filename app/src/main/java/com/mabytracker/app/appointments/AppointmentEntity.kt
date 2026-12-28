package com.mabytracker.app.appointments

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val appointmentId: String,
    val motherId: String,
    val clinicName: String,
    val appointmentDate: Long,
    val appointmentTime: String,
    val notes: String?,
    val isCompleted: Boolean = false
)