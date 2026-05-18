package com.weathersnap.domain.repository

import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather

interface WeatherRepository {
    suspend fun searchCities(name: String): Result<List<City>>
    suspend fun getWeather(city: City): Result<Weather>
}
