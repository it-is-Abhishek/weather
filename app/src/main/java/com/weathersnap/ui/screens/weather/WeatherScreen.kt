package com.weathersnap.ui.screens.weather

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weathersnap.ui.components.EmptyState
import com.weathersnap.ui.components.ErrorState
import com.weathersnap.ui.components.LoadingState
import com.weathersnap.ui.components.SuggestionDropdown
import com.weathersnap.ui.components.WeatherCard

@Composable
fun WeatherScreen(
    onCreateReport: (String) -> Unit,
    onReportsClick: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("WeatherSnap", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("City") },
                supportingText = {
                    if (state.query.length <= 2) {
                        Text("Enter more than 2 letters to start city suggestions")
                    }
                },
                singleLine = true
            )

            SuggestionDropdown(
                suggestions = state.suggestions,
                visible = state.suggestions.isNotEmpty(),
                onCityClick = viewModel::selectCity
            )

            state.error?.let { ErrorState(it) }

            Crossfade(
                targetState = when {
                    state.isSearching -> "searching"
                    state.isLoadingWeather -> "weather"
                    state.selectedWeather != null -> "success"
                    state.query.length > 2 && state.suggestions.isEmpty() && !state.isSearching -> "empty"
                    else -> "idle"
                },
                label = "weather-state"
            ) { target ->
                when (target) {
                    "searching" -> LoadingState("Searching cities")
                    "weather" -> LoadingState("Loading weather")
                    "success" -> state.selectedWeather?.let { weather ->
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            WeatherCard(weather)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { onCreateReport(weather.toRouteJson()) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Create Report") }
                                OutlinedButton(onClick = onReportsClick, modifier = Modifier.weight(1f)) {
                                    Text("Reports")
                                }
                            }
                        }
                    }
                    "empty" -> EmptyState("No matching cities found")
                    else -> EmptyState("Search for a city to capture a weather report")
                }
            }
        }
    }
}

private fun com.weathersnap.domain.model.Weather.toRouteJson(): String =
    android.net.Uri.encode(com.google.gson.Gson().toJson(this))
