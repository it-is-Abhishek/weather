package com.weathersnap.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Weather(
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val pressure: Double,
    val windSpeed: Double,
    val latitude: Double,
    val longitude: Double,
    val capturedAtMillis: Long = System.currentTimeMillis()
) : Parcelable
