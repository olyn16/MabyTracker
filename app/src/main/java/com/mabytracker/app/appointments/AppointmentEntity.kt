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
    val appointmentDate: Long,
    val appointmentTime: String,
    val notes: String?,
    val isCompleted: Boolean = false
)