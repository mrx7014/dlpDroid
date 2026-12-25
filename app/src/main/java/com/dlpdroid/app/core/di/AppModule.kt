package com.dlpdroid.app.core.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.dlpdroid.app.core.database.CommandTemplateDao
import com.dlpdroid.app.core.database.DownloadTaskDao
import com.dlpdroid.app.core.database.HistoryDao
import com.dlpdroid.app.core.database.DlpDroidDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): DlpDroidDatabase =
        Room.databaseBuilder(
            context,
            DlpDroidDatabase::class.java,
            "dlpdroid.db",
        ).build()

    @Provides
    fun provideDownloadTaskDao(db: DlpDroidDatabase): DownloadTaskDao = db.downloadTaskDao()

    @Provides
    fun provideHistoryDao(db: DlpDroidDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideCommandTemplateDao(db: DlpDroidDatabase): CommandTemplateDao = db.commandTemplateDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}
