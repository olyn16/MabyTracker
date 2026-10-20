package com.mabytracker.app.maternalHealth

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "wellness_records")
data class WellnessRecordEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val date: Long,
    val symptoms: String, // Requirement FR04-KC: Record mood, swelling, headache, etc.[cite: 78]
    val extraNotes: String?
)