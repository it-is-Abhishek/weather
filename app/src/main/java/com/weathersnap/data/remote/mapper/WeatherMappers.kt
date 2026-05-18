package com.weathersnap.data.remote.mapper

import com.weathersnap.data.remote.dto.CityDto
import com.weathersnap.data.remote.dto.WeatherResponse
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.utils.WeatherCodeMapper

fun CityDto.toDomain(): City? {
    val safeName = name?.takeIf { it.isNotBlank() } ?: return null
    val safeCountry = country?.takeIf { it.isNotBlank() } ?: return null
    val safeLatitude = latitude ?: return null
    val safeLongitude = longitude ?: return null
    return City(
        name = safeName,
        country = safeCountry,
        latitude = safeLatitude,
        longitude = safeLongitude
    )
}

fun WeatherResponse.toDomain(city: City): Weather {
    val currentWeather = requireNotNull(current) { "Missing current weather" }
    return Weather(
        cityName = city.displayName,
        temperature = currentWeather.temperature ?: 0.0,
        condition = WeatherCodeMapper.conditionFor(currentWeather.weatherCode ?: -1),
        humidity = currentWeather.humidity ?: 0,
        pressure = currentWeather.pressure ?: 0.0,
        windSpeed = currentWeather.windSpeed ?: 0.0,
        latitude = city.latitude,
        longitude = city.longitude
    )
}
