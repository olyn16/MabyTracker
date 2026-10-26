package com.mabytracker.app.consultation

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsultationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ConsultationEntity)

    // Sorting by timestamp DESC so the newest questions appear at the top
    @Query("SELECT * FROM consultation_notes WHERE motherId = :motherId ORDER BY timestamp DESC")
    fun getNotesForMother(motherId: String): Flow<List<ConsultationEntity>>

    @Query("DELETE FROM consultation_notes WHERE noteId = :noteId")
    suspend fun deleteNote(noteId: String)

    @Query("DELETE FROM consultation_notes WHERE motherId = :motherId")
    suspend fun deleteAllNotesForMother(motherId: String)
}