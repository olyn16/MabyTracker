package com.mabytracker.app.infantDevelopment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vaccination_records")
data class VaccinationEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val vaccineName: String,
    val dateGiven: Long,
    val reactionNotes: String?
)