package com.dlpdroid.app.core.worker

import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.dlpdroid.app.R
import com.dlpdroid.app.core.database.DownloadTaskDao
import com.dlpdroid.app.core.database.HistoryDao
import com.dlpdroid.app.core.database.HistoryItemEntity
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.DownloadStatus
import com.dlpdroid.app.core.storage.DownloadArchiveManager
import com.dlpdroid.app.core.storage.OutputFileExporter
import com.dlpdroid.app.core.ytdlp.LiveLogBus
import com.dlpdroid.app.core.ytdlp.YtDlpCommandBuilder
import com.dlpdroid.app.core.ytdlp.YtDlpEngine
import com.dlpdroid.app.core.ytdlp.YtDlpErrorMapper
import com.dlpdroid.app.core.ytdlp.YtDlpOutputParser
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted params: WorkerParameters,
    private val taskDao: DownloadTaskDao,
    private val historyDao: HistoryDao,
    private val settingsRepository: SettingsRepository,
    private val outputFileExporter: OutputFileExporter,
    private val archiveManager: DownloadArchiveManager,
    private val ytDlpEngine: YtDlpEngine,
    private val notificationManager: DownloadNotificationManager,
    private val queueCoordinator: DownloadQueueCoordinator,
    private val liveLogBus: LiveLogBus,
    private val json: Json,
) : CoroutineWorker(appContext, params) {

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val taskId = inputData.getString(KEY_TASK_ID).orEmpty()
        val task = taskDao.getById(taskId)
        val title = task?.title ?: appContext.getString(R.string.app_name)
        return createForegroundInfo(
            taskId = taskId.ifBlank { "default" },
            title = title,
            progressFraction = -1f,
            speedText = "",
            etaSeconds = -1L,
            stageLabel = appContext.getString(R.string.notification_preparing),
        )
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return@withContext Result.failure()
        val entity = taskDao.getById(taskId) ?: return@withContext Result.failure()
        val task = entity.toDomain(json)

        try {
            setForeground(
                createForegroundInfo(
                    taskId = taskId,
                    title = task.title,
                    progressFraction = task.progress,
                    speedText = "",
                    etaSeconds = -1L,
                    stageLabel = appContext.getString(R.string.notification_preparing),
                ),
            )
        } catch (_: Exception) {
            // If foreground promotion is temporarily restricted, continue work safely
        }

        var lastProgressUpdateMs = 0L
        var latestProgress = task.progress
        var latestSpeed = ""
        var latestEta = -1L
        var latestStage = appContext.getString(R.string.status_running)

        try {
            val settings = settingsRepository.getSnapshot()
            val stagingDir = task.stagingDir.ifBlank {
                outputFileExporter.createStagingDir(taskId).absolutePath
            }
            val archivePath = if (task.config.useDownloadArchive) {
                archiveManager.getArchivePath()
            } else {
                null
            }

            val commandSpec = YtDlpCommandBuilder.buildDownloadCommand(
                config = task.config,
                stagingDir = stagingDir,
                archiveFilePath = archivePath,
            )
            liveLogBus.append(taskId, "$ ${commandSpec.toDisplayCommand()}")

            ytDlpEngine.executeDownload(
                processId = taskId,
                commandSpec = commandSpec,
            ) { progressPercent, etaSec, line ->
                val cleanLine = line.trim()
                if (cleanLine.isNotEmpty()) {
                    liveLogBus.append(taskId, cleanLine)
                }

                val parsed = YtDlpOutputParser.parseProgressLine(cleanLine)
                val fraction = when {
                    parsed.progressPercent != null -> (parsed.progressPercent / 100f).coerceIn(0f, 1f)
                    progressPercent >= 0f -> (progressPercent / 100f).coerceIn(0f, 1f)
                    else -> latestProgress
                }
                latestProgress = fraction
                if (!parsed.speedText.isNullOrBlank()) {
                    latestSpeed = parsed.speedText
                }
                val resolvedEta = parsed.etaSeconds ?: etaSec.takeIf { it >= 0L }
                if (resolvedEta != null) {
                    latestEta = resolvedEta
                }
                val parsedStage = parsed.stage
                if (parsedStage != null) {
                    latestStage = mapStageLabel(parsedStage)
                }

                val nowElapsed = SystemClock.elapsedRealtime()
                if (nowElapsed - lastProgressUpdateMs >= PROGRESS_THROTTLE_MS) {
                    lastProgressUpdateMs = nowElapsed
                    updateTaskProgressBlocking(
                        taskId = taskId,
                        title = task.title,
                        progress = latestProgress,
                        speed = latestSpeed,
                        eta = latestEta,
                        stage = latestStage,
                    )
                }
            }

            // Check whether user paused or canceled while yt-dlp was terminating
            val refreshed = taskDao.getById(taskId)
            if (refreshed?.status == DownloadStatus.PAUSED.name ||
                refreshed?.status == DownloadStatus.CANCELED.name
            ) {
                return@withContext Result.success()
            }

            // Export completed files to SAF or MediaStore
            val exportingLabel = appContext.getString(R.string.status_exporting)
            taskDao.updateProgress(
                id = taskId,
                status = DownloadStatus.RUNNING.name,
                progress = 1f,
                speedText = "",
                etaSeconds = 0L,
                statusStage = exportingLabel,
                logTail = liveLogBus.getTail(taskId),
                updatedAt = System.currentTimeMillis(),
            )
            setForegroundSafe(taskId, task.title, 1f, "", 0L, exportingLabel)

            val isAudioOnly = task.config.mode == DownloadMode.AUDIO
            val exportedFiles = outputFileExporter.exportStagingFiles(
                stagingDirPath = stagingDir,
                saveTreeUri = settings.saveTreeUri,
                isAudioOnly = isAudioOnly,
            )

            val primaryFile = exportedFiles.firstOrNull()
            val totalSize = exportedFiles.sumOf { it.sizeBytes }
            val completedAt = System.currentTimeMillis()

            taskDao.markCompleted(
                id = taskId,
                statusStage = appContext.getString(R.string.status_completed),
                outputUrisJson = json.encodeToString(exportedFiles.map { it.uri }),
                outputFileName = primaryFile?.fileName.orEmpty(),
                fileSizeBytes = totalSize,
                updatedAt = completedAt,
            )

            if (primaryFile != null) {
                historyDao.insert(
                    HistoryItemEntity(
                        id = UUID.randomUUID().toString(),
                        title = task.title,
                        channel = task.channel,
                        sourceUrl = task.url,
                        thumbnailUrl = task.thumbnailUrl,
                        fileUri = primaryFile.uri,
                        filePath = primaryFile.absolutePath,
                        fileName = primaryFile.fileName,
                        mimeType = primaryFile.mimeType,
                        fileSizeBytes = primaryFile.sizeBytes,
                        durationSeconds = 0L,
                        isAudioOnly = isAudioOnly,
                        formatLabel = buildFormatBadge(task.config),
                        downloadedAt = completedAt,
                        configJson = entity.configJson,
                    ),
                )
            }

            outputFileExporter.cleanupStagingDir(stagingDir)
            notificationManager.cancelActiveNotification(taskId)
            notificationManager.notifyCompleted(
                taskId = taskId,
                title = task.title,
                fileName = primaryFile?.fileName ?: task.title,
                fileUri = primaryFile?.uri,
                mimeType = primaryFile?.mimeType ?: "*/*",
            )
            Result.success()
        } catch (ce: CancellationException) {
            ytDlpEngine.cancelProcess(taskId)
            notificationManager.cancelActiveNotification(taskId)
            throw ce
        } catch (t: Throwable) {
            val refreshed = taskDao.getById(taskId)
            if (refreshed?.status == DownloadStatus.PAUSED.name ||
                refreshed?.status == DownloadStatus.CANCELED.name
            ) {
                notificationManager.cancelActiveNotification(taskId)
                return@withContext Result.success()
            }

            val mapped = YtDlpErrorMapper.map(t)
            val titleMsg = appContext.getString(mapped.titleRes)
            val detailMsg = appContext.getString(mapped.messageRes)
            val hintMsg = mapped.hintRes?.let { appContext.getString(it) }
            val combined = buildString {
                append(titleMsg)
                append(": ")
                append(detailMsg)
                if (!hintMsg.isNullOrBlank()) {
                    append('\n')
                    append(hintMsg)
                }
            }
            liveLogBus.append(taskId, "ERROR: ${mapped.rawDetails.ifBlank { combined }}")
            taskDao.updateProgress(
                id = taskId,
                status = DownloadStatus.FAILED.name,
                progress = latestProgress,
                speedText = "",
                etaSeconds = -1L,
                statusStage = titleMsg,
                logTail = liveLogBus.getTail(taskId),
                updatedAt = System.currentTimeMillis(),
            )
            taskDao.updateStatus(
                id = taskId,
                status = DownloadStatus.FAILED.name,
                errorMessage = combined,
                updatedAt = System.currentTimeMillis(),
            )
            notificationManager.cancelActiveNotification(taskId)
            notificationManager.notifyFailed(taskId, task.title, combined)
            Result.failure()
        } finally {
            queueCoordinator.onWorkerFinished()
        }
    }

    private fun updateTaskProgressBlocking(
        taskId: String,
        title: String,
        progress: Float,
        speed: String,
        eta: Long,
        stage: String,
    ) {
        val logTail = liveLogBus.getTail(taskId)
        kotlinx.coroutines.runBlocking {
            val current = taskDao.getById(taskId)
            if (current != null && current.status == DownloadStatus.RUNNING.name) {
                taskDao.updateProgress(
                    id = taskId,
                    status = DownloadStatus.RUNNING.name,
                    progress = progress,
                    speedText = speed,
                    etaSeconds = eta,
                    statusStage = stage,
                    logTail = logTail,
                    updatedAt = System.currentTimeMillis(),
                )
                setForegroundSafe(taskId, title, progress, speed, eta, stage)
            }
        }
    }

    private suspend fun setForegroundSafe(
        taskId: String,
        title: String,
        progress: Float,
        speed: String,
        eta: Long,
        stage: String,
    ) {
        runCatching {
            setForeground(
                createForegroundInfo(
                    taskId = taskId,
                    title = title,
                    progressFraction = progress,
                    speedText = speed,
                    etaSeconds = eta,
                    stageLabel = stage,
                ),
            )
        }
    }

    private fun createForegroundInfo(
        taskId: String,
        title: String,
        progressFraction: Float,
        speedText: String,
        etaSeconds: Long,
        stageLabel: String,
    ): ForegroundInfo {
        val notification = notificationManager.buildProgressNotification(
            taskId = taskId,
            title = title,
            progressFraction = progressFraction,
            speedText = speedText,
            etaSeconds = etaSeconds,
            stageLabel = stageLabel,
        )
        val notificationId = notificationManager.notificationIdFor(taskId)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
        } else {
            ForegroundInfo(notificationId, notification)
        }
    }

    private fun mapStageLabel(stage: String): String {
        return when (stage.lowercase()) {
            "download", "aria2c" -> appContext.getString(R.string.status_running)
            "merger", "extractaudio", "ffmpeg", "embedthumbnail", "metadata", "embedsubtitle", "splitchapters", "sponsorblock" ->
                appContext.getString(R.string.status_merging)
            else -> stage
        }
    }

    private fun buildFormatBadge(config: com.dlpdroid.app.core.model.DownloadConfig): String {
        return when (config.mode) {
            DownloadMode.AUDIO -> "${config.audioFormat.label} · ${config.audioBitrate.label}"
            DownloadMode.VIDEO -> {
                val res = config.qualityHeight?.let { "${it}p" } ?: "Best"
                "$res · ${config.videoContainer.label}"
            }
            DownloadMode.CUSTOM -> "Custom"
        }
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        private const val PROGRESS_THROTTLE_MS = 350L
    }
}
