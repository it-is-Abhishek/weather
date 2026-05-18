package com.weathersnap.data.remote.repository

import com.weathersnap.data.remote.api.WeatherApiService
import com.weathersnap.data.remote.mapper.toDomain
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.repository.WeatherRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApiService,
    private val ioDispatcher: CoroutineDispatcher
) : WeatherRepository {
    private val cityCache = mutableMapOf<String, List<City>>()

    override suspend fun searchCities(name: String): Result<List<City>> = withContext(ioDispatcher) {
        val normalized = name.trim().lowercase()
        if (normalized.length <= 2) return@withContext Result.success(emptyList())
        cityCache[normalized]?.let { return@withContext Result.success(it) }

        runCatching {
            api.searchCities(normalized)
                .results
                .mapNotNull { it.toDomain() }
                .distinctBy { "${it.name}-${it.country}-${it.latitude}-${it.longitude}" }
                .also { cityCache[normalized] = it }
        }
    }

    override suspend fun getWeather(city: City): Result<Weather> = withContext(ioDispatcher) {
        runCatching {
            api.getWeather(city.latitude, city.longitude).toDomain(city)
        }
    }
}
