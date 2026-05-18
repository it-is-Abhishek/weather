package com.weathersnap.ui.screens.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weathersnap.ui.components.CompressionStatsCard
import com.weathersnap.ui.components.ErrorState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onPhotoReady: (String, String, Long, Long) -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    val imageCapture = remember { ImageCapture.Builder().build() }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(state.imagePath, state.compressedPath) {
        val imagePath = state.imagePath
        val compressedPath = state.compressedPath
        if (!imagePath.isNullOrBlank() && !compressedPath.isNullOrBlank()) {
            onPhotoReady(imagePath, compressedPath, state.originalBytes, state.compressedBytes)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Camera") },
                actions = { OutlinedButton(onClick = onClose) { Text("Close") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (hasPermission) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).also { previewView ->
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageCapture
                                )
                            }, ContextCompat.getMainExecutor(ctx))
                        }
                    },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                state.error?.let { ErrorState(it, Modifier.padding(horizontal = 16.dp)) }
                if (state.originalBytes > 0L) {
                    CompressionStatsCard(state.originalBytes, state.compressedBytes, Modifier.padding(horizontal = 16.dp))
                }
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            val file = viewModel.createPhotoFile()
                            val output = ImageCapture.OutputFileOptions.Builder(file).build()
                            viewModel.markCapturing()
                            imageCapture.takePicture(
                                output,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        viewModel.onCaptureSuccess(file.absolutePath)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        viewModel.onCaptureFailure(exception.message ?: "Capture failed")
                                    }
                                }
                            )
                        },
                        enabled = !state.isCapturing,
                        modifier = Modifier.weight(1f)
                    ) { Text(if (state.isCapturing) "Capturing" else "Capture") }
                    OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Close") }
                }
            } else {
                Box(Modifier.fillMaxSize().padding(24.dp)) {
                    Text("Camera permission is required to capture report photos.")
                }
            }
        }
    }
}
