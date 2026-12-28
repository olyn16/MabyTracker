package com.mabytracker.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mabytracker.app.auth.AuthRepository
import com.mabytracker.app.auth.AuthViewModel
import com.mabytracker.app.notifications.NotificationHelper
import com.mabytracker.app.profile.ProfileViewModel
import com.mabytracker.app.ui.theme.MabyTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize notification channels and request permissions
        NotificationHelper.createNotificationChannels(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // 2. Initialize the Model (Database, Repository & Session)
        val database = MabyDatabase.getDatabase(this)
        val repository = AuthRepository(database.userDao())
        val sharedPrefs = getSharedPreferences("maby_prefs", MODE_PRIVATE)
        val sessionManager = com.mabytracker.app.auth.UserSessionManager(sharedPrefs)
        val startDestination = if (sessionManager.isLoggedIn) "home" else "login"

        // 3. Initialize the ViewModel using a Factory
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    return AuthViewModel(repository, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                    val profileRepo = com.mabytracker.app.profile.ProfileRepository(
                        database.userDao(),
                        database.babyDao()
                    )
                    return ProfileViewModel(profileRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.appointments.AppointmentViewModel::class.java)) {
                    val appointmentRepo = com.mabytracker.app.appointments.AppointmentRepository(database.appointmentDao())
                    return com.mabytracker.app.appointments.AppointmentViewModel(appointmentRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.consultation.ConsultationViewModel::class.java)) {
                    val consultationRepo = com.mabytracker.app.consultation.ConsultationRepository(database.consultationDao())
                    return com.mabytracker.app.consultation.ConsultationViewModel(consultationRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.maternalHealth.MaternalHealthViewModel::class.java)) {
                    val maternalHealthRepo = com.mabytracker.app.maternalHealth.MaternalHealthRepository(database.maternalHealthDao())
                    return com.mabytracker.app.maternalHealth.MaternalHealthViewModel(maternalHealthRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.medicationContraction.MedicationContractionViewModel::class.java)) {
                    val medRepo = com.mabytracker.app.medicationContraction.MedicationContractionRepository(database.medicationContractionDao())
                    return com.mabytracker.app.medicationContraction.MedicationContractionViewModel(medRepo, sessionManager, applicationContext) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.newbornCare.NewbornCareViewModel::class.java)) {
                    val newbornRepo = com.mabytracker.app.newbornCare.NewbornCareRepository(database.newbornCareDao())
                    return com.mabytracker.app.newbornCare.NewbornCareViewModel(newbornRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.infantDevelopment.InfantDevelopmentViewModel::class.java)) {
                    val infantRepo = com.mabytracker.app.infantDevelopment.InfantDevelopmentRepository(database.infantDevelopmentDao())
                    return com.mabytracker.app.infantDevelopment.InfantDevelopmentViewModel(infantRepo, sessionManager) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.reports.ReportViewModel::class.java)) {
                    val reportRepo = com.mabytracker.app.reports.ReportRepository(database.reportDao())
                    val profileRepo = com.mabytracker.app.profile.ProfileRepository(database.userDao(), database.babyDao())
                    val maternalRepo = com.mabytracker.app.maternalHealth.MaternalHealthRepository(database.maternalHealthDao())
                    val infantRepo = com.mabytracker.app.infantDevelopment.InfantDevelopmentRepository(database.infantDevelopmentDao())
                    val appointmentRepo = com.mabytracker.app.appointments.AppointmentRepository(database.appointmentDao())
                    val consultationRepo = com.mabytracker.app.consultation.ConsultationRepository(database.consultationDao())
                    val medContractionRepo = com.mabytracker.app.medicationContraction.MedicationContractionRepository(database.medicationContractionDao())
                    val newbornCareRepo = com.mabytracker.app.newbornCare.NewbornCareRepository(database.newbornCareDao())

                    return com.mabytracker.app.reports.ReportViewModel(
                        reportRepository = reportRepo,
                        profileRepo = profileRepo,
                        maternalHealthRepo = maternalRepo,
                        infantRepo = infantRepo,
                        appointmentRepo = appointmentRepo,
                        consultationRepo = consultationRepo,
                        medContractionRepo = medContractionRepo,
                        newbornCareRepo = newbornCareRepo,
                        sessionManager = sessionManager
                    ) as T
                }
                if (modelClass.isAssignableFrom(com.mabytracker.app.settings.SettingsViewModel::class.java)) {
                    return com.mabytracker.app.settings.SettingsViewModel(
                        application = application,
                        database = database,
                        sharedPreferences = sharedPrefs,
                        sessionManager = sessionManager
                    ) as T
                }

                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
        val authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]
        val profileViewModel = ViewModelProvider(this, factory)[ProfileViewModel::class.java]
        val appointmentViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.appointments.AppointmentViewModel::class.java]
        val consultationViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.consultation.ConsultationViewModel::class.java]
        val maternalHealthViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.maternalHealth.MaternalHealthViewModel::class.java]
        val medViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.medicationContraction.MedicationContractionViewModel::class.java]
        val newbornCareViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.newbornCare.NewbornCareViewModel::class.java]
        val infantViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.infantDevelopment.InfantDevelopmentViewModel::class.java]
        val reportViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.reports.ReportViewModel::class.java]
        val settingsViewModel = ViewModelProvider(this, factory)[com.mabytracker.app.settings.SettingsViewModel::class.java]

        // 4. Draw the View
        setContent {
            MabyTrackerTheme {
                MabyNavHost(
                    authViewModel = authViewModel,
                    profileViewModel = profileViewModel,
                    appointmentViewModel = appointmentViewModel,
                    consultationViewModel = consultationViewModel,
                    maternalHealthViewModel = maternalHealthViewModel,
                    medViewModel = medViewModel,
                    newbornCareViewModel = newbornCareViewModel,
                    infantViewModel = infantViewModel,
                    reportViewModel = reportViewModel,
                    settingsViewModel = settingsViewModel,
                    startDestination = startDestination
                )
            }
        }
    }
}
