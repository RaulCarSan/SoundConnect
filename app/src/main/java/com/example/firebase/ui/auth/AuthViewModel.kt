package com.example.firebase.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var isLoading by mutableStateOf(false)
    var authError by mutableStateOf<String?>(null)
    var currentUser by mutableStateOf<FirebaseUser?>(repository.getCurrentUser())

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.loginWithEmail(email, password)
            if (result.isSuccess) {
                currentUser = result.getOrNull()
                onSuccess()
            } else {
                authError = result.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }

    fun signInWithGoogle(idToken: String, onNavigateToMain: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.signInWithGoogle(idToken)
            if (result.isSuccess) {
                currentUser = result.getOrNull()
                onNavigateToMain()
            } else {
                authError = result.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }
}