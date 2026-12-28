package com.mabytracker.app.infantDevelopment

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.profile.ProfileViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InfantDevelopmentScreen(
    viewModel: InfantDevelopmentViewModel,
    profileViewModel: ProfileViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val baby = profileState.babyEntities.firstOrNull()
    val babyName = baby?.name ?: "Baby Profile (None)"
    val babyKey = baby?.babyId ?: "no_baby"

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var headCircumference by remember { mutableStateOf("") }
    var growthInputError by remember { mutableStateOf<String?>(null) }
    var showInvalidNumberAlert by remember { mutableStateOf(false) }

    var showAddMilestoneDialog by remember { mutableStateOf(false) }
    var newMilestoneTitle by remember { mutableStateOf("") }
    var newMilestoneCategory by remember { mutableStateOf("") }

    val latestRecord = uiState.growthRecords.lastOrNull()
    val displayWeight = latestRecord?.weightKg?.let { "$it kg" } ?: baby?.birthWeightKg?.let { "$it kg" } ?: "---"
    val displayHeight = latestRecord?.heightCm?.let { "$it cm" } ?: baby?.birthLengthCm?.let { "$it cm" } ?: "---"
    val displayHead = latestRecord?.headCircumferenceCm?.let { "$it cm" } ?: baby?.birthHeadCircumferenceCm?.let { "$it cm" } ?: "---"

    val milestonePrefs = remember(context) {
        context.getSharedPreferences("maby_milestones_prefs", Context.MODE_PRIVATE)
    }
    val milestoneDateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val defaultMilestones = remember {
        listOf(
            MilestoneItem("First Smile", "Social & Emotional development", "", false, isCustom = false),
            MilestoneItem("Holding head up", "Physical development", "", false, isCustom = false),
            MilestoneItem("Rolling over", "Physical development", "", false, isCustom = false),
            MilestoneItem("Cooing & making sounds", "Language & Communication", "", false, isCustom = false),
            MilestoneItem("Reaching for toys", "Cognitive development", "", false, isCustom = false),
            MilestoneItem("Sitting without support", "Physical development", "", false, isCustom = false)
        )
    }

    var milestones by remember(babyKey) {
        mutableStateOf(loadMilestonesForBaby(milestonePrefs, babyKey, defaultMilestones))
    }

    val achievedCount = milestones.count { it.achieved }
    val totalCount = milestones.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Baby Name Header
        Text(
            text = babyName,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (baby == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("No Baby Profile Created Yet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Please go to the Profile tab to add your baby's profile. Growth measurements will reflect once created.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Summary Metric Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedCard(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Weight", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text(displayWeight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            OutlinedCard(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Height", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text(displayHeight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            OutlinedCard(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Head Circ.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text(displayHead, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Growth Chart Card
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Growth Trend Chart (Weight)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                val weights = uiState.growthRecords.mapNotNull { it.weightKg }.ifEmpty { listOfNotNull(baby?.birthWeightKg) }
                val primaryColor = MaterialTheme.colorScheme.primary

                if (weights.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No weight measurements logged yet. Enter measurements below to update the chart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                } else {
                    val maxWeight = (weights.maxOrNull() ?: 10f).coerceAtLeast(5f)
                    Canvas(modifier = Modifier.fillMaxWidth().height(140.dp).padding(8.dp)) {
                        val barWidth = size.width / (weights.size * 2).coerceAtLeast(4)

                        weights.forEachIndexed { index, weightValue ->
                            val barHeight = (weightValue / maxWeight) * size.height
                            val xOffset = (index * 2 * barWidth) + (barWidth / 2)
                            val yOffset = size.height - barHeight

                            drawRoundRect(
                                color = primaryColor,
                                topLeft = Offset(xOffset, yOffset),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(4.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        // Growth Entry Card
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log New Growth Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = {
                            weight = it
                            growthInputError = null
                        },
                        label = { Text("Weight (kg)") },
                        placeholder = { Text("e.g. 5.4") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = height,
                        onValueChange = {
                            height = it
                            growthInputError = null
                        },
                        label = { Text("Height (cm)") },
                        placeholder = { Text("e.g. 60.5") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = headCircumference,
                    onValueChange = {
                        headCircumference = it
                        growthInputError = null
                    },
                    label = { Text("Head Circumference (cm)") },
                    placeholder = { Text("e.g. 40.0") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (growthInputError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = growthInputError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val trimmedWeight = weight.trim()
                        val trimmedHeight = height.trim()
                        val trimmedHead = headCircumference.trim()

                        val isWeightInvalid = trimmedWeight.isNotEmpty() && (trimmedWeight.toFloatOrNull()?.let { it <= 0f } ?: true)
                        val isHeightInvalid = trimmedHeight.isNotEmpty() && (trimmedHeight.toFloatOrNull()?.let { it <= 0f } ?: true)
                        val isHeadInvalid = trimmedHead.isNotEmpty() && (trimmedHead.toFloatOrNull()?.let { it <= 0f } ?: true)

                        if (trimmedWeight.isEmpty() && trimmedHeight.isEmpty() && trimmedHead.isEmpty()) {
                            growthInputError = "Please enter a valid number"
                            showInvalidNumberAlert = true
                            return@Button
                        }

                        if (isWeightInvalid || isHeightInvalid || isHeadInvalid) {
                            growthInputError = "Please enter a valid number"
                            showInvalidNumberAlert = true
                            return@Button
                        }

                        growthInputError = null
                        viewModel.addGrowthRecord(trimmedWeight, trimmedHeight, trimmedHead)
                        weight = ""
                        height = ""
                        headCircumference = ""
                        Toast.makeText(
                            context,
                            "Growth measurement saved & chart updated!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = baby != null
                ) {
                    Text("Log Measurements & Update Chart", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Milestones Card
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Milestones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$achievedCount of $totalCount achieved", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                newMilestoneTitle = ""
                                newMilestoneCategory = ""
                                showAddMilestoneDialog = true
                            },
                            enabled = baby != null,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Milestone", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { if (totalCount > 0) achievedCount.toFloat() / totalCount.toFloat() else 0f },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.LightGray.copy(alpha = 0.4f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                milestones.forEachIndexed { index, milestone ->
                    if (index > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.3f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = milestone.achieved,
                                enabled = baby != null,
                                onCheckedChange = { checked ->
                                    val updated = milestones.toMutableList().also {
                                        it[index] = milestone.copy(
                                            achieved = checked,
                                            date = if (checked) milestoneDateFormatter.format(Date()) else ""
                                        )
                                    }
                                    milestones = updated
                                    saveMilestonesForBaby(milestonePrefs, babyKey, updated)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(milestone.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(milestone.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (milestone.date.isNotBlank()) {
                                Text(milestone.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Medium)
                            }
                            if (milestone.isCustom) {
                                IconButton(
                                    onClick = {
                                        val updated = milestones.toMutableList().apply { removeAt(index) }
                                        milestones = updated
                                        saveMilestonesForBaby(milestonePrefs, babyKey, updated)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Milestone", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInvalidNumberAlert) {
        AlertDialog(
            onDismissRequest = { showInvalidNumberAlert = false },
            title = { Text("Invalid Input", fontWeight = FontWeight.Bold) },
            text = { Text("Please enter a valid number") },
            confirmButton = {
                TextButton(onClick = { showInvalidNumberAlert = false }) {
                    Text("OK")
                }
            }
        )
    }

    if (showAddMilestoneDialog) {
        AlertDialog(
            onDismissRequest = { showAddMilestoneDialog = false },
            title = { Text("Add Milestone", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newMilestoneTitle,
                        onValueChange = { newMilestoneTitle = it },
                        label = { Text("Milestone Title") },
                        placeholder = { Text("e.g. First word") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newMilestoneCategory,
                        onValueChange = { newMilestoneCategory = it },
                        label = { Text("Category (optional)") },
                        placeholder = { Text("e.g. Language & Communication") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newItem = MilestoneItem(
                            title = newMilestoneTitle.trim(),
                            category = newMilestoneCategory.trim().ifBlank { "Custom milestone" },
                            date = "",
                            achieved = false,
                            isCustom = true
                        )
                        val updated = milestones + newItem
                        milestones = updated
                        saveMilestonesForBaby(milestonePrefs, babyKey, updated)
                        showAddMilestoneDialog = false
                    },
                    enabled = newMilestoneTitle.isNotBlank()
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMilestoneDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private data class MilestoneItem(
    val title: String,
    val category: String,
    val date: String,
    val achieved: Boolean,
    val isCustom: Boolean
)

private fun saveMilestonesForBaby(
    prefs: android.content.SharedPreferences,
    babyKey: String,
    items: List<MilestoneItem>
) {
    val serialized = items.joinToString("\n") { item ->
        val safeTitle = item.title.replace("|", "/").replace("\n", " ")
        val safeCategory = item.category.replace("|", "/").replace("\n", " ")
        val safeDate = item.date.replace("|", "/").replace("\n", " ")
        "$safeTitle|$safeCategory|$safeDate|${item.achieved}|${item.isCustom}"
    }
    prefs.edit().putString("milestones_$babyKey", serialized).apply()
}

private fun loadMilestonesForBaby(
    prefs: android.content.SharedPreferences,
    babyKey: String,
    defaults: List<MilestoneItem>
): List<MilestoneItem> {
    val raw = prefs.getString("milestones_$babyKey", null) ?: return defaults
    if (raw.isBlank()) return defaults
    val parsed = raw.lines().mapNotNull { line ->
        val parts = line.split("|")
        if (parts.size >= 5) {
            MilestoneItem(
                title = parts[0],
                category = parts[1],
                date = parts[2],
                achieved = parts[3].toBooleanStrictOrNull() ?: false,
                isCustom = parts[4].toBooleanStrictOrNull() ?: false
            )
        } else null
    }
    return parsed.ifEmpty { defaults }
}
