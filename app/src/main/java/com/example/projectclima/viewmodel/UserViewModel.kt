package com.example.projectclima.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectclima.data.UserProfile
import com.example.projectclima.repository.UserRepository
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userProfile = MutableLiveData<UserProfile>()
    val userProfile: LiveData<UserProfile> = _userProfile

    private val _saveResult = MutableLiveData<Boolean>()
    val saveResult: LiveData<Boolean> = _saveResult

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadUserProfile(userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = userRepository.getUserProfile(userId)
                if (result.isSuccess) {
                    _userProfile.value = result.getOrNull()
                } else {
                    _errorMessage.value = "Failed to load user profile: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error loading user profile: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveUserProfile(userProfile: UserProfile) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = userRepository.saveUserProfile(userProfile)
                if (result.isSuccess) {
                    _saveResult.value = true
                    _userProfile.value = userProfile
                } else {
                    _errorMessage.value = "Failed to save user profile: ${result.exceptionOrNull()?.message}"
                    _saveResult.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error saving user profile: ${e.message}"
                _saveResult.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateUserSettings(
        userId: String,
        language: String? = null,
        temperatureUnit: String? = null,
        notificationEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            try {
                val result = userRepository.updateUserSettings(
                    userId,
                    language,
                    temperatureUnit,
                    notificationEnabled
                )
                if (result.isSuccess) {
                    // Reload the profile to get updated data
                    loadUserProfile(userId)
                } else {
                    _errorMessage.value = "Failed to update settings: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error updating settings: ${e.message}"
            }
        }
    }

    fun addLocation(userId: String, location: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.addUserLocation(userId, location)
                if (result.isSuccess) {
                    loadUserProfile(userId)
                } else {
                    _errorMessage.value = "Failed to add location: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error adding location: ${e.message}"
            }
        }
    }

    fun removeLocation(userId: String, location: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.removeUserLocation(userId, location)
                if (result.isSuccess) {
                    loadUserProfile(userId)
                } else {
                    _errorMessage.value = "Failed to remove location: ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error removing location: ${e.message}"
            }
        }
    }
}