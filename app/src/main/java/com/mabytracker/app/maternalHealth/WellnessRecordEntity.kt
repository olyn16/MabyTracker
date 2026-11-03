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
    val symptoms: String,
    val extraNotes: String?,
    val systolicBp: Int? = null,
    val diastolicBp: Int? = null,
    val weightKg: Float? = null,
    val bmi: Float? = null
)