package com.weathersnap.ui.screens.report

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.weathersnap.domain.model.ReportDraft
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.repository.ReportRepository
import com.weathersnap.utils.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportUiState(
    val draft: ReportDraft = ReportDraft(),
    val isRestoring: Boolean = true,
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val error: String? = null
) {
    val canSave: Boolean = draft.weather != null && draft.hasPhoto && !isSaving
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: ReportRepository,
    private val imageCompressor: ImageCompressor,
    private val gson: Gson,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        val routeWeather = savedStateHandle.get<String>("weatherJson")
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { gson.fromJson(Uri.decode(it), Weather::class.java) }.getOrNull() }
        restore(routeWeather)
    }

    private fun restore(routeWeather: Weather?) {
        viewModelScope.launch {
            val storedDraft = repository.loadDraft()
            val draft = when {
                storedDraft?.weather != null -> storedDraft
                routeWeather != null -> ReportDraft(weather = routeWeather)
                else -> storedDraft ?: ReportDraft()
            }
            _uiState.update { it.copy(draft = draft, isRestoring = false) }
            repository.saveDraft(draft)
        }
    }

    fun onNotesChanged(notes: String) {
        val draft = _uiState.value.draft.copy(notes = notes)
        _uiState.update { it.copy(draft = draft, error = null) }
        viewModelScope.launch { repository.saveDraft(draft) }
    }

    fun onPhotoCaptured(path: String) {
        if (path.isBlank() || path == _uiState.value.draft.imagePath) return
        viewModelScope.launch {
            runCatching {
                imageCompressor.compress(path)
            }.onSuccess { result ->
                val previous = _uiState.value.draft
                val draft = previous.copy(
                    imagePath = path,
                    compressedImagePath = result.compressedFilePath,
                    originalSizeBytes = result.originalBytes,
                    compressedSizeBytes = result.compressedBytes
                )
                repository.saveDraft(draft)
                _uiState.update { it.copy(draft = draft, error = null) }
            }.onFailure { throwable ->
                _uiState.update { it.copy(error = throwable.message ?: "Could not compress image") }
            }
        }
    }

    fun onPhotoProcessed(path: String, compressedPath: String, originalBytes: Long, compressedBytes: Long) {
        if (path.isBlank() || compressedPath.isBlank() || path == _uiState.value.draft.imagePath) return
        val draft = _uiState.value.draft.copy(
            imagePath = path,
            compressedImagePath = compressedPath,
            originalSizeBytes = originalBytes,
            compressedSizeBytes = compressedBytes
        )
        _uiState.update { it.copy(draft = draft, error = null) }
        viewModelScope.launch { repository.saveDraft(draft) }
    }

    fun saveReport() {
        val draft = _uiState.value.draft
        if (!_uiState.value.canSave) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            repository.saveReport(draft)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSaving = false, saveComplete = true, draft = ReportDraft())
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(isSaving = false, error = throwable.message ?: "Could not save report")
                    }
                }
        }
    }

    fun discardDraft() {
        viewModelScope.launch {
            repository.clearDraft(deleteFiles = true)
            _uiState.update { it.copy(draft = ReportDraft()) }
        }
    }
}
