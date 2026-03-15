package com.example.firebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.firebase.presentation.homescreen.HomeViewmodel
import com.example.firebase.presentation.sensors.SensorViewModel
import com.example.firebase.ui.theme.FirebaseTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = Firebase.auth

        val sensorViewModel = SensorViewModel(applicationContext)

        setContent {
            FirebaseTheme(darkTheme = sensorViewModel.isDarkMode) {
                val navController = rememberNavController()
                val homeViewModel: HomeViewmodel = viewModel()
                NavigationWrapper(
                    navHostController = navController,
                    auth = auth,
                    homeViewModel = homeViewModel,
                    sensorViewModel = sensorViewModel
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if (currentUser != null) {
        }
    }
}



