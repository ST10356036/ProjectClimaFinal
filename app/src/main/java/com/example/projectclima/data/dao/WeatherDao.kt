package com.example.projectclima.data.dao

import androidx.room.*
import com.example.projectclima.data.WeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherEntity)

    @Query("SELECT * FROM weather_data WHERE city = :city")
    suspend fun getWeather(city: String): WeatherEntity?

    @Query("SELECT * FROM weather_data ORDER BY timestamp DESC")
    fun getAllWeather(): Flow<List<WeatherEntity>>

    @Query("DELETE FROM weather_data WHERE city = :city")
    suspend fun deleteWeather(city: String)

    @Query("DELETE FROM weather_data WHERE timestamp < :timestamp")
    suspend fun deleteOldData(timestamp: Long)

    @Query("SELECT COUNT(*) FROM weather_data")
    suspend fun getCount(): Int
}