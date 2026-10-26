package com.mabytracker.app.infantDevelopment

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mabytracker.app.profile.ProfileViewModel

@Composable
fun InfantDevelopmentScreen(
    viewModel: InfantDevelopmentViewModel,
    profileViewModel: ProfileViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val baby = profileState.babyEntities.firstOrNull()
    val babyName = baby?.name ?: "Baby Profile (None)"

    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var headCircumference by remember { mutableStateOf("") }

    val latestRecord = uiState.growthRecords.lastOrNull()
    val displayWeight = latestRecord?.weightKg?.let { "$it kg" } ?: baby?.birthWeightKg?.let { "$it kg" } ?: "---"
    val displayHeight = latestRecord?.heightCm?.let { "$it cm" } ?: baby?.birthLengthCm?.let { "$it cm" } ?: "---"
    val displayHead = latestRecord?.headCircumferenceCm?.let { "$it cm" } ?: baby?.birthHeadCircumferenceCm?.let { "$it cm" } ?: "---"

    // Milestones data
    data class Milestone(val title: String, val category: String, val date: String, var achieved: Boolean)
    var milestones by remember {
        mutableStateOf(
            listOf(
                Milestone("First Smile", "Social & Emotional development", "Jan 12", true),
                Milestone("Holding head up", "Physical development", "Feb 05", true),
                Milestone("Rolling over", "Physical development", "", false),
                Milestone("Cooing & making sounds", "Language & Communication", "", false),
                Milestone("Reaching for toys", "Cognitive development", "", false),
                Milestone("Sitting without support", "Physical development", "", false)
            )
        )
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

        // Summary Metric Cards (3 metrics: Weight, Height, Head Circ.)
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

        // Growth Chart Card (Visible upon logging/entries)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Growth Trend Chart (Weight)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                val weights = uiState.growthRecords.mapNotNull { it.weightKg }.ifEmpty { listOf(baby?.birthWeightKg ?: 3.0f) }
                val maxWeight = (weights.maxOrNull() ?: 10f).coerceAtLeast(5f)
                val primaryColor = MaterialTheme.colorScheme.primary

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

        // Growth Entry Card (Cleaned up: no redundant blood type or profile info)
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
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") }, modifier = Modifier.weight(1f), singleLine = true)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = headCircumference,
                    onValueChange = { headCircumference = it },
                    label = { Text("Head Circumference (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (weight.isNotBlank() || height.isNotBlank() || headCircumference.isNotBlank()) {
                            viewModel.addGrowthRecord(weight, height, headCircumference)
                            weight = ""
                            height = ""
                            headCircumference = ""
                        }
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
                    Text("$achievedCount of $totalCount achieved", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { achievedCount.toFloat() / totalCount.toFloat() },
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
                                onCheckedChange = { checked ->
                                    milestones = milestones.toMutableList().also {
                                        it[index] = milestone.copy(achieved = checked, date = if (checked) "Today" else "")
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(milestone.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(milestone.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                        if (milestone.date.isNotBlank()) {
                            Text(milestone.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
