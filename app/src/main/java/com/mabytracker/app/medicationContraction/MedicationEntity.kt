package com.mabytracker.app.medicationContraction

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_records")
data class MedicationEntity(
    @PrimaryKey
    val medicationId: String,
    val motherId: String,
    val name: String,
    val dosage: String,
    val timeOfDay: String,
    val isTaken: Boolean = false // Allows the user to mark a dose as "taken"[cite: 77]
)