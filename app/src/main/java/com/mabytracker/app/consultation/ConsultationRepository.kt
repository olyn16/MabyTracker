package com.mabytracker.app.consultation

import kotlinx.coroutines.flow.Flow

class ConsultationRepository(private val consultationDao: ConsultationDao) {

    fun getNotes(motherId: String): Flow<List<ConsultationEntity>> {
        return consultationDao.getNotesForMother(motherId)
    }

    suspend fun addOrUpdateNote(note: ConsultationEntity) {
        consultationDao.insertNote(note)
    }

    suspend fun deleteNote(noteId: String) {
        consultationDao.deleteNote(noteId)
    }
}