package com.dlpdroid.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dlpdroid.app.core.model.CommandTemplate
import com.dlpdroid.app.core.model.HistoryItem

@Entity(tableName = "history_items")
data class HistoryItemEntity(
    @PrimaryKey val id: String,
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
) {
    fun toDomain(): HistoryItem = HistoryItem(
        id = id,
        title = title,
        channel = channel,
        sourceUrl = sourceUrl,
        thumbnailUrl = thumbnailUrl,
        fileUri = fileUri,
        filePath = filePath,
        fileName = fileName,
        mimeType = mimeType,
        fileSizeBytes = fileSizeBytes,
        durationSeconds = durationSeconds,
        isAudioOnly = isAudioOnly,
        formatLabel = formatLabel,
        downloadedAt = downloadedAt,
        configJson = configJson,
    )

    companion object {
        fun fromDomain(item: HistoryItem): HistoryItemEntity = HistoryItemEntity(
            id = item.id,
            title = item.title,
            channel = item.channel,
            sourceUrl = item.sourceUrl,
            thumbnailUrl = item.thumbnailUrl,
            fileUri = item.fileUri,
            filePath = item.filePath,
            fileName = item.fileName,
            mimeType = item.mimeType,
            fileSizeBytes = item.fileSizeBytes,
            durationSeconds = item.durationSeconds,
            isAudioOnly = item.isAudioOnly,
            formatLabel = item.formatLabel,
            downloadedAt = item.downloadedAt,
            configJson = item.configJson,
        )
    }
}

@Entity(tableName = "command_templates")
data class CommandTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val arguments: String,
    val isBuiltIn: Boolean,
    val createdAt: Long,
) {
    fun toDomain(): CommandTemplate = CommandTemplate(
        id = id,
        name = name,
        description = description,
        arguments = arguments,
        isBuiltIn = isBuiltIn,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(template: CommandTemplate): CommandTemplateEntity = CommandTemplateEntity(
            id = template.id,
            name = template.name,
            description = template.description,
            arguments = template.arguments,
            isBuiltIn = template.isBuiltIn,
            createdAt = template.createdAt,
        )
    }
}
