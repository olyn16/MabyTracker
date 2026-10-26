package com.mabytracker.app.infantDevelopment

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InfantDevelopmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrowthRecord(record: GrowthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaccinationRecord(record: VaccinationEntity)

    @Query("SELECT * FROM growth_records WHERE motherId = :motherId ORDER BY date ASC")
    fun getGrowthRecords(motherId: String): Flow<List<GrowthEntity>>

    @Query("SELECT * FROM vaccination_records WHERE motherId = :motherId ORDER BY dateGiven DESC")
    fun getVaccinationRecords(motherId: String): Flow<List<VaccinationEntity>>

    // Requirement FR03-IH: Allow deleting growth and vaccination records[cite: 78]
    @Query("DELETE FROM growth_records WHERE recordId = :recordId")
    suspend fun deleteGrowthRecord(recordId: String)

    @Query("DELETE FROM vaccination_records WHERE recordId = :recordId")
    suspend fun deleteVaccinationRecord(recordId: String)

    @Query("DELETE FROM growth_records WHERE motherId = :motherId")
    suspend fun deleteAllGrowthRecordsForMother(motherId: String)

    @Query("DELETE FROM vaccination_records WHERE motherId = :motherId")
    suspend fun deleteAllVaccinationRecordsForMother(motherId: String)
}