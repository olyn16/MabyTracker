package com.mabytracker.app.reports

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
import com.mabytracker.app.infantDevelopment.GrowthEntity
import com.mabytracker.app.maternalHealth.WellnessRecordEntity
import com.mabytracker.app.newbornCare.NewbornCareEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reportName by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(30) }
    var expanded by remember { mutableStateOf(false) }

    val timeframes = listOf(
        7 to "Last 7 Days",
        30 to "Last 30 Days",
        90 to "Last 90 Days",
        365 to "Last 1 Year",
        0 to "All Time"
    )
    val selectedLabel = timeframes.firstOrNull { it.first == selectedDays }?.second ?: "Last 30 Days"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.title_clinic_report),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Complementary Digital Health Book (Buku Kesihatan Ibu & Anak)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Document Generation / Preview Card
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Select Timeframe for Consultation Report", fontWeight = FontWeight.Bold)

                // Dropdown Menu for Timeframe Selection
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Timeframe") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        timeframes.forEach { (days, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedDays = days
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reportName,
                    onValueChange = { reportName = it },
                    label = { Text(stringResource(id = R.string.prompt_report_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Button(
                    onClick = {
                        viewModel.prepareReportPreview(reportName, selectedDays)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isGenerating && !uiState.isLoading
                ) {
                    Icon(Icons.Default.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (uiState.isLoading) "Gathering All Health Records..." else "Preview Complete Clinical Report & Charts")
                }
            }
        }

        // History List Header
        Text(
            text = stringResource(id = R.string.title_report_history),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Divider(modifier = Modifier.padding(vertical = 4.dp))

        if (uiState.reportsHistory.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No generated reports yet. Preview and export your first clinic report above.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                uiState.reportsHistory.forEach { report ->
                    val dateStr = SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault()).format(Date(report.generationDate))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openSavedPdf(context, report.fileName) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "PDF File",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(report.fileName, fontWeight = FontWeight.Bold)
                                Text(
                                    "Generated: $dateStr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Tap to view PDF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { openSavedPdf(context, report.fileName) }) {
                                    Icon(
                                        Icons.Default.OpenInNew,
                                        contentDescription = "Open PDF",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            deleteSavedPdf(context, report.fileName)
                                        }
                                        viewModel.deleteReport(report.reportId)
                                        Toast.makeText(context, "Report deleted", Toast.LENGTH_SHORT).show()
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // No Data Available Alert Dialog
    uiState.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissError() },
            title = { Text("No Data Available", fontWeight = FontWeight.Bold) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissError() }) {
                    Text("OK")
                }
            }
        )
    }

    // Comprehensive Report Preview Dialog (With Visual Charts & Complete Data Tables)
    uiState.previewData?.let { preview ->
        var activeTab by remember { mutableIntStateOf(0) } // 0: Charts & Outputs, 1: Complete Tables

        AlertDialog(
            onDismissRequest = { viewModel.dismissPreview() },
            title = {
                Column {
                    Text("Complete Clinical Report Preview", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Report: ${preview.reportName} (${selectedLabel})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                ) {
                    TabRow(selectedTabIndex = activeTab, modifier = Modifier.fillMaxWidth()) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text("Outputs & Charts") },
                            icon = { Icon(Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("Clinical Tables") },
                            icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeTab == 0) {
                        // Charts & Visual Analytics Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Key Summary Cards
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Health Vitals & Growth Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Divider()
                                    Text("• Maternal Latest Weight: ${preview.wellness.lastOrNull { it.weightKg != null }?.weightKg?.let { "$it kg" } ?: "N/A"}")
                                    Text("• Maternal Average BP: ${preview.avgBp}")
                                    Text("• Infant Latest Weight: ${preview.latestWeight} | Height: ${preview.latestHeight}")
                                    Text("• Fetal Kick Sessions: ${preview.kicks.size} (${preview.kicks.sumOf { it.totalKicks }} kicks)")
                                    Text("• Contractions Recorded: ${preview.contractions.size} episodes")
                                    Text("• Newborn Care Logs: ${preview.newbornCare.size} entries")
                                    Text("• Immunizations Documented: ${preview.vaccinations.size}")
                                    Text("• Active Medications: ${preview.medications.size}")
                                    Text("• Doctor Questions: ${preview.doctorQuestions.size} | Casual Notes: ${preview.journalNotes.size}")
                                }
                            }

                            // Chart 1: Infant Growth Trend Chart
                            Text("Infant Growth Trend (Weight kg)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            InfantGrowthChartComposable(growthRecords = preview.growth, birthWeight = preview.babies.firstOrNull()?.birthWeightKg)

                            // Chart 2: Maternal Health BP & Weight Chart
                            Text("Maternal Vitals Trend (BP & Weight)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            MaternalVitalsChartComposable(wellnessRecords = preview.wellness)

                            // Chart 3: Newborn Care Distribution
                            Text("Newborn Daily Care Distribution", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            NewbornCareDistributionComposable(records = preview.newbornCare)
                        }
                    } else {
                        // Exhaustive Monospaced Table Tab
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("Exhaustive Clinical Data Table (All Sections):", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = preview.summaryText,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val fileName = buildSafePdfFileName(preview.reportName)
                        viewModel.setGenerating(true)
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                generatePdfNative(context, fileName, preview)
                            }
                            if (result.success) {
                                viewModel.saveExportedReport(preview, fileName)
                                Toast.makeText(
                                    context,
                                    "PDF saved to ${result.locationLabel}: $fileName",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                viewModel.setGenerating(false)
                                Toast.makeText(
                                    context,
                                    "Failed to create PDF: ${result.errorMessage ?: "Unknown error"}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    enabled = !uiState.isGenerating
                ) {
                    Text(if (uiState.isGenerating) stringResource(id = R.string.status_generating) else "Export & Save PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.dismissPreview() },
                    enabled = !uiState.isGenerating
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// -------------------------------------------------------------------------------------------------
// COMPOSE VISUAL CHART COMPONENTS FOR REPORT PREVIEW
// -------------------------------------------------------------------------------------------------

@Composable
fun InfantGrowthChartComposable(growthRecords: List<GrowthEntity>, birthWeight: Float?) {
    val weights = growthRecords.mapNotNull { it.weightKg }.ifEmpty { listOfNotNull(birthWeight) }
    val maxWeight = (weights.maxOrNull() ?: 10f).coerceAtLeast(6f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (weights.isEmpty()) {
                Text(
                    "No growth weight data recorded yet.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).padding(horizontal = 8.dp, vertical = 4.dp)) {
                if (weights.isEmpty()) return@Canvas

                val barWidth = (size.width / (weights.size * 2).coerceAtLeast(4)).coerceAtMost(36.dp.toPx())
                val spacing = size.width / weights.size.coerceAtLeast(1)

                // Draw horizontal guideline
                drawLine(
                    color = ComposeColor.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f
                )

                weights.forEachIndexed { index, weightValue ->
                    val barHeight = ((weightValue / maxWeight) * (size.height - 20f)).coerceAtLeast(10f)
                    val xOffset = (index * spacing) + (spacing / 2) - (barWidth / 2)
                    val yOffset = size.height - barHeight

                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(xOffset, yOffset),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Start: ${weights.firstOrNull() ?: 0f} kg", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Latest: ${weights.lastOrNull() ?: 0f} kg", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primaryColor)
            }
            }
        }
    }
}

@Composable
fun MaternalVitalsChartComposable(wellnessRecords: List<WellnessRecordEntity>) {
    val bpHypo = wellnessRecords.filter { it.systolicBp != null && it.diastolicBp != null }
    val weights = wellnessRecords.mapNotNull { it.weightKg }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (bpHypo.isEmpty() && weights.isEmpty()) {
                Text("No routine health checkup vitals logged yet.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val latestBp = bpHypo.lastOrNull()
                    val bpText = latestBp?.let { "${it.systolicBp}/${it.diastolicBp} mmHg" } ?: "N/A"
                    val latestWeight = weights.lastOrNull()?.let { "$it kg" } ?: "N/A"
                    val latestBmi = wellnessRecords.lastOrNull { it.bmi != null }?.bmi?.let { "$it" } ?: "N/A"

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Blood Pressure", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(bpText, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ComposeColor(0xFFE91E63))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Weight", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(latestWeight, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ComposeColor(0xFF3F51B5))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BMI", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(latestBmi, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ComposeColor(0xFF00897B))
                    }
                }
            }
        }
    }
}

@Composable
fun NewbornCareDistributionComposable(records: List<NewbornCareEntity>) {
    val feeds = records.count { it.activityType.equals("Feeding", ignoreCase = true) }
    val diapers = records.count { it.activityType.equals("Diaper", ignoreCase = true) }
    val sleep = records.count { it.activityType.equals("Sleep", ignoreCase = true) }
    val total = (feeds + diapers + sleep).coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (feeds == 0 && diapers == 0 && sleep == 0) {
                Text(
                    "No newborn care logs recorded yet.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                    if (feeds > 0) {
                        Box(modifier = Modifier.weight(feeds.toFloat() / total).fillMaxHeight().background(ComposeColor(0xFFFF9800), RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)))
                    }
                    if (diapers > 0) {
                        Box(modifier = Modifier.weight(diapers.toFloat() / total).fillMaxHeight().background(ComposeColor(0xFF00BCD4)))
                    }
                    if (sleep > 0) {
                        Box(modifier = Modifier.weight(sleep.toFloat() / total).fillMaxHeight().background(ComposeColor(0xFF673AB7), RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Feeds: $feeds", fontSize = 11.sp, color = ComposeColor(0xFFFF9800), fontWeight = FontWeight.SemiBold)
                    Text("Diapers: $diapers", fontSize = 11.sp, color = ComposeColor(0xFF00BCD4), fontWeight = FontWeight.SemiBold)
                    Text("Sleep: $sleep", fontSize = 11.sp, color = ComposeColor(0xFF673AB7), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// COMPREHENSIVE PDF GENERATION ENGINE WITH VISUAL CHARTS & TABULAR CLINICAL DATA
// -------------------------------------------------------------------------------------------------

private class PdfPageManager(private val pdfDocument: PdfDocument, private val reportTitle: String) {
    var pageNumber = 1
    private var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
    var currentPage = pdfDocument.startPage(pageInfo)
    var canvas = currentPage.canvas
    var yPosition = 40f

    fun checkPageBreak(requiredHeight: Float) {
        if (yPosition + requiredHeight > 780f) {
            drawFooter()
            pdfDocument.finishPage(currentPage)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            currentPage = pdfDocument.startPage(pageInfo)
            canvas = currentPage.canvas
            drawRunningHeader()
            yPosition = 55f
        }
    }

    private fun drawRunningHeader() {
        val paint = Paint().apply {
            color = Color.DKGRAY
            textSize = 8f
            isAntiAlias = true
        }
        canvas.drawText("MabyTracker Clinical Health Report | $reportTitle", 36f, 32f, paint)
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
        }
        canvas.drawLine(36f, 38f, 559f, 38f, linePaint)
    }

    fun drawFooter() {
        val paint = Paint().apply {
            color = Color.GRAY
            textSize = 8f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 0.5f
        }
        canvas.drawLine(36f, 795f, 559f, 795f, linePaint)
        canvas.drawText("Confidential Medical Health Record - Page $pageNumber", 36f, 810f, paint)
        canvas.drawText("Generated by MabyTracker Digital Clinic Booklet", 350f, 810f, paint)
    }

    fun finish() {
        drawFooter()
        pdfDocument.finishPage(currentPage)
    }
}

data class PdfSaveResult(
    val success: Boolean,
    val locationLabel: String = "Downloads",
    val errorMessage: String? = null
)

fun generatePdfNative(context: Context, fileName: String, preview: ReportPreviewData): PdfSaveResult {
    val pdfDocument = PdfDocument()
    var pendingMediaUri: Uri? = null
    return try {
        val pageManager = PdfPageManager(pdfDocument, preview.reportName)

        // ---------------- PAGE 1: TITLE BANNER & EXECUTIVE CHARTS ----------------
        val bannerPaint = Paint().apply {
            color = Color.rgb(183, 28, 28) // Deep Clinical Rose/Burgundy
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        pageManager.canvas.drawRoundRect(RectF(36f, 36f, 559f, 96f), 8f, 8f, bannerPaint)

        val bannerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        pageManager.canvas.drawText("MABYTRACKER CLINICAL HEALTH REPORT & DIGITAL HEALTH BOOK", 48f, 62f, bannerTitlePaint)

        val bannerSubPaint = Paint().apply {
            color = Color.WHITE
            textSize = 9f
            isAntiAlias = true
        }
        pageManager.canvas.drawText("Comprehensive Maternal & Infant Medical Record | Patient: ${preview.mother?.fullName ?: "N/A"}", 48f, 80f, bannerSubPaint)
        pageManager.yPosition = 115f

        // 1. Infant Growth Trajectory Chart on PDF Canvas
        drawPdfInfantGrowthChart(pageManager, preview.growth, preview.babies.firstOrNull()?.birthWeightKg)

        // 2. Maternal Vitals & Blood Pressure Trend Chart on PDF Canvas
        drawPdfMaternalVitalsChart(pageManager, preview.wellness)

        // 3. Newborn Care Activity Distribution Bar on PDF Canvas
        drawPdfNewbornCareSummary(pageManager, preview.newbornCare)

        // ---------------- TABULAR CLINICAL DATA (ALL 13 SECTIONS) ----------------
        pageManager.checkPageBreak(30f)
        val sectionHeaderPaint = Paint().apply {
            color = Color.rgb(33, 33, 33)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        pageManager.canvas.drawText("DETAILED CLINICAL HEALTH LOGS & PATIENT RECORDS", 36f, pageManager.yPosition, sectionHeaderPaint)
        pageManager.yPosition += 16f

        val tablePaint = Paint().apply {
            typeface = Typeface.MONOSPACE
            textSize = 7.5f
            color = Color.rgb(30, 30, 30)
            isAntiAlias = true
        }

        preview.summaryText.split("\n").forEach { line ->
            pageManager.checkPageBreak(12f)
            pageManager.canvas.drawText(line, 36f, pageManager.yPosition, tablePaint)
            pageManager.yPosition += 11f
        }

        pageManager.finish()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: return PdfSaveResult(success = false, errorMessage = "Unable to create file in Downloads.")
            pendingMediaUri = uri
            resolver.openOutputStream(uri)?.use { out ->
                pdfDocument.writeTo(out)
            } ?: return PdfSaveResult(success = false, errorMessage = "Unable to open output stream.").also {
                resolver.delete(uri, null, null)
                pendingMediaUri = null
            }
            val completeValues = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, completeValues, null, null)
            pendingMediaUri = null
            PdfSaveResult(success = true, locationLabel = "Downloads")
        } else {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            PdfSaveResult(success = true, locationLabel = "App Downloads")
        }
    } catch (e: Exception) {
        e.printStackTrace()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && pendingMediaUri != null) {
            try {
                context.contentResolver.delete(pendingMediaUri!!, null, null)
            } catch (_: Exception) {
            }
        }
        PdfSaveResult(success = false, errorMessage = e.message)
    } finally {
        try {
            pdfDocument.close()
        } catch (_: Exception) {
        }
    }
}

private fun findSavedPdfUri(context: Context, fileName: String): Uri? {
    // 1. Check MediaStore Downloads (Android 10+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val projection = arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME)
        val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
        context.contentResolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            arrayOf(fileName),
            "${MediaStore.Downloads.DATE_ADDED} DESC"
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID))
                return ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id)
            }
        }
    }

    // 2. Check app-specific Downloads / internal files (Android 8–9)
    val appDownloadsFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
    if (appDownloadsFile.exists()) {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", appDownloadsFile)
    }

    val internalFile = File(context.filesDir, fileName)
    if (internalFile.exists()) {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", internalFile)
    }

    // 3. Fallback for legacy files saved directly in public Downloads
    @Suppress("DEPRECATION")
    val legacyFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
    if (legacyFile.exists()) {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", legacyFile)
    }

    return null
}

private fun openSavedPdf(context: Context, fileName: String) {
    try {
        val uri = findSavedPdfUri(context, fileName)
        if (uri == null) {
            Toast.makeText(context, "PDF file not found on device storage.", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open PDF Report"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No PDF viewer app found. File is saved in Downloads: $fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Unable to open PDF: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun deleteSavedPdf(context: Context, fileName: String) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val selection = "${MediaStore.Downloads.DISPLAY_NAME} = ?"
            context.contentResolver.delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI, selection, arrayOf(fileName))
        }
        val appDownloadsFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (appDownloadsFile.exists()) appDownloadsFile.delete()
        val internalFile = File(context.filesDir, fileName)
        if (internalFile.exists()) internalFile.delete()
        @Suppress("DEPRECATION")
        val legacyFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (legacyFile.exists()) legacyFile.delete()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

// -------------------------------------------------------------------------------------------------
// PDF VECTOR CHART DRAWING HELPERS
// -------------------------------------------------------------------------------------------------

private fun drawPdfInfantGrowthChart(pageManager: PdfPageManager, growth: List<GrowthEntity>, birthWeight: Float?) {
    pageManager.checkPageBreak(130f)
    val canvas = pageManager.canvas
    val yStart = pageManager.yPosition

    // Background card
    val bgPaint = Paint().apply {
        color = Color.rgb(248, 249, 250)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint().apply {
        color = Color.rgb(220, 224, 230)
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 115f), 6f, 6f, bgPaint)
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 115f), 6f, 6f, borderPaint)

    // Title
    val titlePaint = Paint().apply {
        color = Color.rgb(40, 40, 40)
        textSize = 9.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    canvas.drawText("Infant Growth Trajectory Chart (Weight kg & Height cm Progression)", 46f, yStart + 18f, titlePaint)

    val weights = growth.mapNotNull { it.weightKg }.ifEmpty { listOfNotNull(birthWeight) }
    val heights = growth.mapNotNull { it.heightCm }

    if (weights.isNotEmpty()) {
        val chartLeft = 56f
        val chartRight = 539f
        val chartTop = yStart + 30f
        val chartBottom = yStart + 96f
        val maxW = (weights.maxOrNull() ?: 10f).coerceAtLeast(6f)

        // Draw axes
        val axisPaint = Paint().apply {
            color = Color.rgb(180, 180, 180)
            strokeWidth = 1f
        }
        canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, axisPaint)
        canvas.drawLine(chartLeft, chartTop, chartLeft, chartBottom, axisPaint)

        // Plot weight points and connecting line
        val linePaint = Paint().apply {
            color = Color.rgb(233, 30, 99) // Pink / Primary
            strokeWidth = 2f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val pointPaint = Paint().apply {
            color = Color.rgb(233, 30, 99)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(100, 100, 100)
            textSize = 7.5f
            isAntiAlias = true
        }

        val stepX = (chartRight - chartLeft) / weights.size.coerceAtLeast(1)
        val path = Path()

        weights.forEachIndexed { i, w ->
            val cx = chartLeft + (i * stepX) + (stepX / 2)
            val cy = chartBottom - ((w / maxW) * (chartBottom - chartTop))

            if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
            canvas.drawCircle(cx, cy, 3.5f, pointPaint)
            canvas.drawText("${w}kg", cx - 8f, cy - 6f, labelPaint)
        }
        canvas.drawPath(path, linePaint)

        // Legend
        val legendPaint = Paint().apply {
            color = Color.rgb(80, 80, 80)
            textSize = 7.5f
            isAntiAlias = true
        }
        canvas.drawCircle(chartRight - 140f, yStart + 16f, 3f, pointPaint)
        canvas.drawText("Weight (kg)", chartRight - 132f, yStart + 19f, legendPaint)

        if (heights.isNotEmpty()) {
            val htPointPaint = Paint().apply { color = Color.rgb(63, 81, 181); style = Paint.Style.FILL }
            canvas.drawCircle(chartRight - 70f, yStart + 16f, 3f, htPointPaint)
            canvas.drawText("Height (cm)", chartRight - 62f, yStart + 19f, legendPaint)
        }
    } else {
        val emptyPaint = Paint().apply { color = Color.GRAY; textSize = 8f }
        canvas.drawText("No infant growth weight data recorded yet.", 56f, yStart + 62f, emptyPaint)
    }

    pageManager.yPosition += 125f
}

private fun drawPdfMaternalVitalsChart(pageManager: PdfPageManager, wellness: List<WellnessRecordEntity>) {
    pageManager.checkPageBreak(125f)
    val canvas = pageManager.canvas
    val yStart = pageManager.yPosition

    val bgPaint = Paint().apply {
        color = Color.rgb(248, 249, 250)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint().apply {
        color = Color.rgb(220, 224, 230)
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 110f), 6f, 6f, bgPaint)
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 110f), 6f, 6f, borderPaint)

    val titlePaint = Paint().apply {
        color = Color.rgb(40, 40, 40)
        textSize = 9.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    canvas.drawText("Maternal Vitals Trend (Blood Pressure mmHg & Weight kg)", 46f, yStart + 18f, titlePaint)

    val bpList = wellness.filter { it.systolicBp != null && it.diastolicBp != null }
    val weights = wellness.mapNotNull { it.weightKg }

    val chartLeft = 56f
    val chartRight = 539f
    val chartTop = yStart + 30f
    val chartBottom = yStart + 92f

    val axisPaint = Paint().apply {
        color = Color.rgb(180, 180, 180)
        strokeWidth = 1f
    }
    canvas.drawLine(chartLeft, chartBottom, chartRight, chartBottom, axisPaint)
    canvas.drawLine(chartLeft, chartTop, chartLeft, chartBottom, axisPaint)

    // Threshold lines for normal blood pressure (120/80 mmHg)
    val thresholdPaint = Paint().apply {
        color = Color.rgb(230, 230, 230)
        strokeWidth = 1f
    }
    canvas.drawLine(chartLeft, chartTop + 20f, chartRight, chartTop + 20f, thresholdPaint)
    canvas.drawLine(chartLeft, chartTop + 40f, chartRight, chartTop + 40f, thresholdPaint)

    val sysPointPaint = Paint().apply { color = Color.rgb(211, 47, 47); style = Paint.Style.FILL; isAntiAlias = true }
    val diaPointPaint = Paint().apply { color = Color.rgb(25, 118, 210); style = Paint.Style.FILL; isAntiAlias = true }
    val wtPointPaint = Paint().apply { color = Color.rgb(56, 142, 60); style = Paint.Style.FILL; isAntiAlias = true }
    val valPaint = Paint().apply { color = Color.rgb(80, 80, 80); textSize = 7.5f; isAntiAlias = true }

    if (bpList.isNotEmpty()) {
        val stepX = (chartRight - chartLeft) / bpList.size.coerceAtLeast(1)
        bpList.forEachIndexed { i, w ->
            val cx = chartLeft + (i * stepX) + (stepX / 2)
            val sysY = chartBottom - (((w.systolicBp ?: 120).toFloat() / 180f) * (chartBottom - chartTop))
            val diaY = chartBottom - (((w.diastolicBp ?: 80).toFloat() / 180f) * (chartBottom - chartTop))

            canvas.drawCircle(cx, sysY, 3.5f, sysPointPaint)
            canvas.drawCircle(cx, diaY, 3f, diaPointPaint)
            canvas.drawText("${w.systolicBp}/${w.diastolicBp}", cx - 12f, sysY - 5f, valPaint)
        }
    } else {
        val emptyPaint = Paint().apply { color = Color.GRAY; textSize = 8f }
        canvas.drawText("No blood pressure readings in selected timeframe.", chartLeft + 20f, chartTop + 30f, emptyPaint)
    }

    if (weights.isNotEmpty()) {
        val stepW = (chartRight - chartLeft) / weights.size.coerceAtLeast(1)
        weights.forEachIndexed { i, wt ->
            val cx = chartLeft + (i * stepW) + (stepW / 2)
            val wtY = chartBottom - ((wt / 140f) * (chartBottom - chartTop))
            canvas.drawCircle(cx, wtY, 3f, wtPointPaint)
            canvas.drawText("${wt}kg", cx - 8f, wtY + 10f, valPaint)
        }
    }

    // Legend
    val legendPaint = Paint().apply { color = Color.rgb(80, 80, 80); textSize = 7.5f; isAntiAlias = true }
    canvas.drawCircle(chartRight - 180f, yStart + 16f, 3f, sysPointPaint)
    canvas.drawText("Systolic BP", chartRight - 172f, yStart + 19f, legendPaint)

    canvas.drawCircle(chartRight - 115f, yStart + 16f, 3f, diaPointPaint)
    canvas.drawText("Diastolic BP", chartRight - 107f, yStart + 19f, legendPaint)

    canvas.drawCircle(chartRight - 55f, yStart + 16f, 3f, wtPointPaint)
    canvas.drawText("Weight (kg)", chartRight - 47f, yStart + 19f, legendPaint)

    pageManager.yPosition += 120f
}

private fun drawPdfNewbornCareSummary(pageManager: PdfPageManager, records: List<NewbornCareEntity>) {
    pageManager.checkPageBreak(75f)
    val canvas = pageManager.canvas
    val yStart = pageManager.yPosition

    val bgPaint = Paint().apply {
        color = Color.rgb(248, 249, 250)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint().apply {
        color = Color.rgb(220, 224, 230)
        style = Paint.Style.STROKE
        strokeWidth = 1f
    }
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 60f), 6f, 6f, bgPaint)
    canvas.drawRoundRect(RectF(36f, yStart, 559f, yStart + 60f), 6f, 6f, borderPaint)

    val feeds = records.count { it.activityType.equals("Feeding", ignoreCase = true) }
    val diapers = records.count { it.activityType.equals("Diaper", ignoreCase = true) }
    val sleep = records.count { it.activityType.equals("Sleep", ignoreCase = true) }

    val titlePaint = Paint().apply {
        color = Color.rgb(40, 40, 40)
        textSize = 9.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    canvas.drawText("Daily Newborn Care Output Metrics", 46f, yStart + 18f, titlePaint)

    val feedBadgePaint = Paint().apply { color = Color.rgb(255, 152, 0); style = Paint.Style.FILL }
    val diaperBadgePaint = Paint().apply { color = Color.rgb(0, 188, 212); style = Paint.Style.FILL }
    val sleepBadgePaint = Paint().apply { color = Color.rgb(103, 58, 183); style = Paint.Style.FILL }
    val badgeTextPaint = Paint().apply { color = Color.WHITE; textSize = 8.5f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }

    // Badges
    canvas.drawRoundRect(RectF(46f, yStart + 28f, 150f, yStart + 48f), 4f, 4f, feedBadgePaint)
    canvas.drawText("Feeds: $feeds", 62f, yStart + 42f, badgeTextPaint)

    canvas.drawRoundRect(RectF(165f, yStart + 28f, 275f, yStart + 48f), 4f, 4f, diaperBadgePaint)
    canvas.drawText("Diapers: $diapers", 182f, yStart + 42f, badgeTextPaint)

    canvas.drawRoundRect(RectF(290f, yStart + 28f, 395f, yStart + 48f), 4f, 4f, sleepBadgePaint)
    canvas.drawText("Sleep: $sleep logs", 305f, yStart + 42f, badgeTextPaint)

    pageManager.yPosition += 70f
}
