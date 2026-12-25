package com.dlpdroid.app.core.storage

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class CookieManagerStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val cookiesDir: File
        get() = File(context.filesDir, "cookies").apply { if (!exists()) mkdirs() }

    val cookiesFile: File
        get() = File(cookiesDir, "cookies.txt")

    fun hasCookies(): Boolean = cookiesFile.exists() && cookiesFile.length() > 0L

    fun getCookiesPathIfPresent(): String? =
        if (hasCookies()) cookiesFile.absolutePath else null

    suspend fun importCookiesFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: return@withContext false
        if (content.isBlank()) return@withContext false
        cookiesFile.writeText(content)
        true
    }

    suspend fun saveNetscapeCookies(netscapeContent: String): Boolean = withContext(Dispatchers.IO) {
        if (netscapeContent.isBlank()) return@withContext false
        cookiesFile.writeText(netscapeContent)
        true
    }

    suspend fun clearCookies() = withContext(Dispatchers.IO) {
        if (cookiesFile.exists()) cookiesFile.delete()
    }
}

@Singleton
class DownloadArchiveManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val archiveFile: File
        get() = File(context.filesDir, "download_archive.txt")

    fun getArchivePath(): String {
        if (!archiveFile.exists()) {
            archiveFile.parentFile?.mkdirs()
            archiveFile.createNewFile()
        }
        return archiveFile.absolutePath
    }

    suspend fun getEntryCount(): Int = withContext(Dispatchers.IO) {
        if (!archiveFile.exists()) return@withContext 0
        archiveFile.useLines { lines -> lines.count { it.isNotBlank() } }
    }

    suspend fun clearArchive() = withContext(Dispatchers.IO) {
        if (archiveFile.exists()) archiveFile.writeText("")
    }
}
