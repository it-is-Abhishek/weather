package com.weathersnap.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weathersnap.ui.screens.camera.CameraScreen
import com.weathersnap.ui.screens.report.CreateReportScreen
import com.weathersnap.ui.screens.saved.SavedReportsScreen
import com.weathersnap.ui.screens.weather.WeatherScreen

@Composable
fun WeatherSnapNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.Weather,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None }
    ) {
        composable(Routes.Weather) {
            WeatherScreen(
                onCreateReport = { weatherJson ->
                    navController.navigate(Routes.createReport(weatherJson))
                },
                onReportsClick = { navController.navigate(Routes.SavedReports) }
            )
        }
        composable(
            route = "${Routes.CreateReport}/{weatherJson}",
            arguments = listOf(navArgument("weatherJson") { type = NavType.StringType })
        ) { entry ->
            val capturedImagePath by entry.savedStateHandle
                .getStateFlow("captured_image_path", "")
                .collectAsStateWithLifecycle()
            val compressedImagePath by entry.savedStateHandle
                .getStateFlow("compressed_image_path", "")
                .collectAsStateWithLifecycle()
            val originalBytes by entry.savedStateHandle
                .getStateFlow("original_bytes", 0L)
                .collectAsStateWithLifecycle()
            val compressedBytes by entry.savedStateHandle
                .getStateFlow("compressed_bytes", 0L)
                .collectAsStateWithLifecycle()

            CreateReportScreen(
                capturedImagePath = capturedImagePath,
                compressedImagePath = compressedImagePath,
                originalBytes = originalBytes,
                compressedBytes = compressedBytes,
                onCapturePhoto = { navController.navigate(Routes.Camera) },
                onSaved = {
                    navController.popBackStack(Routes.Weather, inclusive = false)
                },
                onDiscard = {
                    navController.popBackStack(Routes.Weather, inclusive = false)
                }
            )
        }
        composable(Routes.Camera) {
            CameraScreen(
                onClose = { navController.popBackStack() },
                onPhotoReady = { imagePath, compressedPath, originalBytes, compressedBytes ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set("captured_image_path", imagePath)
                        set("compressed_image_path", compressedPath)
                        set("original_bytes", originalBytes)
                        set("compressed_bytes", compressedBytes)
                    }
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.SavedReports) {
            SavedReportsScreen()
        }
    }
}
