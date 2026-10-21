package com.mabytracker.app.medicationContraction

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "contraction_records")
data class ContractionEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val startTime: Long,
    val durationSeconds: Long,
    val intervalSeconds: Long? // The gap since the last contraction
)