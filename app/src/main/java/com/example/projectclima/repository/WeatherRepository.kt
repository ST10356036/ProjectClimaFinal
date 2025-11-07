package com.example.projectclima.repository

import com.example.projectclima.data.WeatherResponse
import com.example.projectclima.network.WeatherApiService
import retrofit2.Response

class WeatherRepository(private val apiService: WeatherApiService) {

    suspend fun getWeather(city: String, apiKey: String): Response<WeatherResponse> {
        return apiService.getWeather(city, apiKey)
    }
}