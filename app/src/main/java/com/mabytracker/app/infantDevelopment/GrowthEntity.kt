package com.mabytracker.app.infantDevelopment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "growth_records")
data class GrowthEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val date: Long,
    val weightKg: Float?,
    val heightCm: Float?,
    val headCircumferenceCm: Float?
)