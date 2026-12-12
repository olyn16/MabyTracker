package com.mabytracker.app.reports

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("SELECT * FROM reports_history WHERE motherId = :motherId ORDER BY generationDate DESC")
    fun getReports(motherId: String): Flow<List<ReportEntity>>

    @Query("DELETE FROM reports_history WHERE reportId = :reportId")
    suspend fun deleteReport(reportId: String)

    @Query("DELETE FROM reports_history WHERE motherId = :motherId")
    suspend fun deleteAllReportsForMother(motherId: String)
}