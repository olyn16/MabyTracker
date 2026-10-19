package com.mabytracker.app.consultation

import kotlinx.coroutines.flow.Flow

class ConsultationRepository(private val consultationDao: ConsultationDao) {

    // Real-time stream of questions and notes
    fun getNotes(motherId: String): Flow<List<ConsultationEntity>> {
        return consultationDao.getNotesForMother(motherId)
    }

    // This handles both adding new questions and updating them with doctor answers
    suspend fun addOrUpdateNote(note: ConsultationEntity) {
        consultationDao.insertNote(note)
    }

    suspend fun deleteNote(noteId: String) {
        consultationDao.deleteNote(noteId)
    }
}