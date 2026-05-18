package com.weathersnap.domain.model

data class WeatherReport(
    val id: Long,
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val pressure: Double,
    val windSpeed: Double,
    val notes: String,
    val imagePath: String,
    val compressedImagePath: String,
    val originalSizeBytes: Long,
    val compressedSizeBytes: Long,
    val timestamp: Long
)
