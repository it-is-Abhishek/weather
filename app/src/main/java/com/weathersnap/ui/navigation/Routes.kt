package com.weathersnap.ui.navigation

object Routes {
    const val Weather = "weather_screen"
    const val CreateReport = "create_report_screen"
    const val Camera = "camera_screen"
    const val SavedReports = "saved_reports_screen"

    fun createReport(weatherJson: String) = "$CreateReport/$weatherJson"
}
