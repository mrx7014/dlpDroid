package com.dlpdroid.app.core.ytdlp

import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.VideoContainer
import java.io.File

data class YtDlpCommandSpec(
    val url: String,
    val args: List<Pair<String, String?>>,
) {
    fun toDisplayCommand(): String = buildString {
        append("yt-dlp")
        args.forEach { (flag, value) ->
            append(' ')
            append(quoteIfNeeded(flag))
            if (value != null) {
                append(' ')
                append(quoteIfNeeded(value))
            }
        }
        if (url.isNotBlank()) {
            append(' ')
            append(quoteIfNeeded(url))
        }
    }

    private fun quoteIfNeeded(token: String): String {
        if (token.isEmpty()) return "\"\""
        val needsQuote = token.any { it.isWhitespace() || it in setOf('"', '\'', '$', '&', ';', '(', ')', '*', '[', ']', '<', '>', '|') }
        return if (needsQuote) "\"${token.replace("\"", "\\\"")}\"" else token
    }
}

object YtDlpCommandBuilder {

    fun buildDownloadCommand(
        config: DownloadConfig,
        stagingDir: String,
        archiveFilePath: String? = null,
    ): YtDlpCommandSpec {
        val args = mutableListOf<Pair<String, String?>>()

        // Always emit clean newline progress, allow resuming partial files, avoid filesystem mtime issues on Android
        args += "--no-mtime" to null
        args += "--newline" to null
        args += "--progress" to null
        args += "--continue" to null

        val template = config.filenameTemplate.trim().ifBlank { DownloadConfig.DEFAULT_FILENAME_TEMPLATE }
        val outputPath = if (stagingDir.isNotBlank()) {
            File(stagingDir, template).absolutePath
        } else {
            template
        }
        args += "-o" to outputPath

        if (config.mode == DownloadMode.CUSTOM) {
            appendCommonNetworkAndAuth(args, config, archiveFilePath)
            appendTokenizedRawArgs(args, config.customRawArgs)
            return YtDlpCommandSpec(url = config.url.trim(), args = args)
        }

        if (!config.playlistItemsSpec.isNullOrBlank()) {
            args += "--yes-playlist" to null
            args += "--playlist-items" to config.playlistItemsSpec.trim()
        } else {
            args += "--no-playlist" to null
        }

        when (config.mode) {
            DownloadMode.VIDEO -> buildVideoOptions(args, config)
            DownloadMode.AUDIO -> buildAudioOptions(args, config)
            DownloadMode.CUSTOM -> Unit
        }

        // Trimming & chapters splitting
        if (config.trimSections.isNotEmpty()) {
            config.trimSections.forEach { section ->
                if (section.endSeconds > section.startSeconds) {
                    args += "--download-sections" to section.toYtDlpArg()
                }
            }
            if (config.forceKeyframesAtCuts) {
                args += "--force-keyframes-at-cuts" to null
            }
        }
        if (config.splitChapters) {
            args += "--split-chapters" to null
        }

        // Subtitles
        if (config.writeSubtitles || config.writeAutoSubtitles) {
            if (config.writeSubtitles) {
                args += "--write-subs" to null
            }
            if (config.writeAutoSubtitles) {
                args += "--write-auto-subs" to null
            }
            val langs = config.subtitleLanguages
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            if (langs.isNotEmpty()) {
                args += "--sub-langs" to langs.joinToString(",")
            }
            if (config.convertSubtitlesToSrt) {
                args += "--convert-subs" to "srt"
            }
            if (config.embedSubtitles && config.mode == DownloadMode.VIDEO) {
                args += "--embed-subs" to null
            }
        }

        // SponsorBlock
        if (config.sponsorBlockMode != SponsorBlockMode.OFF && config.sponsorBlockCategories.isNotEmpty()) {
            val cats = config.sponsorBlockCategories.joinToString(",") { it.ytDlpKey }
            when (config.sponsorBlockMode) {
                SponsorBlockMode.MARK -> args += "--sponsorblock-mark" to cats
                SponsorBlockMode.REMOVE -> args += "--sponsorblock-remove" to cats
                SponsorBlockMode.OFF -> Unit
            }
        }

        // Live stream
        if (config.liveFromStart) {
            args += "--live-from-start" to null
        }

        // Network, acceleration, retries, cookies, archive
        appendCommonNetworkAndAuth(args, config, archiveFilePath)

        // Optional trailing raw arguments even in Video/Audio mode
        if (config.customRawArgs.isNotBlank()) {
            appendTokenizedRawArgs(args, config.customRawArgs)
        }

        return YtDlpCommandSpec(url = config.url.trim(), args = args)
    }

    private fun buildVideoOptions(
        args: MutableList<Pair<String, String?>>,
        config: DownloadConfig,
    ) {
        val explicitSelector = config.explicitFormatSelector?.trim()?.takeIf { it.isNotEmpty() }
        val formatSelector = explicitSelector ?: buildVideoFormatSelector(config)
        args += "-f" to formatSelector

        val sortCriteria = mutableListOf<String>()
        config.videoCodecPreference.sortSpec?.let { sortCriteria += it }
        if (config.videoContainer == VideoContainer.MP4 && config.videoCodecPreference.sortSpec == null) {
            sortCriteria += "ext:mp4:m4a"
        } else if (config.videoContainer == VideoContainer.WEBM && config.videoCodecPreference.sortSpec == null) {
            sortCriteria += "ext:webm"
        }
        if (sortCriteria.isNotEmpty() && explicitSelector == null) {
            args += "-S" to sortCriteria.joinToString(",")
        }

        args += "--merge-output-format" to config.videoContainer.ext

        if (config.embedMetadata) {
            args += "--embed-metadata" to null
        }
        if (config.embedChapters) {
            args += "--embed-chapters" to null
        }
        if (config.embedThumbnail && config.videoContainer != VideoContainer.WEBM) {
            args += "--embed-thumbnail" to null
        }
    }

    private fun buildVideoFormatSelector(config: DownloadConfig): String {
        val height = config.qualityHeight
        return if (height != null && height > 0) {
            "bestvideo[height<=$height]+bestaudio/best[height<=$height]/best"
        } else {
            "bestvideo+bestaudio/best"
        }
    }

    private fun buildAudioOptions(
        args: MutableList<Pair<String, String?>>,
        config: DownloadConfig,
    ) {
        val explicitSelector = config.explicitFormatSelector?.trim()?.takeIf { it.isNotEmpty() }
        args += "-f" to (explicitSelector ?: "bestaudio/best")
        args += "-x" to null
        args += "--audio-format" to config.audioFormat.ytDlpArg
        if (config.audioFormat != AudioFormat.WAV && config.audioFormat != AudioFormat.FLAC) {
            args += "--audio-quality" to config.audioBitrate.ytDlpQuality
        }
        if (config.embedMetadata && config.audioFormat != AudioFormat.WAV) {
            args += "--embed-metadata" to null
        }
        if (config.embedThumbnail && config.audioFormat != AudioFormat.WAV) {
            args += "--embed-thumbnail" to null
        }
        if (config.embedChapters && config.audioFormat == AudioFormat.M4A) {
            args += "--embed-chapters" to null
        }
    }

    private fun appendCommonNetworkAndAuth(
        args: MutableList<Pair<String, String?>>,
        config: DownloadConfig,
        archiveFilePath: String?,
    ) {
        if (!config.cookiesFilePath.isNullOrBlank()) {
            args += "--cookies" to config.cookiesFilePath
        }
        if (config.proxyUrl.isNotBlank()) {
            args += "--proxy" to config.proxyUrl.trim()
        }
        if (config.rateLimit.isNotBlank()) {
            args += "--limit-rate" to config.rateLimit.trim()
        }
        if (config.useAria2c) {
            args += "--downloader" to "libaria2c.so"
            args += "--downloader-args" to "aria2c:-x 16 -s 16 -k 1M"
        } else if (config.concurrentFragments > 1) {
            args += "-N" to config.concurrentFragments.coerceIn(1, 16).toString()
        }
        if (config.retries >= 0) {
            args += "--retries" to config.retries.toString()
            args += "--fragment-retries" to config.retries.toString()
        }
        if (config.useDownloadArchive && !archiveFilePath.isNullOrBlank()) {
            args += "--download-archive" to archiveFilePath
        }
    }

    fun tokenizeArguments(rawArgs: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var inSingleQuote = false
        var inDoubleQuote = false
        var escaping = false

        for (ch in rawArgs) {
            when {
                escaping -> {
                    current.append(ch)
                    escaping = false
                }
                ch == '\\' && !inSingleQuote -> {
                    escaping = true
                }
                ch == '\'' && !inDoubleQuote -> {
                    inSingleQuote = !inSingleQuote
                }
                ch == '"' && !inSingleQuote -> {
                    inDoubleQuote = !inDoubleQuote
                }
                ch.isWhitespace() && !inSingleQuote && !inDoubleQuote -> {
                    if (current.isNotEmpty()) {
                        tokens += current.toString()
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            tokens += current.toString()
        }
        return tokens
    }

    private fun appendTokenizedRawArgs(
        args: MutableList<Pair<String, String?>>,
        rawArgs: String,
    ) {
        val tokens = tokenizeArguments(rawArgs)
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            val next = tokens.getOrNull(i + 1)
            if (token.startsWith("-") && next != null && !next.startsWith("-")) {
                args += token to next
                i += 2
            } else {
                args += token to null
                i += 1
            }
        }
    }
}
