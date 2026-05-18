package com.weathersnap.domain.usecase

import com.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String) = repository.searchCities(query)
}
