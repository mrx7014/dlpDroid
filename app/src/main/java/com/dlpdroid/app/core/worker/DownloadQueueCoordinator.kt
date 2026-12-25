package com.dlpdroid.app.core.worker

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.dlpdroid.app.core.database.DownloadTaskDao
import com.dlpdroid.app.core.database.DownloadTaskEntity
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadStatus
import com.dlpdroid.app.core.model.DownloadTask
import com.dlpdroid.app.core.storage.OutputFileExporter
import com.dlpdroid.app.core.ytdlp.LiveLogBus
import com.dlpdroid.app.core.ytdlp.YtDlpEngine
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

@Singleton
class DownloadQueueCoordinator @Inject constructor(
    private val taskDao: DownloadTaskDao,
    private val settingsRepository: SettingsRepository,
    private val outputFileExporter: OutputFileExporter,
    private val ytDlpEngine: YtDlpEngine,
    private val workManager: WorkManager,
    private val notificationManager: DownloadNotificationManager,
    private val liveLogBus: LiveLogBus,
    private val json: Json,
) {
    private val scheduleMutex = Mutex()

    fun observeAllTasks(): Flow<List<DownloadTask>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain(json) } }

    suspend fun enqueueDownload(
        config: DownloadConfig,
        title: String,
        channel: String = "",
        thumbnailUrl: String = "",
    ): String = withContext(Dispatchers.IO) {
        val taskId = UUID.randomUUID().toString()
        val stagingDir = outputFileExporter.createStagingDir(taskId).absolutePath
        val now = System.currentTimeMillis()
        val entity = DownloadTaskEntity(
            id = taskId,
            url = config.url.trim(),
            title = title.ifBlank { config.url.trim() },
            channel = channel,
            thumbnailUrl = thumbnailUrl,
            status = DownloadStatus.QUEUED.name,
            progress = -1f,
            speedText = "",
            etaSeconds = -1L,
            statusStage = "",
            configJson = json.encodeToString(DownloadConfig.serializer(), config),
            stagingDir = stagingDir,
            outputUrisJson = "[]",
            outputFileName = "",
            fileSizeBytes = 0L,
            errorMessage = null,
            logTail = "",
            createdAt = now,
            updatedAt = now,
        )
        taskDao.upsert(entity)
        scheduleNextQueued()
        taskId
    }

    suspend fun scheduleNextQueued() {
        scheduleMutex.withLock {
            val settings = settingsRepository.getSnapshot()
            val runningCount = taskDao.countRunning()
            val availableSlots = (settings.maxParallelDownloads - runningCount).coerceAtLeast(0)
            if (availableSlots <= 0) return

            val queued = taskDao.getQueuedTasks().take(availableSlots)
            val now = System.currentTimeMillis()
            for (task in queued) {
                taskDao.updateStatus(
                    id = task.id,
                    status = DownloadStatus.RUNNING.name,
                    errorMessage = null,
                    updatedAt = now,
                )
                enqueueWorkRequest(task.id)
            }
        }
    }

    suspend fun pauseTask(taskId: String) = withContext(Dispatchers.IO) {
        taskDao.updateStatus(
            id = taskId,
            status = DownloadStatus.PAUSED.name,
            errorMessage = null,
            updatedAt = System.currentTimeMillis(),
        )
        ytDlpEngine.cancelProcess(taskId)
        workManager.cancelUniqueWork(uniqueWorkName(taskId))
        notificationManager.cancelActiveNotification(taskId)
        scheduleNextQueued()
    }

    suspend fun resumeTask(taskId: String) = withContext(Dispatchers.IO) {
        val existing = taskDao.getById(taskId) ?: return@withContext
        if (existing.status != DownloadStatus.PAUSED.name && existing.status != DownloadStatus.FAILED.name) {
            return@withContext
        }
        taskDao.updateStatus(
            id = taskId,
            status = DownloadStatus.QUEUED.name,
            errorMessage = null,
            updatedAt = System.currentTimeMillis(),
        )
        scheduleNextQueued()
    }

    suspend fun retryTask(taskId: String) = withContext(Dispatchers.IO) {
        val existing = taskDao.getById(taskId) ?: return@withContext
        val now = System.currentTimeMillis()
        taskDao.updateProgress(
            id = taskId,
            status = DownloadStatus.QUEUED.name,
            progress = -1f,
            speedText = "",
            etaSeconds = -1L,
            statusStage = "",
            logTail = "",
            updatedAt = now,
        )
        taskDao.updateStatus(
            id = taskId,
            status = DownloadStatus.QUEUED.name,
            errorMessage = null,
            updatedAt = now,
        )
        liveLogBus.clear(taskId)
        if (existing.stagingDir.isNotBlank()) {
            outputFileExporter.createStagingDir(taskId)
        }
        scheduleNextQueued()
    }

    suspend fun cancelTask(taskId: String) = withContext(Dispatchers.IO) {
        val existing = taskDao.getById(taskId)
        taskDao.updateStatus(
            id = taskId,
            status = DownloadStatus.CANCELED.name,
            errorMessage = null,
            updatedAt = System.currentTimeMillis(),
        )
        ytDlpEngine.cancelProcess(taskId)
        workManager.cancelUniqueWork(uniqueWorkName(taskId))
        notificationManager.cancelActiveNotification(taskId)
        if (existing != null) {
            outputFileExporter.cleanupStagingDir(existing.stagingDir)
        }
        liveLogBus.clear(taskId)
        scheduleNextQueued()
    }

    suspend fun deleteTask(taskId: String) = withContext(Dispatchers.IO) {
        val existing = taskDao.getById(taskId)
        if (existing != null && existing.status == DownloadStatus.RUNNING.name) {
            ytDlpEngine.cancelProcess(taskId)
            workManager.cancelUniqueWork(uniqueWorkName(taskId))
        }
        notificationManager.cancelActiveNotification(taskId)
        if (existing != null) {
            outputFileExporter.cleanupStagingDir(existing.stagingDir)
        }
        taskDao.deleteById(taskId)
        liveLogBus.clear(taskId)
    }

    suspend fun pauseAllActive() = withContext(Dispatchers.IO) {
        val running = taskDao.getRunningTasks()
        val queued = taskDao.getQueuedTasks()
        val now = System.currentTimeMillis()
        (running + queued).forEach { task ->
            taskDao.updateStatus(task.id, DownloadStatus.PAUSED.name, null, now)
            ytDlpEngine.cancelProcess(task.id)
            workManager.cancelUniqueWork(uniqueWorkName(task.id))
            notificationManager.cancelActiveNotification(task.id)
        }
    }

    suspend fun resumeAllPaused() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val paused = taskDao.getPausedTasks()
        paused.forEach { task ->
            taskDao.updateStatus(task.id, DownloadStatus.QUEUED.name, null, now)
        }
        scheduleNextQueued()
    }

    suspend fun clearFinished() = withContext(Dispatchers.IO) {
        taskDao.deleteFinished()
    }

    suspend fun onWorkerFinished() {
        scheduleNextQueued()
    }

    private fun enqueueWorkRequest(taskId: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(workDataOf(DownloadWorker.KEY_TASK_ID to taskId))
            .setConstraints(constraints)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .addTag(WORK_TAG_DOWNLOAD)
            .addTag(taskId)
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(taskId),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    private fun uniqueWorkName(taskId: String): String = "dlpdroid_task_$taskId"

    companion object {
        const val WORK_TAG_DOWNLOAD = "dlpdroid_download"
    }
}
