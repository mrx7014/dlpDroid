package com.dlpdroid.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DownloadMode {
    VIDEO,
    AUDIO,
    CUSTOM,
}

@Serializable
enum class VideoContainer(val ext: String, val label: String) {
    MP4("mp4", "MP4"),
    MKV("mkv", "MKV"),
    WEBM("webm", "WebM"),
}

@Serializable
enum class VideoCodecPreference(val sortSpec: String?, val label: String) {
    AUTO(null, "Auto"),
    H264("vcodec:h264", "H.264"),
    VP9("vcodec:vp9", "VP9"),
    AV1("vcodec:av01", "AV1"),
}

@Serializable
enum class AudioFormat(val ytDlpArg: String, val ext: String, val label: String) {
    MP3("mp3", "mp3", "MP3"),
    M4A("m4a", "m4a", "M4A"),
    OPUS("opus", "opus", "Opus"),
    FLAC("flac", "flac", "FLAC"),
    WAV("wav", "wav", "WAV"),
}

@Serializable
enum class AudioBitrate(val ytDlpQuality: String, val label: String) {
    BEST("0", "Best"),
    K320("320K", "320 kbps"),
    K256("256K", "256 kbps"),
    K192("192K", "192 kbps"),
    K128("128K", "128 kbps"),
    K96("96K", "96 kbps"),
    K64("64K", "64 kbps"),
}

@Serializable
data class TrimSection(
    val startSeconds: Long,
    val endSeconds: Long,
) {
    fun toYtDlpArg(): String = "*${formatTimestamp(startSeconds)}-${formatTimestamp(endSeconds)}"

    companion object {
        fun formatTimestamp(totalSeconds: Long): String {
            val clamped = totalSeconds.coerceAtLeast(0L)
            val hours = clamped / 3600L
            val minutes = (clamped % 3600L) / 60L
            val seconds = clamped % 60L
            return "%02d:%02d:%02d".format(hours, minutes, seconds)
        }

        fun parseTimestamp(input: String): Long? {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return null
            val parts = trimmed.split(":")
            if (parts.size !in 1..3) return null
            val numbers = parts.map { it.toLongOrNull() ?: return null }
            if (numbers.any { it < 0L }) return null
            return when (numbers.size) {
                1 -> numbers[0]
                2 -> numbers[0] * 60L + numbers[1]
                3 -> numbers[0] * 3600L + numbers[1] * 60L + numbers[2]
                else -> null
            }
        }
    }
}

@Serializable
enum class SponsorBlockMode {
    OFF,
    MARK,
    REMOVE,
}

@Serializable
enum class SponsorBlockCategory(val ytDlpKey: String) {
    SPONSOR("sponsor"),
    SELFPROMO("selfpromo"),
    INTERACTION("interaction"),
    INTRO("intro"),
    OUTRO("outro"),
    PREVIEW("preview"),
    FILLER("filler"),
    MUSIC_OFFTOPIC("music_offtopic"),
}

@Serializable
data class DownloadConfig(
    val url: String,
    val mode: DownloadMode = DownloadMode.VIDEO,
    val qualityHeight: Int? = null,
    val explicitFormatSelector: String? = null,
    val videoContainer: VideoContainer = VideoContainer.MP4,
    val videoCodecPreference: VideoCodecPreference = VideoCodecPreference.AUTO,
    val audioFormat: AudioFormat = AudioFormat.MP3,
    val audioBitrate: AudioBitrate = AudioBitrate.K192,
    val embedThumbnail: Boolean = true,
    val embedMetadata: Boolean = true,
    val embedChapters: Boolean = true,
    val trimSections: List<TrimSection> = emptyList(),
    val forceKeyframesAtCuts: Boolean = false,
    val splitChapters: Boolean = false,
    val writeSubtitles: Boolean = false,
    val writeAutoSubtitles: Boolean = false,
    val subtitleLanguages: List<String> = emptyList(),
    val convertSubtitlesToSrt: Boolean = true,
    val embedSubtitles: Boolean = false,
    val sponsorBlockMode: SponsorBlockMode = SponsorBlockMode.OFF,
    val sponsorBlockCategories: Set<SponsorBlockCategory> = emptySet(),
    val liveFromStart: Boolean = false,
    val useAria2c: Boolean = false,
    val concurrentFragments: Int = 4,
    val retries: Int = 10,
    val rateLimit: String = "",
    val proxyUrl: String = "",
    val filenameTemplate: String = DEFAULT_FILENAME_TEMPLATE,
    val useDownloadArchive: Boolean = false,
    val cookiesFilePath: String? = null,
    val playlistItemsSpec: String? = null,
    val customRawArgs: String = "",
) {
    companion object {
        const val DEFAULT_FILENAME_TEMPLATE = "%(title).150B [%(id)s].%(ext)s"
    }
}
