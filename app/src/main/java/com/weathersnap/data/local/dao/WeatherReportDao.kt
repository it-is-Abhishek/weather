package com.weathersnap.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.weathersnap.data.local.entity.ReportDraftEntity
import com.weathersnap.data.local.entity.WeatherReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherReportDao {
    @Insert
    suspend fun insertReport(report: WeatherReportEntity): Long

    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WeatherReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: ReportDraftEntity)

    @Query("SELECT * FROM report_drafts WHERE id = 0 LIMIT 1")
    suspend fun loadDraft(): ReportDraftEntity?

    @Query("DELETE FROM report_drafts WHERE id = 0")
    suspend fun deleteDraft()
}
