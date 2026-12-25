package com.dlpdroid.app.core.storage

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ExportedFile(
    val uri: String,
    val absolutePath: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
)

@Singleton
class OutputFileExporter @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun createStagingDir(taskId: String): File {
        val base = context.getExternalFilesDir("staging") ?: File(context.filesDir, "staging")
        val dir = File(base, taskId)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun cleanupStagingDir(stagingDirPath: String) {
        if (stagingDirPath.isBlank()) return
        runCatching {
            val dir = File(stagingDirPath)
            if (dir.exists()) dir.deleteRecursively()
        }
    }

    suspend fun exportStagingFiles(
        stagingDirPath: String,
        saveTreeUri: String?,
        isAudioOnly: Boolean,
    ): List<ExportedFile> = withContext(Dispatchers.IO) {
        val stagingDir = File(stagingDirPath)
        if (!stagingDir.exists()) return@withContext emptyList()

        val candidateFiles = stagingDir.walkTopDown()
            .filter { it.isFile && !isTemporaryArtifact(it.name) && it.length() > 0L }
            .sortedByDescending { it.length() }
            .toList()

        if (candidateFiles.isEmpty()) return@withContext emptyList()

        val exported = mutableListOf<ExportedFile>()
        val safTree = saveTreeUri?.takeIf { it.isNotBlank() }?.let { uriStr ->
            runCatching { DocumentFile.fromTreeUri(context, uriStr.toUri()) }.getOrNull()
        }?.takeIf { it.canWrite() }

        for (file in candidateFiles) {
            val mimeType = detectMimeType(file.name)
            val result = if (safTree != null) {
                exportToSaf(file, safTree, mimeType)
            } else {
                exportToMediaStore(file, mimeType, isAudioOnly)
            }
            exported.add(result)
        }
        exported
    }

    private fun exportToSaf(
        source: File,
        tree: DocumentFile,
        mimeType: String,
    ): ExportedFile {
        val safeName = deduplicateSafName(tree, source.name)
        val targetDoc = tree.createFile(mimeType, safeName)
            ?: throw IOException("Failed to create file in selected folder: $safeName")

        context.contentResolver.openOutputStream(targetDoc.uri)?.use { out ->
            source.inputStream().use { input ->
                input.copyTo(out, bufferSize = 64 * 1024)
            }
        } ?: throw IOException("Unable to open output stream for $safeName")

        return ExportedFile(
            uri = targetDoc.uri.toString(),
            absolutePath = "",
            fileName = targetDoc.name ?: safeName,
            mimeType = mimeType,
            sizeBytes = source.length(),
        )
    }

    private fun exportToMediaStore(
        source: File,
        mimeType: String,
        isAudioOnly: Boolean,
    ): ExportedFile {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val relativeDir = when {
                mimeType.startsWith("audio/") || isAudioOnly -> "${Environment.DIRECTORY_MUSIC}/dlpDroid"
                mimeType.startsWith("video/") -> "${Environment.DIRECTORY_MOVIES}/dlpDroid"
                else -> "${Environment.DIRECTORY_DOWNLOADS}/dlpDroid"
            }
            val collection = when {
                mimeType.startsWith("audio/") || isAudioOnly ->
                    MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                mimeType.startsWith("video/") ->
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else ->
                    MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, source.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val insertedUri = resolver.insert(collection, values)
                ?: throw IOException("Failed to create MediaStore entry for ${source.name}")

            try {
                resolver.openOutputStream(insertedUri)?.use { out ->
                    source.inputStream().use { input ->
                        input.copyTo(out, bufferSize = 64 * 1024)
                    }
                } ?: throw IOException("Failed to write MediaStore entry for ${source.name}")

                val publishValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }
                resolver.update(insertedUri, publishValues, null, null)
            } catch (t: Throwable) {
                resolver.delete(insertedUri, null, null)
                throw t
            }

            ExportedFile(
                uri = insertedUri.toString(),
                absolutePath = "$relativeDir/${source.name}",
                fileName = source.name,
                mimeType = mimeType,
                sizeBytes = source.length(),
            )
        } else {
            @Suppress("DEPRECATION")
            val baseDir = Environment.getExternalStoragePublicDirectory(
                if (isAudioOnly) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_DOWNLOADS,
            )
            val targetDir = File(baseDir, "dlpDroid").apply { if (!exists()) mkdirs() }
            val destFile = deduplicateFile(targetDir, source.name)
            source.copyTo(destFile, overwrite = false)

            MediaScannerConnection.scanFile(
                context,
                arrayOf(destFile.absolutePath),
                arrayOf(mimeType),
                null,
            )

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destFile,
            )
            ExportedFile(
                uri = contentUri.toString(),
                absolutePath = destFile.absolutePath,
                fileName = destFile.name,
                mimeType = mimeType,
                sizeBytes = destFile.length(),
            )
        }
    }

    private fun deduplicateSafName(tree: DocumentFile, originalName: String): String {
        if (tree.findFile(originalName) == null) return originalName
        val dot = originalName.lastIndexOf('.')
        val stem = if (dot > 0) originalName.substring(0, dot) else originalName
        val ext = if (dot > 0) originalName.substring(dot) else ""
        var counter = 1
        while (tree.findFile("$stem ($counter)$ext") != null) {
            counter++
        }
        return "$stem ($counter)$ext"
    }

    private fun deduplicateFile(dir: File, originalName: String): File {
        var candidate = File(dir, originalName)
        if (!candidate.exists()) return candidate
        val dot = originalName.lastIndexOf('.')
        val stem = if (dot > 0) originalName.substring(0, dot) else originalName
        val ext = if (dot > 0) originalName.substring(dot) else ""
        var counter = 1
        while (candidate.exists()) {
            candidate = File(dir, "$stem ($counter)$ext")
            counter++
        }
        return candidate
    }

    private fun isTemporaryArtifact(fileName: String): Boolean {
        val lower = fileName.lowercase()
        return lower.endsWith(".part") ||
            lower.endsWith(".ytdl") ||
            lower.endsWith(".temp") ||
            lower.endsWith(".tmp") ||
            lower.endsWith(".aria2") ||
            lower.endsWith(".part-frag")
    }

    fun detectMimeType(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "mp4", "m4v" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            "opus" -> "audio/opus"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            "ogg" -> "audio/ogg"
            "srt" -> "application/x-subrip"
            "vtt" -> "text/vtt"
            "ass", "ssa" -> "text/plain"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
                ?: "application/octet-stream"
        }
    }

    fun deleteExportedFile(uriString: String, filePath: String): Boolean {
        if (uriString.isNotBlank()) {
            val uri = Uri.parse(uriString)
            val deleted = runCatching {
                val doc = DocumentFile.fromSingleUri(context, uri)
                if (doc != null && doc.exists() && doc.delete()) {
                    true
                } else {
                    context.contentResolver.delete(uri, null, null) > 0
                }
            }.getOrDefault(false)
            if (deleted) return true
        }
        if (filePath.isNotBlank()) {
            val file = File(filePath)
            if (file.exists()) return file.delete()
        }
        return false
    }
}
