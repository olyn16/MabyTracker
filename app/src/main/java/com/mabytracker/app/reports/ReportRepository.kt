package com.mabytracker.app.reports

import kotlinx.coroutines.flow.Flow

class ReportRepository(private val dao: ReportDao) {
    fun getReportsHistory(motherId: String): Flow<List<ReportEntity>> = dao.getReports(motherId)
    suspend fun saveReportMetadata(report: ReportEntity) = dao.insertReport(report)
    suspend fun deleteReportMetadata(reportId: String) = dao.deleteReport(reportId)
}