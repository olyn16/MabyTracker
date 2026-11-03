package com.mabytracker.app.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.appointments.AppointmentEntity
import com.mabytracker.app.appointments.AppointmentRepository
import com.mabytracker.app.auth.UserEntity
import com.mabytracker.app.consultation.ConsultationEntity
import com.mabytracker.app.consultation.ConsultationRepository
import com.mabytracker.app.infantDevelopment.GrowthEntity
import com.mabytracker.app.infantDevelopment.InfantDevelopmentRepository
import com.mabytracker.app.infantDevelopment.VaccinationEntity
import com.mabytracker.app.maternalHealth.KickRecordEntity
import com.mabytracker.app.maternalHealth.MaternalHealthRepository
import com.mabytracker.app.maternalHealth.WellnessRecordEntity
import com.mabytracker.app.medicationContraction.ContractionEntity
import com.mabytracker.app.medicationContraction.MedicationContractionRepository
import com.mabytracker.app.medicationContraction.MedicationEntity
import com.mabytracker.app.newbornCare.NewbornCareEntity
import com.mabytracker.app.newbornCare.NewbornCareRepository
import com.mabytracker.app.profile.BabyEntity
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

            // 5. Infant Development & Growth
            val growth = infantRepo.getGrowthRecords(currentUserId).firstOrNull() ?: emptyList()
            val vaccinations = infantRepo.getVaccinationRecords(currentUserId).firstOrNull() ?: emptyList()
            val filteredGrowth = if (days == 0) growth else growth.filter { it.date in startDate..endDate }
            val filteredVaccines = if (days == 0) vaccinations else vaccinations.filter { it.dateGiven in startDate..endDate }

            // 6. Appointments & Consultations
            val appointments = appointmentRepo.getAppointments(currentUserId).firstOrNull() ?: emptyList()
            val consultations = consultationRepo.getNotes(currentUserId).firstOrNull() ?: emptyList()
            val filteredAppointments = if (days == 0) appointments else appointments.filter { it.appointmentDate in startDate..endDate }
            val filteredConsultations = if (days == 0) consultations else consultations.filter { it.timestamp in startDate..endDate }

            val doctorQuestions = filteredConsultations.filter { it.type != "JOURNAL" }
            val journalNotes = filteredConsultations.filter { it.type == "JOURNAL" }

            // Calculated Output Metrics
            val latestWeight = filteredGrowth.lastOrNull()?.weightKg?.let { "$it kg" }
                ?: growth.lastOrNull()?.weightKg?.let { "$it kg" } ?: "N/A"
            val latestHeight = filteredGrowth.lastOrNull()?.heightCm?.let { "$it cm" }
                ?: growth.lastOrNull()?.heightCm?.let { "$it cm" } ?: "N/A"
            val latestHead = filteredGrowth.lastOrNull()?.headCircumferenceCm?.let { "$it cm" }
                ?: growth.lastOrNull()?.headCircumferenceCm?.let { "$it cm" } ?: "N/A"

            val avgSystolic = filteredWellness.mapNotNull { it.systolicBp }.takeIf { it.isNotEmpty() }?.average()?.toInt()
            val avgDiastolic = filteredWellness.mapNotNull { it.diastolicBp }.takeIf { it.isNotEmpty() }?.average()?.toInt()
            val avgBpStr = if (avgSystolic != null && avgDiastolic != null) "$avgSystolic/$avgDiastolic mmHg" else "N/A"

            val latestMaternalWeight = filteredWellness.lastOrNull { it.weightKg != null }?.weightKg
            val latestMaternalBmi = filteredWellness.lastOrNull { it.bmi != null }?.bmi

            val totalKicksCount = filteredKicks.sumOf { it.totalKicks }
            val avgKickDuration = if (filteredKicks.isNotEmpty()) filteredKicks.map { it.durationSeconds }.average().toLong() else 0L

            val feedCount = filteredNewbornCare.count { it.activityType.equals("Feeding", ignoreCase = true) }
            val diaperCount = filteredNewbornCare.count { it.activityType.equals("Diaper", ignoreCase = true) }
            val sleepCount = filteredNewbornCare.count { it.activityType.equals("Sleep", ignoreCase = true) }

            val dateRangeStr = if (days == 0) "All Time" else "Last $days Days"
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateOnlyFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val timeOnlyFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

            val summaryText = buildString {
                val tableWidth = 76
                val contentWidth = tableWidth - 4

                fun divider() = "+${"-".repeat(contentWidth + 2)}+"
                fun row(text: String) = "| ${text.take(contentWidth).padEnd(contentWidth)} |"
                fun header(text: String) = "| ${text.uppercase().take(contentWidth).padEnd(contentWidth)} |"
                fun center(text: String): String {
                    val pad = ((contentWidth - text.length) / 2).coerceAtLeast(0)
                    return "| ${"".padEnd(pad)}$text".padEnd(contentWidth + 2) + " |"
                }

                // --- REPORT HEADER ---
                appendLine(divider())
                appendLine(center("MABYTRACKER COMPREHENSIVE CLINICAL HEALTH REPORT"))
                appendLine(center("Maternal-Child Health Booklet & Medical Record"))
                appendLine(divider())
                appendLine(row("Report Name      : ${reportName.ifBlank { "MabyTracker_Complete_Health_Report" }}"))
                appendLine(row("Reporting Period : $dateRangeStr"))
                appendLine(row("Generated Date   : ${dateFormat.format(Date())}"))
                appendLine(divider())

                // --- EXECUTIVE HEALTH SUMMARY & OUTPUT METRICS ---
                appendLine(header("1. CLINICAL DASHBOARD & OUTPUT SUMMARY"))
                appendLine(divider())
                appendLine(row("Maternal Vitals   : Latest Wt: ${latestMaternalWeight?.let { "$it kg" } ?: "N/A"} | BMI: ${latestMaternalBmi ?: "N/A"} | Avg BP: $avgBpStr"))
                appendLine(row("Infant Metrics    : Latest Wt: $latestWeight | Height: $latestHeight | Head: $latestHead"))
                appendLine(row("Fetal Monitoring  : ${filteredKicks.size} kick sessions ($totalKicksCount kicks, avg duration ${avgKickDuration / 60}m ${avgKickDuration % 60}s)"))
                appendLine(row("Labor Contractions: ${filteredContractions.size} contraction episodes recorded"))
                appendLine(row("Newborn Care      : $feedCount Feeds | $diaperCount Diaper Changes | $sleepCount Sleep Logs"))
                appendLine(row("Vaccinations      : ${filteredVaccines.size} immunizations on record"))
                appendLine(row("Medications       : ${medications.size} active prescriptions"))
                appendLine(row("Clinical Visits   : ${filteredAppointments.size} appointments"))
                appendLine(row("Questions & Notes : ${doctorQuestions.size} doctor inquiries | ${journalNotes.size} casual journal notes"))
                appendLine(divider())

                // --- MOTHER PROFILE ---
                appendLine(header("2. MOTHER PROFILE & OBSTETRIC HISTORY"))
                appendLine(divider())
                appendLine(row("Full Name         : ${mother?.fullName ?: "N/A"}"))
                appendLine(row("IC / Passport No  : ${mother?.icNumber ?: "N/A"}"))
                appendLine(row("Email Address     : ${mother?.email ?: "N/A"}"))
                appendLine(row("Phone Number      : ${mother?.phoneNumber ?: "N/A"}"))
                appendLine(row("Date of Birth     : ${mother?.dateOfBirth?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                appendLine(row("Blood Group       : ${mother?.bloodType ?: "N/A"}"))
                appendLine(row("Maternal Height   : ${mother?.heightCm?.let { "$it cm" } ?: "N/A"}"))
                appendLine(row("LNMP (Last Period): ${mother?.lnmp?.let { dateOnlyFormat.format(Date(it)) } ?: mother?.pregnancyStartDate?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                appendLine(row("Expected Due Date : ${mother?.expectedDueDate?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                appendLine(row("Previous Births   : ${mother?.previousBirth ?: mother?.pregnancyCount ?: "0"}"))
                appendLine(row("Known Allergies   : ${mother?.allergies?.ifBlank { "None documented" } ?: "None documented"}"))
                appendLine(row("Emergency Contact : ${mother?.emergencyContactName ?: "N/A"} (${mother?.emergencyContactPhone ?: "N/A"})"))
                appendLine(divider())

                // --- BABY PROFILE ---
                appendLine(header("3. BABY / INFANT PROFILE(S)"))
                appendLine(divider())
                if (babies.isEmpty()) {
                    appendLine(row("No baby profiles registered yet (Pregnancy phase)."))
                    appendLine(divider())
                } else {
                    babies.forEachIndexed { idx, baby ->
                        appendLine(row("Baby #${idx + 1} Name     : ${baby.name}"))
                        appendLine(row("Date of Birth     : ${baby.dateOfBirth?.let { dateOnlyFormat.format(Date(it)) } ?: "N/A"}"))
                        appendLine(row("Gender / Blood    : ${baby.gender ?: "N/A"} | Blood: ${baby.bloodType ?: "N/A"}"))
                        appendLine(row("Birth Parameters  : Wt: ${baby.birthWeightKg ?: "-"}kg | Length: ${baby.birthLengthCm ?: "-"}cm | Head: ${baby.birthHeadCircumferenceCm ?: "-"}cm"))
                        appendLine(divider())
                    }
                }

                // --- MATERNAL HEALTH CHECKUPS & VITALS ---
                appendLine(header("4. MATERNAL ROUTINE HEALTH & VITAL CHECKUPS"))
                appendLine(divider())
                if (filteredWellness.isEmpty()) {
                    appendLine(row("No maternal wellness or routine checkup records logged in this timeframe."))
                } else {
                    filteredWellness.forEachIndexed { i, w ->
                        val dateStr = dateOnlyFormat.format(Date(w.date))
                        val bpStr = if (w.systolicBp != null && w.diastolicBp != null) {
                            val category = when {
                                w.systolicBp >= 140 || w.diastolicBp >= 90 -> "HIGH/ALERT"
                                w.systolicBp >= 120 || w.diastolicBp >= 80 -> "ELEVATED"
                                else -> "NORMAL"
                            }
                            "${w.systolicBp}/${w.diastolicBp} mmHg ($category)"
                        } else "BP: N/A"
                        val wtStr = w.weightKg?.let { "Wt: ${it}kg" } ?: "Wt: -"
                        val bmiStr = w.bmi?.let { "BMI: $it" } ?: "BMI: -"
                        val notes = w.extraNotes?.let { " | Notes: $it" } ?: ""
                        appendLine(row("Checkup #${i + 1} [$dateStr]"))
                        appendLine(row("  • Vitals : $bpStr | $wtStr | $bmiStr"))
                        appendLine(row("  • Symptoms: ${w.symptoms.ifBlank { "Routine Checkup" }}$notes"))
                    }
                }
                appendLine(divider())

                // --- FETAL KICK COUNTER ---
                appendLine(header("5. FETAL KICK COUNTER SESSIONS"))
                appendLine(divider())
                if (filteredKicks.isEmpty()) {
                    appendLine(row("No fetal kick counter sessions logged in this timeframe."))
                } else {
                    filteredKicks.forEachIndexed { i, k ->
                        val timeStr = dateFormat.format(Date(k.startTime))
                        val min = k.durationSeconds / 60
                        val sec = k.durationSeconds % 60
                        val rate = if (k.durationSeconds > 0) String.format(Locale.US, "%.1f kicks/hr", (k.totalKicks.toFloat() / k.durationSeconds) * 3600) else "N/A"
                        appendLine(row("Session #${i + 1} [$timeStr] : ${k.totalKicks} kicks | Duration: ${min}m ${sec}s | Rate: $rate"))
                    }
                }
                appendLine(divider())

                // --- LABOR CONTRACTIONS ---
                appendLine(header("6. LABOR CONTRACTION MONITORING"))
                appendLine(divider())
                if (filteredContractions.isEmpty()) {
                    appendLine(row("No labor contraction episodes recorded in this timeframe."))
                } else {
                    filteredContractions.forEachIndexed { i, c ->
                        val timeStr = dateFormat.format(Date(c.startTime))
                        val intervalStr = c.intervalSeconds?.let { "${it / 60}m ${it % 60}s" } ?: "Initial"
                        appendLine(row("Contraction #${i + 1} [$timeStr] : Duration: ${c.durationSeconds}s | Interval: $intervalStr"))
                    }
                }
                appendLine(divider())

                // --- MEDICATIONS & REMINDERS ---
                appendLine(header("7. MEDICATIONS & DAILY HEALTH REMINDERS"))
                appendLine(divider())
                if (medications.isEmpty()) {
                    appendLine(row("No active medications or supplements documented."))
                } else {
                    medications.forEachIndexed { i, m ->
                        val status = if (m.isTaken) "[TAKEN]" else "[SCHEDULED]"
                        appendLine(row("Medication #${i + 1} : ${m.name} | Dose: ${m.dosage} | Time: ${m.timeOfDay} $status"))
                    }
                }
                appendLine(divider())

                // --- POSTNATAL & NEWBORN CARE ---
                appendLine(header("8. POSTNATAL & DAILY NEWBORN CARE LOG"))
                appendLine(divider())
                if (filteredNewbornCare.isEmpty()) {
                    appendLine(row("No newborn care activity records logged in this timeframe."))
                } else {
                    filteredNewbornCare.forEachIndexed { i, n ->
                        val timeStr = dateFormat.format(Date(n.startTime))
                        val endStr = n.endTime?.let { " - ${timeOnlyFormat.format(Date(it))}" } ?: ""
                        appendLine(row("Log #${i + 1} [${n.activityType}] $timeStr$endStr"))
                        appendLine(row("  • Details: ${n.activityDetails}"))
                    }
                }
                appendLine(divider())

                // --- INFANT GROWTH & DEVELOPMENT (WITH TREND CHART) ---
                appendLine(header("9. INFANT GROWTH MEASUREMENTS & DEVELOPMENT"))
                appendLine(divider())
                appendLine(row("Latest Measurements : Weight: $latestWeight | Height: $latestHeight | Head: $latestHead"))
                if (filteredGrowth.isEmpty()) {
                    appendLine(row("No infant growth measurements logged in this timeframe."))
                } else {
                    appendLine(row("Growth History Table:"))
                    filteredGrowth.forEachIndexed { i, g ->
                        val dateStr = dateOnlyFormat.format(Date(g.date))
                        val wt = g.weightKg?.let { "${it}kg" } ?: "-"
                        val ht = g.heightCm?.let { "${it}cm" } ?: "-"
                        val hd = g.headCircumferenceCm?.let { "${it}cm" } ?: "-"
                        // Visual progression bar for weight
                        val barLen = g.weightKg?.let { ((it / 15f) * 16).toInt().coerceIn(1, 16) } ?: 0
                        val bar = "[${"=".repeat(barLen).padEnd(16)}]"
                        appendLine(row("  #${i + 1} $dateStr | Wt: ${wt.padEnd(6)} $bar | Ht: ${ht.padEnd(6)} | Head: $hd"))
                    }
                }
                appendLine(divider())

                // --- VACCINATIONS & IMMUNIZATION ---
                appendLine(header("10. IMMUNIZATION & VACCINATION RECORD"))
                appendLine(divider())
                if (filteredVaccines.isEmpty()) {
                    appendLine(row("No vaccination records logged in this timeframe."))
                } else {
                    filteredVaccines.forEachIndexed { i, v ->
                        val dateStr = dateOnlyFormat.format(Date(v.dateGiven))
                        val notes = v.reactionNotes?.takeIf { it.isNotBlank() }?.let { " (Reaction/Notes: $it)" } ?: ""
                        appendLine(row("Vaccine #${i + 1} : ${v.vaccineName} | Administered: $dateStr$notes"))
                    }
                }
                appendLine(divider())

                // --- CLINICAL APPOINTMENTS ---
                appendLine(header("11. SCHEDULED CLINIC & DOCTOR APPOINTMENTS"))
                appendLine(divider())
                if (filteredAppointments.isEmpty()) {
                    appendLine(row("No clinical appointments on record for this timeframe."))
                } else {
                    filteredAppointments.forEachIndexed { i, a ->
                        val dateStr = dateOnlyFormat.format(Date(a.appointmentDate))
                        val status = if (a.isCompleted) "[COMPLETED]" else "[UPCOMING]"
                        val notes = a.notes?.takeIf { it.isNotBlank() }?.let { " | Note: $it" } ?: ""
                        appendLine(row("Visit #${i + 1} : ${a.clinicName} | Date: $dateStr at ${a.appointmentTime} $status$notes"))
                    }
                }
                appendLine(divider())

                // --- DOCTOR CONSULTATION QUESTIONS ---
                appendLine(header("12. DOCTOR CONSULTATION QUESTIONS & INQUIRIES"))
                appendLine(divider())
                if (doctorQuestions.isEmpty()) {
                    appendLine(row("No clinical questions recorded."))
                } else {
                    doctorQuestions.forEachIndexed { i, q ->
                        val dateStr = dateFormat.format(Date(q.timestamp))
                        appendLine(row("Question #${i + 1} [$dateStr]"))
                        appendLine(row("  • Q: ${q.question}"))
                        appendLine(row("  • Doctor's Answer: ${q.answer ?: "Pending clinician review"}"))
                        if (!q.extraNotes.isNullOrBlank()) {
                            appendLine(row("  • Remarks: ${q.extraNotes}"))
                        }
                    }
                }
                appendLine(divider())

                // --- CASUAL JOURNAL & PERSONAL NOTES ---
                appendLine(header("13. MOTHER'S CASUAL JOURNAL & PERSONAL NOTES"))
                appendLine(divider())
                if (journalNotes.isEmpty()) {
                    appendLine(row("No casual journal entries recorded."))
                } else {
                    journalNotes.forEachIndexed { i, j ->
                        val dateStr = dateFormat.format(Date(j.timestamp))
                        val titleStr = j.title?.ifBlank { "Untitled Note" } ?: "Untitled Note"
                        appendLine(row("Journal #${i + 1} [$dateStr] - $titleStr"))
                        appendLine(row("  • Entry: ${j.question}"))
                        if (!j.extraNotes.isNullOrBlank()) {
                            appendLine(row("  • Additional Notes: ${j.extraNotes}"))
                        }
                    }
                }
                appendLine(divider())

                appendLine(center("End of MabyTracker Clinical Report"))
                appendLine(center("Confidential Medical Information for Doctor & Patient Use Only"))
                appendLine(divider())
            }.trimIndent()

            val preview = ReportPreviewData(
                reportName = reportName.ifBlank { "MabyTracker_Complete_Health_Report" },
                startDate = startDate,
                endDate = endDate,
                mother = mother,
                babies = babies,
                kicks = filteredKicks,
                wellness = filteredWellness,
                contractions = filteredContractions,
                medications = medications,
                newbornCare = filteredNewbornCare,
                growth = filteredGrowth,
                vaccinations = filteredVaccines,
                appointments = filteredAppointments,
                doctorQuestions = doctorQuestions,
                journalNotes = journalNotes,
                latestWeight = latestWeight,
                latestHeight = latestHeight,
                latestHead = latestHead,
                avgBp = avgBpStr,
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

    fun exportReport(
        preview: ReportPreviewData,
        onDataReady: (ReportPreviewData) -> Unit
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
            onDataReady(preview)
        }
    }

    fun deleteReport(reportId: String) = viewModelScope.launch { reportRepository.deleteReportMetadata(reportId) }
}

data class ReportPreviewData(
    val reportName: String,
    val startDate: Long,
    val endDate: Long,
    val mother: UserEntity?,
    val babies: List<BabyEntity>,
    val kicks: List<KickRecordEntity>,
    val wellness: List<WellnessRecordEntity>,
    val contractions: List<ContractionEntity>,
    val medications: List<MedicationEntity>,
    val newbornCare: List<NewbornCareEntity>,
    val growth: List<GrowthEntity>,
    val vaccinations: List<VaccinationEntity>,
    val appointments: List<AppointmentEntity>,
    val doctorQuestions: List<ConsultationEntity>,
    val journalNotes: List<ConsultationEntity>,
    val latestWeight: String,
    val latestHeight: String,
    val latestHead: String,
    val avgBp: String,
    val summaryText: String
)

data class ReportUiState(
    val isLoading: Boolean = false,
    val isGenerating: Boolean = false,
    val reportsHistory: List<ReportEntity> = emptyList(),
    val previewData: ReportPreviewData? = null
)
