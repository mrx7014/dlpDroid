package com.dlpdroid.app.core.util

import com.dlpdroid.app.core.model.AudioBitrate
import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode

enum class PlaylistItemQuality(
    val height: Int?,
    val isAudioMp3: Boolean,
    val label: String,
) {
    DEFAULT(null, false, "Default"),
    BEST(null, false, "Best"),
    Q2160(2160, false, "4K"),
    Q1080(1080, false, "1080p"),
    Q720(720, false, "720p"),
    Q480(480, false, "480p"),
    AUDIO_MP3(null, true, "MP3"),
}

object PlaylistRangeParser {

    /**
     * Parses yt-dlp style index specifications like "1-5, 8, 12-15, 20-" into 1-based indices within [1..maxCount].
     */
    fun parseIndexRange(spec: String, maxCount: Int): Set<Int> {
        if (maxCount <= 0 || spec.isBlank()) return emptySet()
        val result = linkedSetOf<Int>()
        val tokens = spec.split(',', ';', ' ')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        for (token in tokens) {
            if ('-' in token) {
                val parts = token.split('-', limit = 2)
                val rawStart = parts[0].trim()
                val rawEnd = parts[1].trim()
                val start = if (rawStart.isEmpty()) 1 else rawStart.toIntOrNull() ?: continue
                val end = if (rawEnd.isEmpty()) maxCount else rawEnd.toIntOrNull() ?: continue
                val low = minOf(start, end).coerceAtLeast(1)
                val high = maxOf(start, end).coerceAtMost(maxCount)
                if (low <= high) {
                    for (idx in low..high) {
                        result += idx
                    }
                }
            } else {
                val single = token.toIntOrNull() ?: continue
                if (single in 1..maxCount) {
                    result += single
                }
            }
        }
        return result
    }

    fun applyItemQualityOverride(
        baseConfig: DownloadConfig,
        entryUrl: String,
        override: PlaylistItemQuality,
    ): DownloadConfig {
        val cleaned = baseConfig.copy(
            url = entryUrl.trim(),
            playlistItemsSpec = null,
            explicitFormatSelector = if (override == PlaylistItemQuality.DEFAULT) baseConfig.explicitFormatSelector else null,
        )
        return when (override) {
            PlaylistItemQuality.DEFAULT -> cleaned
            PlaylistItemQuality.BEST -> cleaned.copy(
                mode = DownloadMode.VIDEO,
                qualityHeight = null,
                explicitFormatSelector = null,
            )
            PlaylistItemQuality.Q2160,
            PlaylistItemQuality.Q1080,
            PlaylistItemQuality.Q720,
            PlaylistItemQuality.Q480,
            -> cleaned.copy(
                mode = DownloadMode.VIDEO,
                qualityHeight = override.height,
                explicitFormatSelector = null,
            )
            PlaylistItemQuality.AUDIO_MP3 -> cleaned.copy(
                mode = DownloadMode.AUDIO,
                qualityHeight = null,
                explicitFormatSelector = null,
                audioFormat = AudioFormat.MP3,
                audioBitrate = AudioBitrate.K192,
                embedThumbnail = true,
                embedMetadata = true,
            )
        }
    }
}
