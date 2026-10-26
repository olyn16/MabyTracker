package com.mabytracker.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CheckCircle // Softer alternative to the bullseye
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun MabyBottomNavigation(navController: NavController) {
    val items = listOf(
        BottomNavItem("Home", "home", Icons.Default.Home),
        BottomNavItem("Profile", "profiles", Icons.Default.Person),
        BottomNavItem("Tracker", "tracker_hub", Icons.Default.CheckCircle),
        BottomNavItem("Reports", "reports", Icons.Default.List),
        BottomNavItem("Settings", "settings", Icons.Default.Settings)
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { item ->
            val isSelected = when (item.route) {
                "home" -> currentRoute == "home"
                "profiles" -> currentRoute == "profiles" || currentRoute == "mother_details" || currentRoute?.startsWith("baby_details") == true || currentRoute == "add_baby"
                "tracker_hub" -> currentRoute == "tracker_hub" || currentRoute == "maternal_health" || currentRoute == "medication_contraction" || currentRoute == "newborn_care" || currentRoute == "infant_development"
                "reports" -> currentRoute == "reports"
                "settings" -> currentRoute == "settings"
                else -> currentRoute == item.route
            }

            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // Pop up to the start destination to prevent a massive backstack of tabs
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

data class BottomNavItem(val title: String, val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)