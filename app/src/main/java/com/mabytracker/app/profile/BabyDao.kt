package com.mabytracker.app.profile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaby(baby: BabyEntity)

    // Using 'Flow' here instead of 'suspend' is a massive upgrade.
    // It means the database will automatically push updates to the UI in real-time if a baby profile changes.
    @Query("SELECT * FROM baby_profiles WHERE motherId = :motherId")
    fun getBabiesForMother(motherId: String): Flow<List<BabyEntity>>

    @Query("DELETE FROM baby_profiles WHERE babyId = :babyId")
    suspend fun deleteBaby(babyId: String)

    @Query("DELETE FROM baby_profiles WHERE motherId = :motherId")
    suspend fun deleteAllBabiesForMother(motherId: String)
}