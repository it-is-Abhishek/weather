package com.weathersnap.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.weathersnap.data.local.dao.WeatherReportDao
import com.weathersnap.data.local.entity.ReportDraftEntity
import com.weathersnap.data.local.entity.WeatherReportEntity

@Database(
    entities = [WeatherReportEntity::class, ReportDraftEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherSnapDatabase : RoomDatabase() {
    abstract fun weatherReportDao(): WeatherReportDao
}

