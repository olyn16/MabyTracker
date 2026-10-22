package com.mabytracker.app.reports

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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

@Composable
fun ReportScreen(viewModel: ReportViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var reportName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(text = stringResource(id = R.string.title_clinic_report), style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // Document Generation Card
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select Timeframe: Last 30 Days", fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = reportName,
                    onValueChange = { reportName = it },
                    label = { Text(stringResource(id = R.string.prompt_report_name)) },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val endDate = System.currentTimeMillis()
                        val startDate = endDate - (30L * 24 * 60 * 60 * 1000) // 30 days ago
                        val fileName = "${reportName.ifBlank { "Report" }}_${System.currentTimeMillis()}.pdf"

                        viewModel.fetchReportDataAndSave(startDate, endDate, fileName) { summaryText ->
                            generatePdfNative(context, fileName, summaryText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isGenerating
                ) {
                    Text(if (uiState.isGenerating) stringResource(id = R.string.status_generating) else stringResource(id = R.string.action_generate_pdf))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // History List
        Text(text = stringResource(id = R.string.title_report_history), style = MaterialTheme.typography.titleLarge)
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.reportsHistory) { report ->
                val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(report.generationDate))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(report.fileName, fontWeight = FontWeight.Bold)
                            Text("Generated: $dateStr", style = MaterialTheme.typography.bodySmall)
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

// Android's Native PDF Engine
fun generatePdfNative(context: Context, fileName: String, contentText: String) {
    try {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size roughly
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            textSize = 16f
            color = android.graphics.Color.BLACK
        }

        // Draw text line by line
        var yPosition = 50f
        contentText.split("\n").forEach { line ->
            canvas.drawText(line, 50f, yPosition, paint)
            yPosition += 30f
        }

        pdfDocument.finishPage(page)

        // Save to device Downloads folder
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)
        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        Toast.makeText(context, "PDF saved to Downloads: $fileName", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to create PDF", Toast.LENGTH_SHORT).show()
    }
}