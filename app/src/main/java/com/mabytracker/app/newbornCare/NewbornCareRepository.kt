package com.mabytracker.app.newbornCare

import kotlinx.coroutines.flow.Flow

class NewbornCareRepository(private val dao: NewbornCareDao) {

    fun getRecords(motherId: String): Flow<List<NewbornCareEntity>> {
        return dao.getCareRecords(motherId)
    }

    suspend fun saveRecord(record: NewbornCareEntity) {
        dao.insertRecord(record)
    }

    suspend fun deleteRecord(recordId: String) {
        dao.deleteRecord(recordId)
    }
}