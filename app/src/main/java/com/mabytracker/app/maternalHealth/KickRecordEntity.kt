package com.mabytracker.app.maternalHealth

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kick_records")
data class KickRecordEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val startTime: Long,
    val durationSeconds: Long,
    val totalKicks: Int
)