package com.dlpdroid.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dlpdroid.app.core.model.AppSettings
import com.dlpdroid.app.core.model.AudioBitrate
import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.ThemeMode
import com.dlpdroid.app.core.model.VideoCodecPreference
import com.dlpdroid.app.core.model.VideoContainer
import com.dlpdroid.app.core.model.YtDlpUpdateChannel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "dlpdroid_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val SAVE_TREE_URI = stringPreferencesKey("save_tree_uri")
        val SAVE_FOLDER_NAME = stringPreferencesKey("save_folder_name")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val LANGUAGE_TAG = stringPreferencesKey("language_tag")
        val YTDLP_CHANNEL = stringPreferencesKey("ytdlp_channel")
        val YTDLP_VERSION = stringPreferencesKey("ytdlp_version")
        val MAX_PARALLEL = intPreferencesKey("max_parallel_downloads")
        val SMART_CLIPBOARD = booleanPreferencesKey("smart_clipboard_enabled")
        val DEFAULT_CONTAINER = stringPreferencesKey("default_video_container")
        val DEFAULT_CODEC = stringPreferencesKey("default_video_codec")
        val DEFAULT_AUDIO_FORMAT = stringPreferencesKey("default_audio_format")
        val DEFAULT_AUDIO_BITRATE = stringPreferencesKey("default_audio_bitrate")
        val EMBED_THUMBNAIL = booleanPreferencesKey("embed_thumbnail")
        val EMBED_METADATA = booleanPreferencesKey("embed_metadata")
        val EMBED_CHAPTERS = booleanPreferencesKey("embed_chapters")
        val USE_ARIA2C = booleanPreferencesKey("use_aria2c")
        val CONCURRENT_FRAGMENTS = intPreferencesKey("concurrent_fragments")
        val RETRIES = intPreferencesKey("retries")
        val RATE_LIMIT = stringPreferencesKey("rate_limit")
        val PROXY_URL = stringPreferencesKey("proxy_url")
        val FILENAME_TEMPLATE = stringPreferencesKey("filename_template")
        val USE_ARCHIVE = booleanPreferencesKey("use_download_archive")
        val SPONSORBLOCK_MODE = stringPreferencesKey("sponsorblock_mode")
        val SPONSORBLOCK_CATEGORIES = stringSetPreferencesKey("sponsorblock_categories")
        val COOKIES_CONFIGURED = booleanPreferencesKey("cookies_configured")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs -> prefs.toAppSettings() }

    suspend fun getSnapshot(): AppSettings = settingsFlow.first()

    suspend fun setSaveFolder(treeUri: String?, displayName: String) {
        context.settingsDataStore.edit { prefs ->
            if (treeUri.isNullOrBlank()) {
                prefs.remove(Keys.SAVE_TREE_URI)
                prefs.remove(Keys.SAVE_FOLDER_NAME)
            } else {
                prefs[Keys.SAVE_TREE_URI] = treeUri
                prefs[Keys.SAVE_FOLDER_NAME] = displayName
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAmoledBlack(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AMOLED_BLACK] = enabled }
    }

    suspend fun setLanguageTag(tag: String) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE_TAG] = tag }
    }

    suspend fun setYtDlpChannel(channel: YtDlpUpdateChannel) {
        context.settingsDataStore.edit { it[Keys.YTDLP_CHANNEL] = channel.name }
    }

    suspend fun setYtDlpVersion(version: String) {
        context.settingsDataStore.edit { it[Keys.YTDLP_VERSION] = version }
    }

    suspend fun setMaxParallelDownloads(count: Int) {
        context.settingsDataStore.edit { it[Keys.MAX_PARALLEL] = count.coerceIn(1, 4) }
    }

    suspend fun setSmartClipboard(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SMART_CLIPBOARD] = enabled }
    }

    suspend fun setDefaultVideoContainer(container: VideoContainer) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_CONTAINER] = container.name }
    }

    suspend fun setDefaultVideoCodec(codec: VideoCodecPreference) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_CODEC] = codec.name }
    }

    suspend fun setDefaultAudioFormat(format: AudioFormat) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_AUDIO_FORMAT] = format.name }
    }

    suspend fun setDefaultAudioBitrate(bitrate: AudioBitrate) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_AUDIO_BITRATE] = bitrate.name }
    }

    suspend fun setEmbedOptions(thumbnail: Boolean, metadata: Boolean, chapters: Boolean) {
        context.settingsDataStore.edit {
            it[Keys.EMBED_THUMBNAIL] = thumbnail
            it[Keys.EMBED_METADATA] = metadata
            it[Keys.EMBED_CHAPTERS] = chapters
        }
    }

    suspend fun setUseAria2c(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_ARIA2C] = enabled }
    }

    suspend fun setConcurrentFragments(fragments: Int) {
        context.settingsDataStore.edit { it[Keys.CONCURRENT_FRAGMENTS] = fragments.coerceIn(1, 16) }
    }

    suspend fun setRetries(retries: Int) {
        context.settingsDataStore.edit { it[Keys.RETRIES] = retries.coerceIn(0, 50) }
    }

    suspend fun setRateLimit(rateLimit: String) {
        context.settingsDataStore.edit { it[Keys.RATE_LIMIT] = rateLimit.trim() }
    }

    suspend fun setProxyUrl(proxyUrl: String) {
        context.settingsDataStore.edit { it[Keys.PROXY_URL] = proxyUrl.trim() }
    }

    suspend fun setFilenameTemplate(template: String) {
        context.settingsDataStore.edit {
            it[Keys.FILENAME_TEMPLATE] = template.trim().ifBlank { DownloadConfig.DEFAULT_FILENAME_TEMPLATE }
        }
    }

    suspend fun setUseDownloadArchive(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_ARCHIVE] = enabled }
    }

    suspend fun setSponsorBlock(mode: SponsorBlockMode, categories: Set<SponsorBlockCategory>) {
        context.settingsDataStore.edit {
            it[Keys.SPONSORBLOCK_MODE] = mode.name
            it[Keys.SPONSORBLOCK_CATEGORIES] = categories.map { c -> c.name }.toSet()
        }
    }

    suspend fun setCookiesConfigured(configured: Boolean) {
        context.settingsDataStore.edit { it[Keys.COOKIES_CONFIGURED] = configured }
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        saveTreeUri = this[Keys.SAVE_TREE_URI],
        saveFolderDisplayName = this[Keys.SAVE_FOLDER_NAME].orEmpty(),
        themeMode = enumOrDefault(this[Keys.THEME_MODE], ThemeMode.SYSTEM),
        dynamicColor = this[Keys.DYNAMIC_COLOR] ?: true,
        amoledBlack = this[Keys.AMOLED_BLACK] ?: false,
        languageTag = this[Keys.LANGUAGE_TAG].orEmpty(),
        ytDlpChannel = enumOrDefault(this[Keys.YTDLP_CHANNEL], YtDlpUpdateChannel.STABLE),
        ytDlpVersion = this[Keys.YTDLP_VERSION].orEmpty(),
        maxParallelDownloads = (this[Keys.MAX_PARALLEL] ?: 2).coerceIn(1, 4),
        smartClipboardEnabled = this[Keys.SMART_CLIPBOARD] ?: true,
        defaultVideoContainer = enumOrDefault(this[Keys.DEFAULT_CONTAINER], VideoContainer.MP4),
        defaultVideoCodec = enumOrDefault(this[Keys.DEFAULT_CODEC], VideoCodecPreference.AUTO),
        defaultAudioFormat = enumOrDefault(this[Keys.DEFAULT_AUDIO_FORMAT], AudioFormat.MP3),
        defaultAudioBitrate = enumOrDefault(this[Keys.DEFAULT_AUDIO_BITRATE], AudioBitrate.K192),
        embedThumbnail = this[Keys.EMBED_THUMBNAIL] ?: true,
        embedMetadata = this[Keys.EMBED_METADATA] ?: true,
        embedChapters = this[Keys.EMBED_CHAPTERS] ?: true,
        useAria2c = this[Keys.USE_ARIA2C] ?: false,
        concurrentFragments = (this[Keys.CONCURRENT_FRAGMENTS] ?: 4).coerceIn(1, 16),
        retries = (this[Keys.RETRIES] ?: 10).coerceIn(0, 50),
        rateLimit = this[Keys.RATE_LIMIT].orEmpty(),
        proxyUrl = this[Keys.PROXY_URL].orEmpty(),
        filenameTemplate = this[Keys.FILENAME_TEMPLATE]
            ?.takeIf { it.isNotBlank() }
            ?: DownloadConfig.DEFAULT_FILENAME_TEMPLATE,
        useDownloadArchive = this[Keys.USE_ARCHIVE] ?: false,
        sponsorBlockMode = enumOrDefault(this[Keys.SPONSORBLOCK_MODE], SponsorBlockMode.OFF),
        sponsorBlockCategories = this[Keys.SPONSORBLOCK_CATEGORIES]
            ?.mapNotNull { name -> runCatching { SponsorBlockCategory.valueOf(name) }.getOrNull() }
            ?.toSet()
            ?: emptySet(),
        cookiesConfigured = this[Keys.COOKIES_CONFIGURED] ?: false,
    )

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T =
        if (name == null) fallback else runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
}
