package com.weathersnap.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.math.min
import kotlin.math.roundToInt

data class CompressionResult(
    val compressedFilePath: String,
    val originalBytes: Long,
    val compressedBytes: Long
)

class ImageCompressor @Inject constructor(
    private val fileManager: FileManager
) {
    fun compress(inputPath: String, maxDimension: Int = 1600, quality: Int = 82): CompressionResult {
        val input = File(inputPath)
        val originalBytes = input.length()

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(input.absolutePath, bounds)

        val largestSide = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        val sampleSize = Integer.highestOneBit((largestSide / maxDimension).coerceAtLeast(1))
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = requireNotNull(BitmapFactory.decodeFile(input.absolutePath, decodeOptions)) {
            "Unable to decode captured image"
        }

        val scale = min(1f, maxDimension.toFloat() / maxOf(decoded.width, decoded.height))
        val bitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).roundToInt(),
                (decoded.height * scale).roundToInt(),
                true
            ).also { if (it != decoded) decoded.recycle() }
        } else {
            decoded
        }

        val output = fileManager.createTempCompressedFile()
        FileOutputStream(output).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        }
        bitmap.recycle()

        return CompressionResult(
            compressedFilePath = output.absolutePath,
            originalBytes = originalBytes,
            compressedBytes = output.length()
        )
    }
}
