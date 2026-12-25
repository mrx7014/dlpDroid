package com.dlpdroid.app.core.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class YtDlpUpdateChannel {
    STABLE,
    NIGHTLY,
}

enum class SupportedLanguage(
    val bcp47Tag: String,
    val nativeName: String,
) {
    SYSTEM("", ""),
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية"),
    FRENCH("fr", "Français"),
    CHINESE_SIMPLIFIED("zh-CN", "简体中文"),
    SPANISH("es", "Español"),
    THAI("th", "ไทย"),
    INDONESIAN("id", "Bahasa Indonesia"),
    HINDI("hi", "हिन्दी"),
    GERMAN("de", "Deutsch"),
    PORTUGUESE("pt", "Português"),
    RUSSIAN("ru", "Русский"),
    TURKISH("tr", "Türkçe");

    companion object {
        fun fromTag(tag: String): SupportedLanguage =
            entries.firstOrNull { it.bcp47Tag.equals(tag, ignoreCase = true) } ?: SYSTEM
    }
}

data class AppSettings(
    val saveTreeUri: String? = null,
    val saveFolderDisplayName: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val amoledBlack: Boolean = false,
    val languageTag: String = "",
    val ytDlpChannel: YtDlpUpdateChannel = YtDlpUpdateChannel.STABLE,
    val ytDlpVersion: String = "",
    val maxParallelDownloads: Int = 2,
    val smartClipboardEnabled: Boolean = true,
    val defaultVideoContainer: VideoContainer = VideoContainer.MP4,
    val defaultVideoCodec: VideoCodecPreference = VideoCodecPreference.AUTO,
    val defaultAudioFormat: AudioFormat = AudioFormat.MP3,
    val defaultAudioBitrate: AudioBitrate = AudioBitrate.K192,
    val embedThumbnail: Boolean = true,
    val embedMetadata: Boolean = true,
    val embedChapters: Boolean = true,
    val useAria2c: Boolean = false,
    val concurrentFragments: Int = 4,
    val retries: Int = 10,
    val rateLimit: String = "",
    val proxyUrl: String = "",
    val filenameTemplate: String = DownloadConfig.DEFAULT_FILENAME_TEMPLATE,
    val useDownloadArchive: Boolean = false,
    val sponsorBlockMode: SponsorBlockMode = SponsorBlockMode.OFF,
    val sponsorBlockCategories: Set<SponsorBlockCategory> = emptySet(),
    val cookiesConfigured: Boolean = false,
)
