package com.mabytracker.app.profile

import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToMotherDetails: () -> Unit,
    onNavigateToBabyDetails: (String) -> Unit,
    onNavigateToAddBaby: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("My Profiles", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.DarkGray, modifier = Modifier.padding(bottom = 32.dp, top = 16.dp))

        // Mother Profile Card
        OutlinedCard(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clickable { onNavigateToMotherDetails() },
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                    val motherImageUri = uiState.mother?.profileImageUri
                    if (!motherImageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(Uri.parse(motherImageUri))
                                .crossfade(true)
                                .build(),
                            contentDescription = "Mother Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.Person, contentDescription = "Mother Icon", tint = Color.Gray, modifier = Modifier.size(40.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(uiState.motherName.ifBlank { "Mother" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(uiState.pregnancyStatus.ifBlank { "Tap to setup profile" }, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        }

        // Dynamic Baby Cards - This loops through the database and creates a card for every baby registered
        uiState.babies.forEach { baby ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clickable { onNavigateToBabyDetails(baby.id) },
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                        if (!baby.profileImageUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(Uri.parse(baby.profileImageUri))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Baby Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = "Baby Icon", tint = Color.Gray, modifier = Modifier.size(40.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(baby.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(baby.ageString, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add Baby Button
        OutlinedButton(
            onClick = { onNavigateToAddBaby() },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = MaterialTheme.shapes.small
        ) {
            Text("+ Add Baby Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
