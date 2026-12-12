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
    val activityType: String,
    val startTime: Long,
    val endTime: Long?,
    val activityDetails: String
)