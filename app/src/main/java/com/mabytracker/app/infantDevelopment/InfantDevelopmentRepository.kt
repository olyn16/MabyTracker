package com.mabytracker.app.infantDevelopment

import kotlinx.coroutines.flow.Flow

class InfantDevelopmentRepository(private val dao: InfantDevelopmentDao) {

    fun getGrowthRecords(motherId: String): Flow<List<GrowthEntity>> = dao.getGrowthRecords(motherId)
    fun getVaccinationRecords(motherId: String): Flow<List<VaccinationEntity>> = dao.getVaccinationRecords(motherId)

    suspend fun saveGrowthRecord(record: GrowthEntity) = dao.insertGrowthRecord(record)
    suspend fun saveVaccinationRecord(record: VaccinationEntity) = dao.insertVaccinationRecord(record)

    suspend fun deleteGrowthRecord(recordId: String) = dao.deleteGrowthRecord(recordId)
    suspend fun deleteVaccinationRecord(recordId: String) = dao.deleteVaccinationRecord(recordId)
}