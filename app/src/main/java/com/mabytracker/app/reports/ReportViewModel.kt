package com.mabytracker.app.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.infantDevelopment.InfantDevelopmentRepository
import com.mabytracker.app.maternalHealth.MaternalHealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

class ReportViewModel(
    private val reportRepository: ReportRepository,
    private val maternalHealthRepo: MaternalHealthRepository,
    private val infantRepo: InfantDevelopmentRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        loadReportHistory()
    }

    private fun loadReportHistory() {
        viewModelScope.launch {
            reportRepository.getReportsHistory(currentUserId).collect { reports ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    reportsHistory = reports
                )
            }
        }
    }

    // Gathers data and returns it to the UI so the PDF generator can draw it
    fun fetchReportDataAndSave(
        startDate: Long,
        endDate: Long,
        fileName: String,
        onDataReady: (String) -> Unit // Callback to pass the formatted text to the PDF builder
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGenerating = true)

            // 1. Fetch the raw data from other modules
            val kicks = maternalHealthRepo.getKickRecords(currentUserId).firstOrNull() ?: emptyList()
            val growth = infantRepo.getGrowthRecords(currentUserId).firstOrNull() ?: emptyList()

            // Filter data by the selected date range
            val filteredKicks = kicks.filter { it.startTime in startDate..endDate }
            val filteredGrowth = growth.filter { it.date in startDate..endDate }

            // 2. Format a summary string (This is what will be written to the PDF)
            val summaryText = """
                MabyTracker Clinic Summary
                
                Maternal Health (Kicks): ${filteredKicks.size} sessions recorded.
                Infant Growth: ${filteredGrowth.size} measurements recorded.
                Latest Weight: ${filteredGrowth.lastOrNull()?.weightKg ?: "N/A"} kg
            """.trimIndent()

            // 3. Save the report metadata to Room Database
            val newReport = ReportEntity(
                reportId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                fileName = fileName,
                generationDate = System.currentTimeMillis(),
                dateRangeStart = startDate,
                dateRangeEnd = endDate
            )
            reportRepository.saveReportMetadata(newReport)

            _uiState.value = _uiState.value.copy(isGenerating = false)

            // Trigger the UI to draw the actual PDF file
            onDataReady(summaryText)
        }
    }

    fun deleteReport(reportId: String) = viewModelScope.launch { reportRepository.deleteReportMetadata(reportId) }
}

data class ReportUiState(
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val reportsHistory: List<ReportEntity> = emptyList()
)