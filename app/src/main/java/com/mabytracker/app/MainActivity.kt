package com.mabytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mabytracker.app.auth.AuthRepository
import com.mabytracker.app.auth.AuthViewModel
import com.mabytracker.app.auth.LoginScreen
import com.mabytracker.app.ui.theme.MabyTrackerTheme
import com.mabytracker.app.auth.RegisterScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Initialize the Model (Database & Repository)
        val database = MabyDatabase.getDatabase(this)
        val repository = AuthRepository(database.userDao())

        // 2. Initialize the ViewModel using a Factory
        // Because our ViewModel requires a Repository in its constructor, we have to tell Android how to build it.
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(repository) as T
            }
        }
        val authViewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        // 3. Draw the View
        setContent {
            MabyTrackerTheme {
                // Pass the ViewModel into your Compose screen
                MabyNavHost(authViewModel = authViewModel)
            }
        }
    }
}