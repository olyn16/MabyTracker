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
    val answer: String?,     // Nullable, because the mother writes the question before getting the answer
    val extraNotes: String?,
    val timestamp: Long      // To sort the history by date
)