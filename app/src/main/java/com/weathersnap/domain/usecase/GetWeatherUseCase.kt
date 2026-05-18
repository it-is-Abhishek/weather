package com.weathersnap.domain.usecase

import com.weathersnap.domain.model.City
import com.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(city: City) = repository.getWeather(city)
}
