package com.weathersnap.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SavedReportsUiState(
    val reports: List<WeatherReport> = emptyList()
)

@HiltViewModel
class SavedReportsViewModel @Inject constructor(
    repository: ReportRepository
) : ViewModel() {
    val uiState: StateFlow<SavedReportsUiState> = repository.getReports()
        .map { SavedReportsUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedReportsUiState())
}
