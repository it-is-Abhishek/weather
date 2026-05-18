package com.weathersnap.data.local.repository

import com.google.gson.Gson
import com.weathersnap.data.local.dao.WeatherReportDao
import com.weathersnap.data.local.entity.toDomain
import com.weathersnap.data.local.entity.toDraftEntity
import com.weathersnap.data.local.entity.toReportEntity
import com.weathersnap.data.local.preferences.DraftPreferences
import com.weathersnap.domain.model.ReportDraft
import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.repository.ReportRepository
import com.weathersnap.utils.FileManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ReportRepositoryImpl @Inject constructor(
    private val dao: WeatherReportDao,
    private val draftPreferences: DraftPreferences,
    private val gson: Gson,
    private val fileManager: FileManager,
    private val ioDispatcher: CoroutineDispatcher
) : ReportRepository {
    override suspend fun saveReport(draft: ReportDraft): Result<Long> = withContext(ioDispatcher) {
        runCatching {
            requireNotNull(draft.weather) { "Weather is required" }
            require(draft.hasPhoto) { "Photo is required" }
            val finalOriginalPath = fileManager.moveTempToReports(requireNotNull(draft.imagePath))
            val finalCompressedPath = fileManager.moveTempToReports(requireNotNull(draft.compressedImagePath))
            val finalDraft = draft.copy(
                imagePath = finalOriginalPath,
                compressedImagePath = finalCompressedPath
            )
            val reportId = dao.insertReport(finalDraft.toReportEntity())
            clearDraft(deleteFiles = true)
            reportId
        }
    }

    override fun getReports(): Flow<List<WeatherReport>> =
        dao.getAllReports().map { reports -> reports.map { it.toDomain() } }

    override suspend fun saveDraft(draft: ReportDraft) = withContext(ioDispatcher) {
        val stamped = draft.copy(updatedAt = System.currentTimeMillis())
        dao.saveDraft(stamped.toDraftEntity(gson))
        draftPreferences.saveDraft(stamped)
    }

    override suspend fun loadDraft(): ReportDraft? = withContext(ioDispatcher) {
        dao.loadDraft()?.toDomain(gson) ?: draftPreferences.loadDraft()
    }

    override suspend fun clearDraft(deleteFiles: Boolean) = withContext(ioDispatcher) {
        val draft = loadDraft()
        dao.deleteDraft()
        draftPreferences.clearDraft()
        if (deleteFiles && draft != null) {
            draft.imagePath?.let(fileManager::deleteIfTemp)
            draft.compressedImagePath?.let(fileManager::deleteIfTemp)
        }
    }
}
