package com.mabytracker.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Home Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // 1. Upcoming Appointments Card
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Upcoming Appointments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Clinic Visit: Nov 15, 09:00 AM", style = MaterialTheme.typography.bodyMedium)
                // We will connect this to the AppointmentViewModel later
            }
        }

        // 2. Active Medication Reminders Card
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Active Medications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Vitamin C - 08:00 AM", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // 3. My Questions (Consultation Checklist)
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("My Questions for Doctor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("• Ask about swelling\n• Iron supplement?", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}