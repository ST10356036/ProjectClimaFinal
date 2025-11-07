package com.example.projectclima.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectclima.data.WeatherResponse
import com.example.projectclima.repository.OfflineWeatherRepository
import com.example.projectclima.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val offlineWeatherRepository: OfflineWeatherRepository
) : ViewModel() {

    private val _weatherData = MutableLiveData<WeatherResponse>()
    val weatherData: LiveData<WeatherResponse> = _weatherData

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isOfflineData = MutableLiveData<Boolean>()
    val isOfflineData: LiveData<Boolean> = _isOfflineData

    fun fetchWeather(city: String, apiKey: String, useCache: Boolean = true) {
        _isLoading.value = true
        _isOfflineData.value = false

        viewModelScope.launch {
            try {
                // First try to get cached data if allowed
                if (useCache) {
                    val cachedWeather = offlineWeatherRepository.getCachedWeather(city)
                    if (cachedWeather != null) {
                        _weatherData.value = cachedWeather
                        _isOfflineData.value = true
                        _isLoading.value = false
                        return@launch
                    }
                }

                // If no cache or cache disabled, fetch from network
                val response = weatherRepository.getWeather(city, apiKey)
                if (response.isSuccessful) {
                    val weather = response.body()
                    if (weather != null) {
                        _weatherData.value = weather
                        _isOfflineData.value = false
                        // Save to cache
                        offlineWeatherRepository.saveWeatherData(weather)
                    } else {
                        _errorMessage.value = "No weather data received"
                    }
                } else {
                    _errorMessage.value = "Error: ${response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"

                // If network fails, try to get cached data as fallback
                if (useCache) {
                    val cachedWeather = offlineWeatherRepository.getCachedWeather(city)
                    if (cachedWeather != null) {
                        _weatherData.value = cachedWeather
                        _isOfflineData.value = true
                    }
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun forceRefresh(city: String, apiKey: String) {
        fetchWeather(city, apiKey, useCache = false)
    }

    suspend fun isDataCached(city: String): Boolean {
        return offlineWeatherRepository.isDataAvailable(city)
    }
}