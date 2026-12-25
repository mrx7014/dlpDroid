package com.dlpdroid.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DownloadStatus {
    QUEUED,
    RUNNING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELED,
}

data class DownloadTask(
    val id: String,
    val url: String,
    val title: String,
    val channel: String,
    val thumbnailUrl: String,
    val status: DownloadStatus,
    val progress: Float,
    val speedText: String,
    val etaSeconds: Long,
    val statusStage: String,
    val config: DownloadConfig,
    val stagingDir: String,
    val outputUris: List<String>,
    val outputFileName: String,
    val fileSizeBytes: Long,
    val errorMessage: String?,
    val logTail: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val isTerminal: Boolean
        get() = status == DownloadStatus.COMPLETED ||
            status == DownloadStatus.FAILED ||
            status == DownloadStatus.CANCELED

    val isActive: Boolean
        get() = status == DownloadStatus.RUNNING || status == DownloadStatus.QUEUED
}

data class HistoryItem(
    val id: String,
    val title: String,
    val channel: String,
    val sourceUrl: String,
    val thumbnailUrl: String,
    val fileUri: String,
    val filePath: String,
    val fileName: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val durationSeconds: Long,
    val isAudioOnly: Boolean,
    val formatLabel: String,
    val downloadedAt: Long,
    val configJson: String,
)

data class CommandTemplate(
    val id: String,
    val name: String,
    val description: String,
    val arguments: String,
    val isBuiltIn: Boolean,
    val createdAt: Long,
)

data class DownloadProgressEvent(
    val taskId: String,
    val progressPercent: Float,
    val etaSeconds: Long,
    val speedText: String,
    val totalSizeText: String,
    val stage: String,
    val rawLine: String,
)
