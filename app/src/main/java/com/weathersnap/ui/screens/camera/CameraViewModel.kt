package com.weathersnap.ui.screens.camera

import androidx.lifecycle.ViewModel
import com.weathersnap.utils.CompressionResult
import com.weathersnap.utils.FileManager
import com.weathersnap.utils.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import javax.inject.Inject

data class CameraUiState(
    val isCapturing: Boolean = false,
    val imagePath: String? = null,
    val compressedPath: String? = null,
    val originalBytes: Long = 0L,
    val compressedBytes: Long = 0L,
    val error: String? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val fileManager: FileManager,
    private val imageCompressor: ImageCompressor
) : ViewModel() {
    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun createPhotoFile(): File = fileManager.createTempPhotoFile()

    fun markCapturing() {
        _uiState.update { it.copy(isCapturing = true, error = null) }
    }

    fun onCaptureSuccess(path: String) {
        runCatching { imageCompressor.compress(path) }
            .onSuccess { result: CompressionResult ->
                _uiState.update {
                    it.copy(
                        isCapturing = false,
                        imagePath = path,
                        compressedPath = result.compressedFilePath,
                        originalBytes = result.originalBytes,
                        compressedBytes = result.compressedBytes
                    )
                }
            }
            .onFailure { throwable ->
                _uiState.update {
                    it.copy(isCapturing = false, error = throwable.message ?: "Could not process photo")
                }
            }
    }

    fun onCaptureFailure(message: String) {
        _uiState.update { it.copy(isCapturing = false, error = message) }
    }
}
