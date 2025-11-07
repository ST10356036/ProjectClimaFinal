package com.example.projectclima.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "weather_data")
data class WeatherEntity(
    @PrimaryKey
    val city: String,

    @ColumnInfo(name = "weather_data")
    val weatherData: String,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
