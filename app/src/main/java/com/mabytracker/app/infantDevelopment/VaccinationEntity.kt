package com.mabytracker.app.infantDevelopment

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "vaccination_records")
data class VaccinationEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val vaccineName: String,
    val dateGiven: Long,
    val reactionNotes: String? // Capturing post-vaccination reaction notes (FR02-IH)[cite: 78]
)