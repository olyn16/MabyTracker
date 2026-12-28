package com.mabytracker.app.medicationContraction

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationContractionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContraction(contraction: ContractionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(medication: MedicationEntity)

    @Query("SELECT * FROM contraction_records WHERE motherId = :motherId ORDER BY startTime DESC")
    fun getContractions(motherId: String): Flow<List<ContractionEntity>>

    @Query("SELECT * FROM medication_records WHERE motherId = :motherId ORDER BY timeOfDay ASC")
    fun getMedications(motherId: String): Flow<List<MedicationEntity>>

    @Query("UPDATE medication_records SET isTaken = 1 WHERE medicationId = :medicationId")
    suspend fun markMedicationTaken(medicationId: String)

    @Query("DELETE FROM contraction_records WHERE recordId = :recordId")
    suspend fun deleteContraction(recordId: String)

    @Query("DELETE FROM medication_records WHERE medicationId = :medicationId")
    suspend fun deleteMedication(medicationId: String)

    @Query("DELETE FROM contraction_records WHERE motherId = :motherId")
    suspend fun deleteAllContractionsForMother(motherId: String)

    @Query("DELETE FROM medication_records WHERE motherId = :motherId")
    suspend fun deleteAllMedicationsForMother(motherId: String)
}