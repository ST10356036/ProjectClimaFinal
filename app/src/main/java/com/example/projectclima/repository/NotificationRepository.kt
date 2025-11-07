package com.example.projectclima.repository

import android.content.Context
import android.util.Log
import com.example.projectclima.R
import com.example.projectclima.data.WeatherResponse
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class NotificationRepository(private val context: Context) {

    companion object {
        private const val TAG = "NotificationRepository"
        const val WEATHER_ALERTS_TOPIC = "weather_alerts"
    }

    suspend fun subscribeToWeatherAlerts() {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(WEATHER_ALERTS_TOPIC).await()
            Log.d(TAG, "Subscribed to weather alerts topic")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to subscribe to weather alerts", e)
        }
    }

    suspend fun unsubscribeFromWeatherAlerts() {
        try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(WEATHER_ALERTS_TOPIC).await()
            Log.d(TAG, "Unsubscribed from weather alerts topic")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unsubscribe from weather alerts", e)
        }
    }

    suspend fun getFCMToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get FCM token", e)
            null
        }
    }

    fun shouldSendWeatherNotification(weather: WeatherResponse): Boolean {
        // Send notification for extreme weather conditions
        return when {
            weather.weather.any { it.main == "Thunderstorm" } -> true
            weather.weather.any { it.main == "Rain" } && weather.main.temperature < 10 -> true
            weather.main.temperature > 35 -> true // Heat wave
            weather.wind.speed > 15 -> true // Strong winds
            else -> false
        }
    }

    fun getWeatherAlertMessage(weather: WeatherResponse): String {
        return when {
            weather.weather.any { it.main == "Thunderstorm" } ->
                context.getString(R.string.weather_alert_title) + ": Thunderstorm warning!"
            weather.weather.any { it.main == "Rain" } && weather.main.temperature < 10 ->
                context.getString(R.string.weather_alert_title) + ": Cold rain expected!"
            weather.main.temperature > 35 ->
                context.getString(R.string.weather_alert_title) + ": Heat wave warning!"
            weather.wind.speed > 15 ->
                context.getString(R.string.weather_alert_title) + ": Strong winds expected!"
            else -> context.getString(R.string.daily_weather_update)
        }
    }
}