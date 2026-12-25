package com.dlpdroid.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadStatus
import com.dlpdroid.app.core.model.DownloadTask
import kotlinx.serialization.json.Json

@Entity(tableName = "download_tasks")
data class DownloadTaskEntity(
    @PrimaryKey val id: String,
    val url: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String,
    val status: String,
    val progress: Float,
    val speedText: String,
    val etaSeconds: Long,
    val statusStage: String,
    val configJson: String,
    val stagingDir: String,
    val outputUrisJson: String,
    val outputFileName: String,
    val fileSizeBytes: Long,
    val errorMessage: String?,
    val logTail: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    fun toDomain(json: Json): DownloadTask {
        val parsedStatus = runCatching { DownloadStatus.valueOf(status) }.getOrDefault(DownloadStatus.QUEUED)
        val parsedConfig = runCatching { json.decodeFromString<DownloadConfig>(configJson) }
            .getOrDefault(DownloadConfig(url = url))
        val parsedUris = runCatching { json.decodeFromString<List<String>>(outputUrisJson) }
            .getOrDefault(emptyList())
        return DownloadTask(
            id = id,
            url = url,
            title = title,
            channel = channel,
            thumbnailUrl = thumbnailUrl,
            status = parsedStatus,
            progress = progress,
            speedText = speedText,
            etaSeconds = etaSeconds,
            statusStage = statusStage,
            config = parsedConfig,
            stagingDir = stagingDir,
            outputUris = parsedUris,
            outputFileName = outputFileName,
            fileSizeBytes = fileSizeBytes,
            errorMessage = errorMessage,
            logTail = logTail,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }

    companion object {
        fun fromDomain(task: DownloadTask, json: Json): DownloadTaskEntity = DownloadTaskEntity(
            id = task.id,
            url = task.url,
            title = task.title,
            channel = task.channel,
            thumbnailUrl = task.thumbnailUrl,
            status = task.status.name,
            progress = task.progress,
            speedText = task.speedText,
            etaSeconds = task.etaSeconds,
            statusStage = task.statusStage,
            configJson = json.encodeToString(DownloadConfig.serializer(), task.config),
            stagingDir = task.stagingDir,
            outputUrisJson = json.encodeToString(task.outputUris),
            outputFileName = task.outputFileName,
            fileSizeBytes = task.fileSizeBytes,
            errorMessage = task.errorMessage,
            logTail = task.logTail,
            createdAt = task.createdAt,
            updatedAt = task.updatedAt,
        )
    }
}
