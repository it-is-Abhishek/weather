package com.weathersnap

import com.weathersnap.utils.WeatherCodeMapper
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherCodeMapperTest {
    @Test
    fun mapsKnownWeatherCodes() {
        assertEquals("Clear sky", WeatherCodeMapper.conditionFor(0))
        assertEquals("Rain", WeatherCodeMapper.conditionFor(63))
        assertEquals("Thunderstorm with hail", WeatherCodeMapper.conditionFor(99))
    }

    @Test
    fun mapsUnknownWeatherCode() {
        assertEquals("Unknown", WeatherCodeMapper.conditionFor(-1))
    }
}
