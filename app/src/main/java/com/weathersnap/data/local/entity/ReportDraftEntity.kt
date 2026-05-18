package com.weathersnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "report_drafts")
data class ReportDraftEntity(
    @PrimaryKey val id: Int = 0,
    val weatherJson: String?,
    val notes: String,
    val imagePath: String?,
    val compressedImagePath: String?,
    val originalSizeBytes: Long,
    val compressedSizeBytes: Long,
    val updatedAt: Long
)
