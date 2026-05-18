package com.weathersnap.domain.repository

import com.weathersnap.domain.model.ReportDraft
import com.weathersnap.domain.model.WeatherReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    suspend fun saveReport(draft: ReportDraft): Result<Long>
    fun getReports(): Flow<List<WeatherReport>>
    suspend fun saveDraft(draft: ReportDraft)
    suspend fun loadDraft(): ReportDraft?
    suspend fun clearDraft(deleteFiles: Boolean)
}
