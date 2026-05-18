package com.weathersnap.ui.screens.report

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weathersnap.ui.components.CompressionStatsCard
import com.weathersnap.ui.components.ErrorState
import com.weathersnap.ui.components.ImagePreviewCard
import com.weathersnap.ui.components.LoadingState
import com.weathersnap.ui.components.WeatherCard

@Composable
fun CreateReportScreen(
    capturedImagePath: String?,
    compressedImagePath: String?,
    originalBytes: Long,
    compressedBytes: Long,
    onCapturePhoto: () -> Unit,
    onSaved: () -> Unit,
    onDiscard: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(capturedImagePath) {
        if (!capturedImagePath.isNullOrBlank() && !compressedImagePath.isNullOrBlank()) {
            viewModel.onPhotoProcessed(capturedImagePath, compressedImagePath, originalBytes, compressedBytes)
        } else if (!capturedImagePath.isNullOrBlank()) {
            viewModel.onPhotoCaptured(capturedImagePath)
        }
    }
    LaunchedEffect(state.saveComplete) {
        if (state.saveComplete) onSaved()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isRestoring) {
                LoadingState("Restoring draft")
            } else {
                state.draft.weather?.let { WeatherCard(it) }

                ImagePreviewCard(state.draft.compressedImagePath ?: state.draft.imagePath)

                if (state.draft.originalSizeBytes > 0L) {
                    CompressionStatsCard(state.draft.originalSizeBytes, state.draft.compressedSizeBytes)
                }

                OutlinedTextField(
                    value = state.draft.notes,
                    onValueChange = viewModel::onNotesChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes") },
                    minLines = 4
                )

                state.error?.let { ErrorState(it) }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onCapturePhoto, modifier = Modifier.weight(1f)) {
                        Text("Capture Photo")
                    }
                    Button(
                        onClick = viewModel::saveReport,
                        enabled = state.canSave,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (state.isSaving) "Saving" else "Save Report")
                    }
                }
                OutlinedButton(
                    onClick = {
                        viewModel.discardDraft()
                        onDiscard()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Discard Draft")
                }
            }
        }
    }
}
