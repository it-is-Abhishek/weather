package com.weathersnap.ui.screens.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.model.City
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.usecase.GetWeatherUseCase
import com.weathersnap.domain.usecase.SearchCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WeatherUiState(
    val query: String = "",
    val suggestions: List<City> = emptyList(),
    val selectedWeather: Weather? = null,
    val isSearching: Boolean = false,
    val isLoadingWeather: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val searchCities: SearchCitiesUseCase,
    private val getWeather: GetWeatherUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var lastQuery = ""

    fun onQueryChanged(query: String) {
        _uiState.update {
            it.copy(query = query, selectedWeather = null, error = null)
        }
        searchJob?.cancel()

        if (query.trim().length <= 2) {
            _uiState.update { it.copy(suggestions = emptyList(), isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(400)
            val normalized = query.trim()
            if (normalized == lastQuery) return@launch
            lastQuery = normalized
            _uiState.update { it.copy(isSearching = true, error = null) }
            searchCities(normalized)
                .onSuccess { cities ->
                    _uiState.update { it.copy(suggestions = cities, isSearching = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            suggestions = emptyList(),
                            isSearching = false,
                            error = throwable.message ?: "Could not load city suggestions"
                        )
                    }
                }
        }
    }

    fun selectCity(city: City) {
        _uiState.update {
            it.copy(
                query = city.displayName,
                suggestions = emptyList(),
                isLoadingWeather = true,
                error = null
            )
        }
        viewModelScope.launch {
            getWeather(city)
                .onSuccess { weather ->
                    _uiState.update { it.copy(selectedWeather = weather, isLoadingWeather = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            selectedWeather = null,
                            isLoadingWeather = false,
                            error = throwable.message ?: "Could not load weather"
                        )
                    }
                }
        }
    }
}
