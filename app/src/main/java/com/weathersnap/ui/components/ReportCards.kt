package com.weathersnap.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.weathersnap.domain.model.WeatherReport
import java.io.File
import java.text.DateFormat
import java.util.Date

@Composable
fun ImagePreviewCard(path: String?, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            AnimatedVisibility(visible = !path.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(File(path.orEmpty())),
                    contentDescription = "Captured weather photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
            if (path.isNullOrBlank()) {
                Text("No photo captured yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CompressionStatsCard(originalBytes: Long, compressedBytes: Long, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Stat("Original", originalBytes.formatBytes())
            Stat("Compressed", compressedBytes.formatBytes())
        }
    }
}

@Composable
fun ReportCard(report: WeatherReport, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(report.cityName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${report.temperature.toInt()}°C · ${report.condition}")
            Image(
                painter = rememberAsyncImagePainter(File(report.compressedImagePath)),
                contentDescription = "Saved report image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(8.dp))
            )
            if (report.notes.isNotBlank()) Text(report.notes)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Humidity", "${report.humidity}%")
                Stat("Pressure", "${report.pressure.toInt()} hPa")
                Stat("Wind", "${report.windSpeed} km/h")
            }
            CompressionStatsCard(report.originalSizeBytes, report.compressedSizeBytes)
            Text(
                DateFormat.getDateTimeInstance().format(Date(report.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

private fun Long.formatBytes(): String {
    if (this <= 0L) return "0 KB"
    val kb = this / 1024.0
    return if (kb < 1024) "%.1f KB".format(kb) else "%.1f MB".format(kb / 1024.0)
}
