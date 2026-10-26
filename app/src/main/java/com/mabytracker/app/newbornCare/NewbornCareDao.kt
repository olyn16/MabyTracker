package com.mabytracker.app.newbornCare

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NewbornCareDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: NewbornCareEntity)

    // Sort by descending time to build the timeline view requirement (FR04-NC)[cite: 79]
    @Query("SELECT * FROM newborn_care_records WHERE motherId = :motherId ORDER BY startTime DESC")
    fun getCareRecords(motherId: String): Flow<List<NewbornCareEntity>>

    @Query("DELETE FROM newborn_care_records WHERE recordId = :recordId")
    suspend fun deleteRecord(recordId: String)

    @Query("DELETE FROM newborn_care_records WHERE motherId = :motherId")
    suspend fun deleteAllCareRecordsForMother(motherId: String)
}