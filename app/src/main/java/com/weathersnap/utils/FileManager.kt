package com.weathersnap.utils

import android.content.Context
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val tempDir: File get() = File(context.cacheDir, "weather_snap_temp").also { it.mkdirs() }
    private val reportDir: File get() = File(context.filesDir, "weather_reports").also { it.mkdirs() }

    fun createTempPhotoFile(): File =
        File(tempDir, "original_${System.currentTimeMillis()}.jpg")

    fun createTempCompressedFile(): File =
        File(tempDir, "compressed_${System.currentTimeMillis()}.jpg")

    fun uriFor(file: File) = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    fun moveTempToReports(path: String): String {
        val source = File(path)
        if (!source.exists() || !source.absolutePath.startsWith(tempDir.absolutePath)) return path
        val target = File(reportDir, "report_${System.currentTimeMillis()}_${source.name}")
        source.copyTo(target, overwrite = true)
        source.delete()
        return target.absolutePath
    }

    fun deleteIfTemp(path: String) {
        val file = File(path)
        if (file.exists() && file.absolutePath.startsWith(tempDir.absolutePath)) {
            file.delete()
        }
    }
}
