package com.mabytracker.app.maternalHealth

import kotlinx.coroutines.flow.Flow

class MaternalHealthRepository(private val dao: MaternalHealthDao) {

    fun getKickRecords(motherId: String): Flow<List<KickRecordEntity>> = dao.getKickRecords(motherId)
    fun getWellnessRecords(motherId: String): Flow<List<WellnessRecordEntity>> = dao.getWellnessRecords(motherId)

    suspend fun saveKickRecord(record: KickRecordEntity) = dao.insertKickRecord(record)
    suspend fun saveWellnessRecord(record: WellnessRecordEntity) = dao.insertWellnessRecord(record)

    suspend fun deleteKickRecord(recordId: String) = dao.deleteKickRecord(recordId)
    suspend fun deleteWellnessRecord(recordId: String) = dao.deleteWellnessRecord(recordId)
}