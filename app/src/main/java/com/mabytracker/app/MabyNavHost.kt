package com.mabytracker.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mabytracker.app.auth.AuthState
import com.mabytracker.app.auth.AuthViewModel
import com.mabytracker.app.auth.LoginScreen
import com.mabytracker.app.auth.RegisterScreen
import com.mabytracker.app.auth.ForgotPasswordScreen

@Composable
fun MabyNavHost(
    authViewModel: AuthViewModel,
    profileViewModel: com.mabytracker.app.profile.ProfileViewModel,
    appointmentViewModel: com.mabytracker.app.appointments.AppointmentViewModel,
    consultationViewModel: com.mabytracker.app.consultation.ConsultationViewModel,
    maternalHealthViewModel: com.mabytracker.app.maternalHealth.MaternalHealthViewModel,
    medViewModel: com.mabytracker.app.medicationContraction.MedicationContractionViewModel,
    newbornCareViewModel: com.mabytracker.app.newbornCare.NewbornCareViewModel,
    infantViewModel: com.mabytracker.app.infantDevelopment.InfantDevelopmentViewModel,
    reportViewModel: com.mabytracker.app.reports.ReportViewModel,
    settingsViewModel: com.mabytracker.app.settings.SettingsViewModel,
    startDestination: String = "login"
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define screens where the bottom bar should be hidden
    val hideBottomBarRoutes = listOf("login", "register", "forgot_password")
    val showBottomBar = currentRoute !in hideBottomBarRoutes

    // Wrap the entire app routing in the Scaffold
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                MabyBottomNavigation(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding) // Prevents content from being hidden behind the bottom bar
        ) {

            composable("login") {
                val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(uiState) {
                    if (uiState is AuthState.Success) {
                        navController.navigate("home") { popUpTo("login") { inclusive = true } }
                    }
                }
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate("register") },
                    onNavigateToForgotPassword = { navController.navigate("forgot_password") }
                )
            }

            composable("register") {
                val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(uiState) {
                    if (uiState is AuthState.Success) {
                        navController.navigate("home") { popUpTo("login") { inclusive = true } }
                    }
                }
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable("forgot_password") {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            // --- MAIN TABS ---

            composable("home") {
                HomeScreen(
                    navController = navController,
                    appointmentViewModel = appointmentViewModel,
                    medViewModel = medViewModel,
                    consultationViewModel = consultationViewModel,
                    newbornCareViewModel = newbornCareViewModel,
                    profileViewModel = profileViewModel
                )
            }

            composable("appointments") {
                com.mabytracker.app.appointments.AppointmentScreen(viewModel = appointmentViewModel)
            }

            composable("consultation") {
                com.mabytracker.app.consultation.ConsultationScreen(viewModel = consultationViewModel)
            }

            composable("tracker_hub") {
                com.mabytracker.app.tracker.TrackerHubScreen(navController = navController)
            }

            composable("reports") {
                com.mabytracker.app.reports.ReportScreen(viewModel = reportViewModel)
            }

            composable("settings") {
                com.mabytracker.app.settings.SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateToLogin = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // Temporary routes for Profile and Settings until we build the Settings tab
            composable("profiles") {
                com.mabytracker.app.profile.ProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateToMotherDetails = { navController.navigate("mother_details") },
                    onNavigateToBabyDetails = { babyId -> navController.navigate("baby_details/$babyId") },
                    onNavigateToAddBaby = { navController.navigate("add_baby") }
                )
            }

            composable("mother_details") {
                com.mabytracker.app.profile.MotherDetailScreen(
                    viewModel = profileViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("baby_details/{babyId}") { backStackEntry ->
                val babyId = backStackEntry.arguments?.getString("babyId")
                com.mabytracker.app.profile.BabyDetailScreen(
                    viewModel = profileViewModel,
                    babyId = babyId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("add_baby") {
                com.mabytracker.app.profile.BabyDetailScreen(
                    viewModel = profileViewModel,
                    babyId = null, // Null ID signifies a new entry
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // --- DRILL-DOWN SUB-SCREENS (Hidden from bottom bar, accessed via Tracker Hub) ---

            composable("fetal_kick_counter") {
                com.mabytracker.app.maternalHealth.FetalKickCounterScreen(viewModel = maternalHealthViewModel)
            }

            composable("maternal_health") {
                com.mabytracker.app.maternalHealth.MaternalHealthScreen(
                    maternalViewModel = maternalHealthViewModel,
                    profileViewModel = profileViewModel
                )
            }

            composable("medication_contraction") {
                com.mabytracker.app.medicationContraction.MedicationContractionScreen(viewModel = medViewModel)
            }

            composable("newborn_care") {
                com.mabytracker.app.newbornCare.NewbornCareScreen(viewModel = newbornCareViewModel)
            }

            composable("infant_development") {
                com.mabytracker.app.infantDevelopment.InfantDevelopmentScreen(
                    viewModel = infantViewModel,
                    profileViewModel = profileViewModel
                )
            }

            composable("vaccination_screen") {
                com.mabytracker.app.infantDevelopment.VaccinationScreen(
                    viewModel = infantViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}
