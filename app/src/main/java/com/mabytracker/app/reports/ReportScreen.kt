package com.mabytracker.app.reports

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.R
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
    var reportName by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(30) } // Default 30 days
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
        Text(text = stringResource(id = R.string.title_clinic_report), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(text = "Complementary Digital Health Book (Buku Kesihatan Ibu & Anak)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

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
                    Text(if (uiState.isLoading) "Gathering All Health Records..." else "Preview Complete Clinical Report")
                }
            }
        }

        // History List Header
        Text(text = stringResource(id = R.string.title_report_history), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Divider(modifier = Modifier.padding(vertical = 4.dp))

        if (uiState.reportsHistory.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                Text("No generated reports yet. Preview and export your first clinic report above.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                uiState.reportsHistory.forEach { report ->
                    val dateStr = SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault()).format(Date(report.generationDate))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(report.fileName, fontWeight = FontWeight.Bold)
                                Text("Generated: $dateStr", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.deleteReport(report.reportId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // Report Preview Dialog with Table-like Sections
    uiState.previewData?.let { preview ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissPreview() },
            title = { Text("Complete Clinical Report Preview", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("All sections are organized in tabular format for easy doctor review:", style = MaterialTheme.typography.bodySmall)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Report: ${preview.reportName}", fontWeight = FontWeight.Bold)
                            Text("Timeframe: $selectedLabel")
                            Divider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("• Maternal Kick Count Sessions: ${preview.kicksCount}")
                            Text("• Wellness & Symptom Logs: ${preview.wellnessCount}")
                            Text("• Growth Chart Measurements: ${preview.growthCount}")
                            Text("• Latest Weight: ${preview.latestWeight} | Height: ${preview.latestHeight}")
                            Text("• Vaccinations Administered: ${preview.vaccinationCount}")
                            Text("• Scheduled Appointments: ${preview.appointmentsCount}")
                            Text("• Doctor Questions & Notes: ${preview.consultationsCount}")
                        }
                    }

                    Text("Formatted Report Details (Table Layout):", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = preview.summaryText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.exportReport(preview) { summaryText ->
                            generatePdfNative(context, "${preview.reportName}.pdf", summaryText)
                        }
                    },
                    enabled = !uiState.isGenerating
                ) {
                    Text(if (uiState.isGenerating) stringResource(id = R.string.status_generating) else "Export & Save PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPreview() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Android's Native Multi-page PDF Engine for complete clinic booklets
fun generatePdfNative(context: Context, fileName: String, contentText: String) {
    try {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var paint = Paint().apply {
            textSize = 10f
            color = android.graphics.Color.BLACK
        }

        var yPosition = 40f
        var pageNumber = 1

        // Draw text line by line with automatic multi-page pagination
        contentText.split("\n").forEach { line ->
            if (yPosition > 800f) {
                pdfDocument.finishPage(page)
                pageNumber++
                val nextInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                page = pdfDocument.startPage(nextInfo)
                canvas = page.canvas
                paint = Paint().apply {
                    textSize = 10f
                    color = android.graphics.Color.BLACK
                }
                yPosition = 40f
            }
            canvas.drawText(line, 40f, yPosition, paint)
            yPosition += 16f
        }

        pdfDocument.finishPage(page)

        // Save to device Downloads folder
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        Toast.makeText(context, "Clinical PDF successfully saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to create PDF", Toast.LENGTH_SHORT).show()
    }
}
