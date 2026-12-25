package com.dlpdroid.app.core.util

import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.MediaFormat
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.TrimSection

data class FormatSizeEstimate(
    val bytes: Long,
    val isExact: Boolean,
)

object FormatSelectionHelper {

    fun resolveExplicitFormatSelector(
        mode: DownloadMode,
        mediaInfo: MediaInfo?,
        selectedVideoFormatId: String?,
        selectedAudioFormatId: String?,
    ): String? {
        val videoId = selectedVideoFormatId?.trim()?.takeIf { it.isNotEmpty() }
        val audioId = selectedAudioFormatId?.trim()?.takeIf { it.isNotEmpty() }

        return when (mode) {
            DownloadMode.AUDIO -> audioId
            DownloadMode.VIDEO -> {
                val videoFmt = videoId?.let { id ->
                    mediaInfo?.formats?.firstOrNull { it.formatId == id }
                }
                when {
                    videoId != null && audioId != null -> "$videoId+$audioId"
                    videoId != null && videoFmt != null && videoFmt.isVideoOnly ->
                        "$videoId+bestaudio/$videoId"
                    videoId != null -> videoId
                    audioId != null -> "bestvideo+$audioId/best"
                    else -> null
                }
            }
            DownloadMode.CUSTOM -> null
        }
    }

    fun estimateFormatSize(
        format: MediaFormat,
        durationSeconds: Long,
    ): FormatSizeEstimate? {
        val exact = format.filesizeBytes?.takeIf { it > 0L }
        if (exact != null) {
            return FormatSizeEstimate(bytes = exact, isExact = true)
        }
        val approx = format.filesizeApproxBytes?.takeIf { it > 0L }
        if (approx != null) {
            return FormatSizeEstimate(bytes = approx, isExact = false)
        }
        if (durationSeconds > 0L) {
            val kbps = format.tbr?.takeIf { it > 0.0 }
                ?: format.vbr?.takeIf { it > 0.0 }
                ?: format.abr?.takeIf { it > 0.0 }
            if (kbps != null) {
                val estimated = ((kbps * 1000.0 / 8.0) * durationSeconds).toLong()
                if (estimated > 0L) {
                    return FormatSizeEstimate(bytes = estimated, isExact = false)
                }
            }
        }
        return null
    }

    fun resolveEffectiveTrimSections(
        explicitSections: List<TrimSection>,
        sliderStartSec: Long,
        sliderEndSec: Long,
        durationSeconds: Long,
    ): List<TrimSection> {
        if (explicitSections.isNotEmpty()) {
            return explicitSections.filter { it.endSeconds > it.startSeconds }
        }
        if (durationSeconds > 0L &&
            sliderEndSec > sliderStartSec &&
            (sliderStartSec > 0L || sliderEndSec < durationSeconds)
        ) {
            return listOf(TrimSection(startSeconds = sliderStartSec, endSeconds = sliderEndSec))
        }
        return emptyList()
    }
}
