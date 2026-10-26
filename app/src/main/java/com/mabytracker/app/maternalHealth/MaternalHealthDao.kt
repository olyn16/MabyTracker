package com.mabytracker.app.maternalHealth

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MaternalHealthDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKickRecord(record: KickRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWellnessRecord(record: WellnessRecordEntity)

    // Requirement FR05-KC: View history of kick counts and wellness entries[cite: 78]
    @Query("SELECT * FROM kick_records WHERE motherId = :motherId ORDER BY startTime DESC")
    fun getKickRecords(motherId: String): Flow<List<KickRecordEntity>>

    @Query("SELECT * FROM wellness_records WHERE motherId = :motherId ORDER BY date DESC")
    fun getWellnessRecords(motherId: String): Flow<List<WellnessRecordEntity>>

    // Requirement FR06-KC: Allow users to delete entries[cite: 78]
    @Query("DELETE FROM kick_records WHERE recordId = :recordId")
    suspend fun deleteKickRecord(recordId: String)

    @Query("DELETE FROM wellness_records WHERE recordId = :recordId")
    suspend fun deleteWellnessRecord(recordId: String)

    @Query("DELETE FROM kick_records WHERE motherId = :motherId")
    suspend fun deleteAllKickRecordsForMother(motherId: String)

    @Query("DELETE FROM wellness_records WHERE motherId = :motherId")
    suspend fun deleteAllWellnessRecordsForMother(motherId: String)
}