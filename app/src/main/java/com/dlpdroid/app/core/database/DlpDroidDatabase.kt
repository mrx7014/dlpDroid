package com.dlpdroid.app.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadTaskDao {
    @Query("SELECT * FROM download_tasks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DownloadTaskEntity>>

    @Query("SELECT * FROM download_tasks WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DownloadTaskEntity?>

    @Query("SELECT * FROM download_tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DownloadTaskEntity?

    @Query("SELECT * FROM download_tasks WHERE status = 'QUEUED' ORDER BY createdAt ASC")
    suspend fun getQueuedTasks(): List<DownloadTaskEntity>

    @Query("SELECT COUNT(*) FROM download_tasks WHERE status = 'RUNNING'")
    suspend fun countRunning(): Int

    @Query("SELECT * FROM download_tasks WHERE status = 'RUNNING'")
    suspend fun getRunningTasks(): List<DownloadTaskEntity>

    @Query("SELECT * FROM download_tasks WHERE status = 'PAUSED' ORDER BY createdAt ASC")
    suspend fun getPausedTasks(): List<DownloadTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<DownloadTaskEntity>)

    @Query(
        """
        UPDATE download_tasks
        SET status = :status,
            progress = :progress,
            speedText = :speedText,
            etaSeconds = :etaSeconds,
            statusStage = :statusStage,
            logTail = :logTail,
            updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateProgress(
        id: String,
        status: String,
        progress: Float,
        speedText: String,
        etaSeconds: Long,
        statusStage: String,
        logTail: String,
        updatedAt: Long,
    )

    @Query(
        """
        UPDATE download_tasks
        SET status = :status,
            errorMessage = :errorMessage,
            updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(
        id: String,
        status: String,
        errorMessage: String?,
        updatedAt: Long,
    )

    @Query(
        """
        UPDATE download_tasks
        SET status = 'COMPLETED',
            progress = 1.0,
            speedText = '',
            etaSeconds = 0,
            statusStage = :statusStage,
            outputUrisJson = :outputUrisJson,
            outputFileName = :outputFileName,
            fileSizeBytes = :fileSizeBytes,
            errorMessage = NULL,
            updatedAt = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun markCompleted(
        id: String,
        statusStage: String,
        outputUrisJson: String,
        outputFileName: String,
        fileSizeBytes: Long,
        updatedAt: Long,
    )

    @Query("DELETE FROM download_tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM download_tasks WHERE status IN ('COMPLETED', 'CANCELED', 'FAILED')")
    suspend fun deleteFinished()
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_items ORDER BY downloadedAt DESC")
    fun observeAll(): Flow<List<HistoryItemEntity>>

    @Query(
        """
        SELECT * FROM history_items
        WHERE title LIKE '%' || :query || '%'
           OR channel LIKE '%' || :query || '%'
           OR fileName LIKE '%' || :query || '%'
        ORDER BY downloadedAt DESC
        """,
    )
    fun search(query: String): Flow<List<HistoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HistoryItemEntity)

    @Query("DELETE FROM history_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM history_items WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("DELETE FROM history_items")
    suspend fun clearAll()
}

@Dao
interface CommandTemplateDao {
    @Query("SELECT * FROM command_templates ORDER BY isBuiltIn DESC, createdAt DESC")
    fun observeAll(): Flow<List<CommandTemplateEntity>>

    @Query("SELECT COUNT(*) FROM command_templates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CommandTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CommandTemplateEntity>)

    @Query("DELETE FROM command_templates WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        DownloadTaskEntity::class,
        HistoryItemEntity::class,
        CommandTemplateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class DlpDroidDatabase : RoomDatabase() {
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun historyDao(): HistoryDao
    abstract fun commandTemplateDao(): CommandTemplateDao
}
