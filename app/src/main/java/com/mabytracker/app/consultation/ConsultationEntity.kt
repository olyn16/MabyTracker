package com.mabytracker.app.consultation

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.mabytracker.app.auth.UserEntity

@Entity(tableName = "consultation_notes")
data class ConsultationEntity(
    @PrimaryKey
    val noteId: String,
    val motherId: String,
    val question: String,
    val answer: String?,
    val extraNotes: String?,
    val timestamp: Long,
    val type: String = "QUESTION",
    val title: String? = null
)