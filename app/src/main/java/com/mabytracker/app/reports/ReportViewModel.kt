package com.mabytracker.app.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.appointments.AppointmentRepository
import com.mabytracker.app.consultation.ConsultationRepository
import com.mabytracker.app.infantDevelopment.InfantDevelopmentRepository
import com.mabytracker.app.maternalHealth.MaternalHealthRepository
import com.mabytracker.app.medicationContraction.MedicationContractionRepository
import com.mabytracker.app.newbornCare.NewbornCareRepository
import com.mabytracker.app.profile.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ReportViewModel(
    private val reportRepository: ReportRepository,
    private val profileRepo: ProfileRepository,
    private val maternalHealthRepo: MaternalHealthRepository,
    private val infantRepo: InfantDevelopmentRepository,
    private val appointmentRepo: AppointmentRepository,
    private val consultationRepo: ConsultationRepository,
    private val medContractionRepo: MedicationContractionRepository,
    private val newbornCareRepo: NewbornCareRepository,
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

    // Prepares the report preview data before exporting to PDF, organized into clean table sections
    fun prepareReportPreview(reportName: String, days: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val endDate = System.currentTimeMillis()
            val startDate = if (days == 0) 0L else endDate - (days.toLong() * 24 * 60 * 60 * 1000)

            // 1. Profile Data
            val mother = profileRepo.getMother(currentUserId)
            val babies = profileRepo.getBabies(currentUserId).firstOrNull() ?: emptyList()

            // 2. Maternal Health & Prenatal
            val kicks = maternalHealthRepo.getKickRecords(currentUserId).firstOrNull() ?: emptyList()
            val wellness = maternalHealthRepo.getWellnessRecords(currentUserId).firstOrNull() ?: emptyList()
            val filteredKicks = if (days == 0) kicks else kicks.filter { it.startTime in startDate..endDate }
            val filteredWellness = if (days == 0) wellness else wellness.filter { it.date in startDate..endDate }

            // 3. Contractions & Medications
            val contractions = medContractionRepo.getContractions(currentUserId).firstOrNull() ?: emptyList()
            val medications = medContractionRepo.getMedications(currentUserId).firstOrNull() ?: emptyList()
            val filteredContractions = if (days == 0) contractions else contractions.filter { it.startTime in startDate..endDate }

            // 4. Newborn & Postnatal Care
            val newbornCare = newbornCareRepo.getRecords(currentUserId).firstOrNull() ?: emptyList()
            val filteredNewbornCare = if (days == 0) newbornCare else newbornCare.filter { it.startTime in startDate..endDate }

            // 5. Infant Development & Growth (Growth Chart & Vaccines)
            val growth = infantRepo.getGrowthRecords(currentUserId).firstOrNull() ?: emptyList()
            val vaccinations = infantRepo.getVaccinationRecords(currentUserId).firstOrNull() ?: emptyList()
            val filteredGrowth = if (days == 0) growth else growth.filter { it.date in startDate..endDate }
            val filteredVaccines = if (days == 0) vaccinations else vaccinations.filter { it.dateGiven in startDate..endDate }

            // 6. Appointments & Consultations
            val appointments = appointmentRepo.getAppointments(currentUserId).firstOrNull() ?: emptyList()
            val consultations = consultationRepo.getNotes(currentUserId).firstOrNull() ?: emptyList()
            val filteredAppointments = if (days == 0) appointments else appointments.filter { it.appointmentDate in startDate..endDate }

            val latestWeight = filteredGrowth.lastOrNull()?.weightKg?.let { "$it kg" } ?: growth.lastOrNull()?.weightKg?.let { "$it kg" } ?: "N/A"
            val latestHeight = filteredGrowth.lastOrNull()?.heightCm?.let { "$it cm" } ?: growth.lastOrNull()?.heightCm?.let { "$it cm" } ?: "N/A"
            val latestHead = filteredGrowth.lastOrNull()?.headCircumferenceCm?.let { "$it cm" } ?: growth.lastOrNull()?.headCircumferenceCm?.let { "$it cm" } ?: "N/A"

            val dateRangeStr = if (days == 0) "All Time" else "Last $days Days"

            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateOnlyFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            val summaryText = buildString {
                // Table Configuration
                val tableWidth = 70
                val contentWidth = tableWidth - 4

                // Formatting Helpers
                fun divider() = "+${"-".repeat(contentWidth + 2)}+"
                fun row(text: String) = "| ${text.take(contentWidth).padEnd(contentWidth)} |"
                fun header(text: String) = "| ${text.uppercase().take(contentWidth).padEnd(contentWidth)} |"
                fun center(text: String): String {
                    val pad = (contentWidth - text.length) / 2
                    return "| ${"".padEnd(pad)}$text".padEnd(contentWidth + 2) + " |"
                }

                // --- HEADER ---
                appendLine(divider())
                appendLine(center("CLINICAL HEALTH REPORT"))
                appendLine(divider())
                appendLine(row("Report Name : ${reportName.ifBlank { "MabyTracker_Clinic_Report" }}"))
                appendLine(row("Timeframe   : $dateRangeStr"))
                appendLine(row("Generated   : ${dateFormat.format(Date())}"))
                appendLine(divider())

                // --- MOTHER PROFILE ---
                appendLine(header("MOTHER PROFILE"))
                appendLine(divider())
                appendLine(row("Full Name      : ${mother?.fullName ?: "N/A"}"))
                appendLine(row("IC Number      : ${mother?.icNumber ?: "N/A"}"))
                appendLine(row("Blood Type     : ${mother?.bloodType ?: "N/A"}"))
                appendLine(row("Height         : ${mother?.heightCm ?: "---"} cm"))
                appendLine(row("Due Date       : ${mother?.expectedDueDate?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                appendLine(row("Prev Births    : ${mother?.pregnancyCount ?: "N/A"}"))
                appendLine(row("Allergies      : ${mother?.allergies ?: "None"}"))
                appendLine(divider())

                // --- BABY PROFILE ---
                appendLine(header("BABY / INFANT PROFILE"))
                appendLine(divider())
                if (babies.isEmpty()) {
                    appendLine(row("No baby profiles registered yet."))
                    appendLine(divider())
                } else {
                    babies.forEachIndexed { index, baby ->
                        appendLine(row("Baby #${index + 1}      : ${baby.name}"))
                        appendLine(row("DOB            : ${baby.dateOfBirth?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                        appendLine(row("Gender/Blood   : ${baby.gender ?: "N/A"} | ${baby.bloodType ?: "N/A"}"))
                        appendLine(row("Birth Metrics  : ${baby.birthWeightKg ?: "-"}kg, ${baby.birthLengthCm ?: "-"}cm, Head: ${baby.birthHeadCircumferenceCm ?: "-"}cm"))
                        appendLine(divider())
                    }
                }

                // --- MATERNAL HEALTH ---
                appendLine(header("MATERNAL HEALTH & PRENATAL"))
                appendLine(divider())
                appendLine(row("Kick Sessions (${filteredKicks.size}):"))
                if (filteredKicks.isEmpty()) appendLine(row("  [No records]"))
                else filteredKicks.forEach { k -> appendLine(row("  - ${dateFormat.format(Date(k.startTime))} | Kicks: ${k.totalKicks} | ${k.durationSeconds}s")) }

                appendLine(row("Wellness Logs (${filteredWellness.size}):"))
                if (filteredWellness.isEmpty()) appendLine(row("  [No records]"))
                else filteredWellness.forEach { w -> appendLine(row("  - ${dateOnlyFormat.format(Date(w.date))} | Sym: ${w.symptoms}")) }

                appendLine(row("Contractions (${filteredContractions.size}):"))
                if (filteredContractions.isEmpty()) appendLine(row("  [No records]"))
                else filteredContractions.forEach { c -> appendLine(row("  - ${dateFormat.format(Date(c.startTime))} | ${c.durationSeconds}s")) }
                appendLine(divider())

                // --- NEWBORN CARE ---
                appendLine(header("POSTNATAL & NEWBORN CARE"))
                appendLine(divider())
                if (filteredNewbornCare.isEmpty()) {
                    appendLine(row("  [No newborn care logs in timeframe]"))
                } else {
                    filteredNewbornCare.forEach { n ->
                        appendLine(row("  - [${n.activityType}] ${dateFormat.format(Date(n.startTime))}"))
                        appendLine(row("    ${n.activityDetails}"))
                    }
                }
                appendLine(divider())

                // --- GROWTH & VACCINES ---
                appendLine(header("INFANT GROWTH & VACCINATION"))
                appendLine(divider())
                appendLine(row("Latest Metrics : Wt: $latestWeight | Ht: $latestHeight | Head: $latestHead"))
                appendLine(row("Growth Logs (${filteredGrowth.size}):"))
                if (filteredGrowth.isEmpty()) appendLine(row("  [No records]"))
                else filteredGrowth.forEach { g -> appendLine(row("  - ${dateOnlyFormat.format(Date(g.date))} | ${g.weightKg ?: "-"}kg | ${g.heightCm ?: "-"}cm | ${g.headCircumferenceCm ?: "-"}cm")) }

                appendLine(row("Vaccinations (${filteredVaccines.size}):"))
                if (filteredVaccines.isEmpty()) appendLine(row("  [No records]"))
                else filteredVaccines.forEach { v -> appendLine(row("  - ${v.vaccineName} (${dateOnlyFormat.format(Date(v.dateGiven))})")) }
                appendLine(divider())

                // --- APPOINTMENTS ---
                appendLine(header("APPOINTMENTS & CONSULTATIONS"))
                appendLine(divider())
                appendLine(row("Appointments (${filteredAppointments.size}):"))
                if (filteredAppointments.isEmpty()) appendLine(row("  [No records]"))
                else filteredAppointments.forEach { a -> appendLine(row("  - ${a.clinicName} | ${dateOnlyFormat.format(Date(a.appointmentDate))} at ${a.appointmentTime}")) }

                appendLine(row("Q&A Notes (${consultations.size}):"))
                if (consultations.isEmpty()) appendLine(row("  [No records]"))
                else consultations.forEach { cs ->
                    appendLine(row("  - Q: ${cs.question}"))
                    appendLine(row("    A: ${cs.answer ?: "Pending review"}"))
                }
                appendLine(divider())

                appendLine(center("End of Clinical Report"))
                appendLine(divider())
            }.trimIndent()

            val preview = ReportPreviewData(
                reportName = reportName.ifBlank { "MabyTracker_Clinic_Report" },
                startDate = startDate,
                endDate = endDate,
                kicksCount = filteredKicks.size,
                wellnessCount = filteredWellness.size,
                growthCount = filteredGrowth.size,
                latestWeight = latestWeight,
                latestHeight = latestHeight,
                vaccinationCount = filteredVaccines.size,
                appointmentsCount = filteredAppointments.size,
                consultationsCount = consultations.size,
                summaryText = summaryText
            )

            _uiState.value = _uiState.value.copy(
                isLoading = false,
                previewData = preview
            )
        }
    }

    fun dismissPreview() {
        _uiState.value = _uiState.value.copy(previewData = null)
    }

    // Exports the report after user reviews preview
    fun exportReport(
        preview: ReportPreviewData,
        onDataReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGenerating = true, previewData = null)

            val fileName = "${preview.reportName}_${System.currentTimeMillis()}.pdf"
            val newReport = ReportEntity(
                reportId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                fileName = fileName,
                generationDate = System.currentTimeMillis(),
                dateRangeStart = preview.startDate,
                dateRangeEnd = preview.endDate
            )
            reportRepository.saveReportMetadata(newReport)

            _uiState.value = _uiState.value.copy(isGenerating = false)
            onDataReady(preview.summaryText)
        }
    }

    fun deleteReport(reportId: String) = viewModelScope.launch { reportRepository.deleteReportMetadata(reportId) }
}

data class ReportPreviewData(
    val reportName: String,
    val startDate: Long,
    val endDate: Long,
    val kicksCount: Int,
    val wellnessCount: Int,
    val growthCount: Int,
    val latestWeight: String,
    val latestHeight: String,
    val vaccinationCount: Int,
    val appointmentsCount: Int,
    val consultationsCount: Int,
    val summaryText: String
)

data class ReportUiState(
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val reportsHistory: List<ReportEntity> = emptyList(),
    val previewData: ReportPreviewData? = null
)
