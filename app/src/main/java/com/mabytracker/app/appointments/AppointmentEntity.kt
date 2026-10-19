package com.mabytracker.app.appointments

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val appointmentId: String,
    val motherId: String,
    val clinicName: String,
    val appointmentDate: Long, // Storing dates as Unix timestamps is an industry standard
    val appointmentTime: String, // Keeping time simple as a formatted string (e.g., "14:30") for now
    val notes: String?,
    val isCompleted: Boolean = false
)