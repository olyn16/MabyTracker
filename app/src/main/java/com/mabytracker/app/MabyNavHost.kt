package com.mabytracker.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mabytracker.app.auth.AuthViewModel
import com.mabytracker.app.auth.LoginScreen
import com.mabytracker.app.auth.RegisterScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mabytracker.app.medicationContraction.MedicationContractionViewModel
import com.mabytracker.app.reports.ReportViewModel

@Composable
fun MabyNavHost(
    authViewModel: AuthViewModel,
    profileViewModel: com.mabytracker.app.profile.ProfileViewModel,
    appointmentViewModel: com.mabytracker.app.appointments.AppointmentViewModel,
    consultationViewModel: com.mabytracker.app.consultation.ConsultationViewModel,
    maternalHealthViewModel: com.mabytracker.app.maternalHealth.MaternalHealthViewModel,
    medViewModel: MedicationContractionViewModel,
    newbornCareViewModel: com.mabytracker.app.newbornCare.NewbornCareViewModel,
    infantViewModel: com.mabytracker.app.infantDevelopment.InfantDevelopmentViewModel,
    reportViewModel: ReportViewModel
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
            if (uiState is com.mabytracker.app.auth.AuthState.Success) {
                LaunchedEffect(Unit) {
                    navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                }
            }
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate("register")},
                onNavigateToForgotPassword = {navController.navigate("forgot_password")}
            )
        }

        composable("register") {
            val uiState = authViewModel.uiState.collectAsStateWithLifecycle().value
            if (uiState is com.mabytracker.app.auth.AuthState.Success) {
                LaunchedEffect(Unit) {
                    navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                }
            }
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    // popBackStack removes the register screen from history so hitting the back button doesn't trap the user
                    navController.popBackStack()
                }
            )
        }
        composable("forgot_password") {
            com.mabytracker.app.auth.ForgotPasswordScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() } // Pops back to the login screen
            )
        }

        composable("dashboard") {
            DashboardScreen(navController = navController)
        }

        composable("profiles") {
            com.mabytracker.app.profile.ProfileScreen(viewModel = profileViewModel,navController = navController)
        }

        composable("appointments") {
            com.mabytracker.app.appointments.AppointmentScreen(viewModel = appointmentViewModel)
        }

        composable("consultation") {
            com.mabytracker.app.consultation.ConsultationScreen(viewModel = consultationViewModel)
        }

        composable("maternal_health") {
            com.mabytracker.app.maternalHealth.MaternalHealthScreen(viewModel = maternalHealthViewModel)
        }

        composable("medication_contraction") {
            com.mabytracker.app.medicationContraction.MedicationContractionScreen(viewModel = medViewModel)
        }
        composable("newborn_care") {
            com.mabytracker.app.newbornCare.NewbornCareScreen(viewModel = newbornCareViewModel)
        }
        composable("infant_development") {
            com.mabytracker.app.infantDevelopment.InfantDevelopmentScreen(viewModel = infantViewModel)
        }
        composable("reports") {
            com.mabytracker.app.reports.ReportScreen(viewModel = reportViewModel)
        }
        composable("tracker_hub") {
            com.mabytracker.app.tracker.TrackerHubScreen(navController = navController)
        }
    }
}