package com.mabytracker.app.medicationContraction

import kotlinx.coroutines.flow.Flow

class MedicationContractionRepository(private val dao: MedicationContractionDao) {

    fun getContractions(motherId: String): Flow<List<ContractionEntity>> = dao.getContractions(motherId)
    fun getMedications(motherId: String): Flow<List<MedicationEntity>> = dao.getMedications(motherId)

    suspend fun saveContraction(contraction: ContractionEntity) = dao.insertContraction(contraction)
    suspend fun saveMedication(medication: MedicationEntity) = dao.insertMedication(medication)

    suspend fun deleteContraction(recordId: String) = dao.deleteContraction(recordId)
    suspend fun deleteMedication(medicationId: String) = dao.deleteMedication(medicationId)
}