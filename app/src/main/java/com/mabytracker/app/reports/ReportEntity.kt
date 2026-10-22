package com.mabytracker.app.reports

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "reports_history")
data class ReportEntity(
    @PrimaryKey val reportId: String,
    val motherId: String,
    val fileName: String,
    val generationDate: Long,
    val dateRangeStart: Long,
    val dateRangeEnd: Long
)