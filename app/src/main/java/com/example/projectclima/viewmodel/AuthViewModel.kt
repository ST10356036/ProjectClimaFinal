package com.example.projectclima.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectclima.data.AuthState
import com.example.projectclima.data.UserProfile
import com.example.projectclima.repository.AuthRepository
import com.example.projectclima.repository.UserRepository
import com.google.firebase.auth.AuthCredential
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<AuthState>()
    val loginResult: LiveData<AuthState> = _loginResult

    private val _registerResult = MutableLiveData<AuthState>()
    val registerResult: LiveData<AuthState> = _registerResult

    private val _googleSignInResult = MutableLiveData<AuthState>()
    val googleSignInResult: LiveData<AuthState> = _googleSignInResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = authRepository.login(email, password)
            _loginResult.value = result
            _isLoading.value = false

            // Create user profile after successful login
            if (result.isSuccess) {
                createUserProfileIfNeeded()
            }
        }
    }

    fun register(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = authRepository.register(email, password)
            _registerResult.value = result
            _isLoading.value = false

            // Create user profile after successful registration
            if (result.isSuccess) {
                createUserProfileIfNeeded()
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = authRepository.signInWithGoogle(idToken)
            _googleSignInResult.value = result
            _isLoading.value = false

            // Create user profile after successful Google sign-in
            if (result.isSuccess) {
                createUserProfileIfNeeded()
            }
        }
    }

    fun signInWithCredential(credential: AuthCredential) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = authRepository.signInWithCredential(credential)
            _googleSignInResult.value = result
            _isLoading.value = false

            // Create user profile after successful credential sign-in
            if (result.isSuccess) {
                createUserProfileIfNeeded()
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }

    fun getCurrentUserEmail(): String? {
        return authRepository.getCurrentUserEmail()
    }

    fun getCurrentUserId(): String? {
        return authRepository.getCurrentUserId()
    }

    private suspend fun createUserProfileIfNeeded() {
        val userId = authRepository.getCurrentUserId()
        val userEmail = authRepository.getCurrentUserEmail()

        if (userId != null && userEmail != null) {
            val existingProfile = userRepository.getUserProfile(userId)
            if (existingProfile.isFailure) {
                // Profile doesn't exist, create one
                val userProfile = UserProfile(
                    userId = userId,
                    email = userEmail,
                    displayName = authRepository.currentUser?.displayName ?: "User",
                    profileImageUrl = authRepository.currentUser?.photoUrl?.toString() ?: "",
                    preferredLanguage = "en",
                    temperatureUnit = "celsius",
                    locations = listOf("Durban,ZA"),
                    notificationEnabled = true
                )
                userRepository.saveUserProfile(userProfile)
            }
        }
    }
}