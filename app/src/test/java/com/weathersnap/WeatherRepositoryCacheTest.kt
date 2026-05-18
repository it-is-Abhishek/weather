package com.weathersnap

import com.weathersnap.data.remote.api.WeatherApiService
import com.weathersnap.data.remote.dto.CityDto
import com.weathersnap.data.remote.dto.GeocodingResponse
import com.weathersnap.data.remote.dto.WeatherResponse
import com.weathersnap.data.remote.repository.WeatherRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherRepositoryCacheTest {
    @Test
    fun searchCitiesCachesNormalizedQuery() = runTest {
        val api = FakeWeatherApiService()
        val repository = WeatherRepositoryImpl(api, Dispatchers.Unconfined)

        repository.searchCities("London")
        repository.searchCities(" london ")

        assertEquals(1, api.searchCalls)
    }

    private class FakeWeatherApiService : WeatherApiService {
        var searchCalls = 0

        override suspend fun searchCities(
            name: String,
            count: Int,
            language: String,
            format: String
        ): GeocodingResponse {
            searchCalls++
            return GeocodingResponse(
                listOf(CityDto("London", "United Kingdom", 51.5072, -0.1276))
            )
        }

        override suspend fun getWeather(
            latitude: Double,
            longitude: Double,
            current: String,
            timezone: String
        ): WeatherResponse = WeatherResponse(current = null)
    }
}
