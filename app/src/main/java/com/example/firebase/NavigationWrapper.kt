package com.example.firebase

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.firebase.presentation.chat.ChatScreen
import com.example.firebase.presentation.chat.ChatViewModel
import com.example.firebase.presentation.homescreen.HomeScreen
import com.example.firebase.presentation.homescreen.HomeViewmodel
import com.example.firebase.presentation.initial.InitialScreen
import com.example.firebase.presentation.map.MapViewModel
import com.example.firebase.presentation.map.MusicMapScreen
import com.example.firebase.presentation.search.SearchMusicScreen
import com.example.firebase.presentation.search.SearchViewModel
import com.example.firebase.presentation.signup.SignupScreen
import com.example.firebase.presentation.sensors.SensorViewModel
import com.example.firebase.ui.auth.AuthViewModel
import com.example.firebase.presentation.login.LoginScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NavigationWrapper(
    navHostController: NavHostController,
    auth: FirebaseAuth,
    homeViewModel: HomeViewmodel,
    sensorViewModel: SensorViewModel
) {
    val start = if (auth.currentUser != null) "home" else "initial"

    NavHost(navHostController, startDestination = start) {

        composable("initial") {
            val authViewModel: AuthViewModel = viewModel()

            InitialScreen(
                authViewModel = authViewModel,
                navigateToLogin = { navHostController.navigate("Login") },
                navigateToSignUp = { navHostController.navigate("Signup") },
                onNavigateToMain = {
                    navHostController.navigate("home") {
                        popUpTo("initial") { inclusive = true }
                    }
                }
            )
        }

        composable("Login") {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToMain = {
                    navHostController.navigate("home") {
                        popUpTo("initial") { inclusive = true }
                    }
                }
            )
        }

        composable("Signup") {
            SignupScreen(auth)
        }

        composable("home") {
            HomeScreen(
                viewmodel = homeViewModel,
                navigateToMap = { navHostController.navigate("map") },
                navigateToChat = { navHostController.navigate("chat") },
                navigateToSearch = { navHostController.navigate("search") }
            )
        }


        composable("map") {
            val mapViewModel: MapViewModel = viewModel()
            MusicMapScreen(viewModel = mapViewModel)
        }

        composable("chat") {
            val chatViewModel: ChatViewModel = viewModel()
            val currentUserEmail = auth.currentUser?.email ?: "Anónimo"
            ChatScreen(
                viewModel = chatViewModel,
                userEmail = currentUserEmail,
                onBack = { navHostController.popBackStack() }
            )
        }

        composable("search") {
            val mapViewModel: MapViewModel = viewModel()
            val searchViewModel: SearchViewModel = viewModel()
            SearchMusicScreen(
                viewModel = searchViewModel,
                mapViewModel = mapViewModel
            )
        }
    }
}