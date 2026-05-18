package com.weathersnap.data.local.entity

import com.google.gson.Gson
import com.weathersnap.domain.model.ReportDraft
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.model.WeatherReport

fun WeatherReportEntity.toDomain() = WeatherReport(
    id = id,
    cityName = cityName,
    temperature = temperature,
    condition = condition,
    humidity = humidity,
    pressure = pressure,
    windSpeed = windSpeed,
    notes = notes,
    imagePath = imagePath,
    compressedImagePath = compressedImagePath,
    originalSizeBytes = originalSizeBytes,
    compressedSizeBytes = compressedSizeBytes,
    timestamp = timestamp
)

fun ReportDraft.toReportEntity() = WeatherReportEntity(
    cityName = requireNotNull(weather).cityName,
    temperature = weather.temperature,
    condition = weather.condition,
    humidity = weather.humidity,
    pressure = weather.pressure,
    windSpeed = weather.windSpeed,
    notes = notes,
    imagePath = requireNotNull(imagePath),
    compressedImagePath = requireNotNull(compressedImagePath),
    originalSizeBytes = originalSizeBytes,
    compressedSizeBytes = compressedSizeBytes,
    timestamp = System.currentTimeMillis()
)

fun ReportDraft.toDraftEntity(gson: Gson) = ReportDraftEntity(
    weatherJson = weather?.let(gson::toJson),
    notes = notes,
    imagePath = imagePath,
    compressedImagePath = compressedImagePath,
    originalSizeBytes = originalSizeBytes,
    compressedSizeBytes = compressedSizeBytes,
    updatedAt = updatedAt
)

fun ReportDraftEntity.toDomain(gson: Gson) = ReportDraft(
    weather = weatherJson?.let { gson.fromJson(it, Weather::class.java) },
    notes = notes,
    imagePath = imagePath,
    compressedImagePath = compressedImagePath,
    originalSizeBytes = originalSizeBytes,
    compressedSizeBytes = compressedSizeBytes,
    updatedAt = updatedAt
)
