package com.dlpdroid.app.core.ytdlp

import android.content.Context
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.YtDlpUpdateChannel
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.YoutubeDLResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class EngineUpdateOutcome {
    UPDATED,
    ALREADY_UP_TO_DATE,
}

data class EngineUpdateResult(
    val outcome: EngineUpdateOutcome,
    val version: String,
)

@Singleton
class YtDlpEngine @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val initMutex = Mutex()
    private val initialized = AtomicBoolean(false)

    suspend fun ensureInitialized() {
        if (initialized.get()) return
        initMutex.withLock {
            if (initialized.get()) return
            withContext(Dispatchers.IO) {
                YoutubeDL.getInstance().init(context)
                FFmpeg.getInstance().init(context)
                Aria2c.getInstance().init(context)
                initialized.set(true)
            }
        }
    }

    suspend fun getVersion(): String = withContext(Dispatchers.IO) {
        ensureInitialized()
        YoutubeDL.getInstance().version(context).orEmpty()
    }

    suspend fun fetchMediaInfo(
        url: String,
        cookiesFilePath: String? = null,
        proxyUrl: String = "",
        flatPlaylist: Boolean = true,
    ): MediaInfo = withContext(Dispatchers.IO) {
        ensureInitialized()
        val trimmedUrl = url.trim()
        val request = YoutubeDLRequest(trimmedUrl).apply {
            addOption("--dump-single-json")
            addOption("--no-warnings")
            addOption("--no-check-certificates")
            if (flatPlaylist) {
                addOption("--flat-playlist")
            }
            if (!cookiesFilePath.isNullOrBlank()) {
                addOption("--cookies", cookiesFilePath)
            }
            if (proxyUrl.isNotBlank()) {
                addOption("--proxy", proxyUrl.trim())
            }
        }
        val response = YoutubeDL.getInstance().execute(request)
        val rawJson = response.out
        YtDlpOutputParser.parseMediaInfoJson(rawJson, trimmedUrl)
    }

    suspend fun searchYouTube(
        query: String,
        maxResults: Int = 15,
        proxyUrl: String = "",
    ): MediaInfo = withContext(Dispatchers.IO) {
        ensureInitialized()
        val searchSpec = "ytsearch${maxResults.coerceIn(1, 30)}:${query.trim()}"
        val request = YoutubeDLRequest(searchSpec).apply {
            addOption("--dump-single-json")
            addOption("--flat-playlist")
            addOption("--no-warnings")
            if (proxyUrl.isNotBlank()) {
                addOption("--proxy", proxyUrl.trim())
            }
        }
        val response = YoutubeDL.getInstance().execute(request)
        YtDlpOutputParser.parseMediaInfoJson(response.out, searchSpec)
    }

    suspend fun executeDownload(
        processId: String,
        commandSpec: YtDlpCommandSpec,
        onProgress: (progressPercent: Float, etaSeconds: Long, line: String) -> Unit,
    ): YoutubeDLResponse = withContext(Dispatchers.IO) {
        ensureInitialized()
        val request = YoutubeDLRequest(commandSpec.url)
        commandSpec.args.forEach { (flag, value) ->
            if (value == null) {
                request.addOption(flag)
            } else {
                request.addOption(flag, value)
            }
        }
        YoutubeDL.getInstance().execute(
            request = request,
            processId = processId,
            callback = { progress, etaInSeconds, line ->
                onProgress(progress, etaInSeconds, line)
            },
        )
    }

    fun cancelProcess(processId: String): Boolean {
        if (!initialized.get()) return false
        return runCatching {
            YoutubeDL.getInstance().destroyProcessById(processId)
        }.getOrDefault(false)
    }

    suspend fun updateBinary(channel: YtDlpUpdateChannel): EngineUpdateResult = withContext(Dispatchers.IO) {
        ensureInitialized()
        val ytChannel = when (channel) {
            YtDlpUpdateChannel.STABLE -> YoutubeDL.UpdateChannel.STABLE
            YtDlpUpdateChannel.NIGHTLY -> YoutubeDL.UpdateChannel.NIGHTLY
        }
        val status = YoutubeDL.getInstance().updateYoutubeDL(context, ytChannel)
        val newVersion = YoutubeDL.getInstance().version(context).orEmpty()
        val outcome = when (status) {
            YoutubeDL.UpdateStatus.DONE -> EngineUpdateOutcome.UPDATED
            YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE, null -> EngineUpdateOutcome.ALREADY_UP_TO_DATE
        }
        EngineUpdateResult(outcome = outcome, version = newVersion)
    }
}
