package com.mabytracker.app.infantDevelopment

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "growth_records")
data class GrowthEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val date: Long,
    val weightKg: Float?,       // Using Float for precise measurements like 6.4 kg
    val heightCm: Float?,
    val headCircumferenceCm: Float?
)