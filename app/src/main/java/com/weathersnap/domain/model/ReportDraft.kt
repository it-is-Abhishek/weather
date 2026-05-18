package com.weathersnap.domain.model

data class ReportDraft(
    val weather: Weather? = null,
    val notes: String = "",
    val imagePath: String? = null,
    val compressedImagePath: String? = null,
    val originalSizeBytes: Long = 0L,
    val compressedSizeBytes: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val hasPhoto: Boolean = !imagePath.isNullOrBlank() && !compressedImagePath.isNullOrBlank()
}
