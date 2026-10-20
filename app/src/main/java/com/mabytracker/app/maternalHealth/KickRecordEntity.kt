package com.mabytracker.app.maternalHealth

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "kick_records")
data class KickRecordEntity(
    @PrimaryKey
    val recordId: String,
    val motherId: String,
    val startTime: Long,
    val durationSeconds: Long,
    val totalKicks: Int // Requirement FR02-KC: Track total kicks up to 10
)