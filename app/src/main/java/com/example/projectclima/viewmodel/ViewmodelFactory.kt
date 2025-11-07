package com.example.projectclima.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.projectclima.repository.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class ViewModelFactory(
    private val context: Context,
    private val weatherRepository: WeatherRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val offlineWeatherRepository: OfflineWeatherRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WeatherViewModel::class.java) -> {
                WeatherViewModel(weatherRepository, offlineWeatherRepository) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository, userRepository) as T
            }
            modelClass.isAssignableFrom(UserViewModel::class.java) -> {
                UserViewModel(userRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory {
            return INSTANCE ?: synchronized(this) {
                val weatherRepository = WeatherRepository(
                    com.example.projectclima.network.RetrofitInstance.weatherApiService
                )
                val authRepository = AuthRepository(FirebaseAuth.getInstance())
                val userRepository = UserRepository(FirebaseFirestore.getInstance())
                val offlineWeatherRepository = OfflineWeatherRepository(context)

                val instance = ViewModelFactory(
                    context,
                    weatherRepository,
                    authRepository,
                    userRepository,
                    offlineWeatherRepository
                )
                INSTANCE = instance
                instance
            }
        }
    }
}