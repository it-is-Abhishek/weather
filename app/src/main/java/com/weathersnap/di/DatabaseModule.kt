package com.weathersnap.di

import android.content.Context
import androidx.room.Room
import com.weathersnap.data.local.dao.WeatherReportDao
import com.weathersnap.data.local.db.WeatherSnapDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WeatherSnapDatabase =
        Room.databaseBuilder(context, WeatherSnapDatabase::class.java, "weather_snap.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideWeatherReportDao(database: WeatherSnapDatabase): WeatherReportDao =
        database.weatherReportDao()

    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
