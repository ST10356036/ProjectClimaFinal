package com.example.projectclima.repository

import android.content.Context
import com.example.projectclima.data.WeatherEntity
import com.example.projectclima.data.WeatherResponse
import com.example.projectclima.database.WeatherDatabase
import com.example.projectclima.data.dao.WeatherDao
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class OfflineWeatherRepository(context: Context) {

    private val weatherDao: WeatherDao = WeatherDatabase.getInstance(context).weatherDao()
    private val gson = Gson()

    private companion object {
        const val CACHE_DURATION_HOURS = 2L // Cache data for 2 hours
    }

    suspend fun saveWeatherData(weatherResponse: WeatherResponse) {
        val weatherJson = gson.toJson(weatherResponse)
        val weatherEntity = WeatherEntity(
            city = weatherResponse.cityName,
            weatherData = weatherJson,
            timestamp = System.currentTimeMillis()
        )
        weatherDao.insertWeather(weatherEntity)

        // Clean up old data (older than 24 hours)
        val twentyFourHoursAgo = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24)
        weatherDao.deleteOldData(twentyFourHoursAgo)
    }

    suspend fun getCachedWeather(city: String): WeatherResponse? {
        val cachedData = weatherDao.getWeather(city) ?: return null

        // Check if cache is still valid
        val cacheExpiryTime = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(CACHE_DURATION_HOURS)
        if (cachedData.timestamp < cacheExpiryTime) {
            // Cache expired, delete it
            weatherDao.deleteWeather(city)
            return null
        }

        return try {
            gson.fromJson(cachedData.weatherData, WeatherResponse::class.java)
        } catch (e: Exception) {
            // If parsing fails, delete corrupted data
            weatherDao.deleteWeather(city)
            null
        }
    }

    fun getAllCachedWeather(): Flow<List<WeatherEntity>> {
        return weatherDao.getAllWeather()
    }

    suspend fun isDataAvailable(city: String): Boolean {
        return getCachedWeather(city) != null
    }

    suspend fun getCacheAge(city: String): Long? {
        val cachedData = weatherDao.getWeather(city) ?: return null
        return System.currentTimeMillis() - cachedData.timestamp
    }
}