package com.pulsedl.app.core.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.pulsedl.app.core.database.CommandTemplateDao
import com.pulsedl.app.core.database.DownloadTaskDao
import com.pulsedl.app.core.database.HistoryDao
import com.pulsedl.app.core.database.PulseDlDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PulseDlDatabase =
        Room.databaseBuilder(
            context,
            PulseDlDatabase::class.java,
            "pulsedl.db",
        ).build()

    @Provides
    fun provideDownloadTaskDao(db: PulseDlDatabase): DownloadTaskDao = db.downloadTaskDao()

    @Provides
    fun provideHistoryDao(db: PulseDlDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideCommandTemplateDao(db: PulseDlDatabase): CommandTemplateDao = db.commandTemplateDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}
