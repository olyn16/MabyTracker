package com.mabytracker.app.appointments

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    // Sort by date so the upcoming appointments always appear at the top
    @Query("SELECT * FROM appointments WHERE motherId = :motherId ORDER BY appointmentDate ASC")
    fun getAppointmentsForMother(motherId: String): Flow<List<AppointmentEntity>>

    @Query("DELETE FROM appointments WHERE appointmentId = :appointmentId")
    suspend fun deleteAppointment(appointmentId: String)

    @Query("DELETE FROM appointments WHERE motherId = :motherId")
    suspend fun deleteAllAppointmentsForMother(motherId: String)
}