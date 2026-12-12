package com.mabytracker.app.tracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class TrackerMenuItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun TrackerHubScreen(navController: NavController) {
    var selectedTabIndex by rememberSaveable { mutableStateOf(0) } // 0 for Mother, 1 for Baby

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Toggle Switch
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                SegmentedButton(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("Mother", fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal)
                }
                SegmentedButton(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("Baby", fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }

        if (selectedTabIndex == 0) {
            MotherMenuGrid(navController)
        } else {
            BabyMenuGrid(navController)
        }
    }
}

@Composable
fun MotherMenuGrid(navController: NavController) {
    val menuItems = listOf(
        TrackerMenuItem("Contraction Timer", "medication_contraction", Icons.Default.Timer),
        TrackerMenuItem("Fetal Kick Counter", "fetal_kick_counter", Icons.Default.Favorite),
        TrackerMenuItem("Maternal Health", "maternal_health", Icons.Default.MedicalServices)
    )
    MenuGrid(menuItems, navController)
}

@Composable
fun BabyMenuGrid(navController: NavController) {
    val menuItems = listOf(
        TrackerMenuItem("Today's Care", "newborn_care", Icons.Default.ChildCare),
        TrackerMenuItem("Baby Growth", "infant_development", Icons.Default.MonitorWeight),
        TrackerMenuItem("Vaccinations", "vaccination_screen", Icons.Default.MedicalServices)
    )
    MenuGrid(menuItems, navController)
}

@Composable
fun MenuGrid(items: List<TrackerMenuItem>, navController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clickable { navController.navigate(item.route) },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }
}
