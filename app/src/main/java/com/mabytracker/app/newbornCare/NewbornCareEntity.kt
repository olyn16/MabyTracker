package com.mabytracker.app.newbornCare

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "newborn_care_records")
data class NewbornCareEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val activityType: String, // e.g., "FEEDING", "DIAPER", "SLEEP"
    val startTime: Long,
    val endTime: Long?,       // Nullable because diapers don't have an end time
    val activityDetails: String // Stores specific info like "Wet", "Formula - 4oz", etc.[cite: 90]
)