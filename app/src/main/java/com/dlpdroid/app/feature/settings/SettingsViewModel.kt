package com.dlpdroid.app.feature.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.AppSettings
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.ThemeMode
import com.dlpdroid.app.core.model.YtDlpUpdateChannel
import com.dlpdroid.app.core.storage.CookieManagerStore
import com.dlpdroid.app.core.storage.DownloadArchiveManager
import com.dlpdroid.app.core.util.Formatters
import com.dlpdroid.app.core.ytdlp.EngineUpdateOutcome
import com.dlpdroid.app.core.ytdlp.YtDlpEngine
import com.dlpdroid.app.core.ytdlp.YtDlpErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isUpdatingYtDlp: Boolean = false,
    val hasCookiesFile: Boolean = false,
    val archiveEntryCount: Int = 0,
)

sealed interface SettingsUiEvent {
    data class UpdateSuccess(val version: String) : SettingsUiEvent
    data object AlreadyUpToDate : SettingsUiEvent
    data object CookiesImported : SettingsUiEvent
    data object CookiesCleared : SettingsUiEvent
    data object ArchiveCleared : SettingsUiEvent
    data class ErrorMessage(val titleRes: Int, val messageRes: Int) : SettingsUiEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val cookieManagerStore: CookieManagerStore,
    private val archiveManager: DownloadArchiveManager,
    private val ytDlpEngine: YtDlpEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SettingsUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SettingsUiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _uiState.update {
                    it.copy(
                        settings = settings,
                        hasCookiesFile = cookieManagerStore.hasCookies(),
                    )
                }
            }
        }
        refreshStorageStats()
        viewModelScope.launch {
            runCatching { ytDlpEngine.getVersion() }
                .onSuccess { version ->
                    if (version.isNotBlank()) {
                        settingsRepository.setYtDlpVersion(version)
                    }
                }
        }
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            val count = archiveManager.getEntryCount()
            val hasCookies = cookieManagerStore.hasCookies()
            _uiState.update {
                it.copy(
                    archiveEntryCount = count,
                    hasCookiesFile = hasCookies,
                )
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }

    fun setAmoledBlack(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAmoledBlack(enabled) }
    }

    fun setLanguage(tag: String) {
        viewModelScope.launch {
            settingsRepository.setLanguageTag(tag)
            Formatters.applyAppLanguage(tag)
        }
    }

    fun setSaveFolderUri(treeUri: Uri?) {
        viewModelScope.launch {
            if (treeUri == null) {
                settingsRepository.setSaveFolder(null, "")
                return@launch
            }
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(treeUri, flags) }
            val name = DocumentFile.fromTreeUri(context, treeUri)?.name
                ?: treeUri.lastPathSegment
                ?: treeUri.toString()
            settingsRepository.setSaveFolder(treeUri.toString(), name)
        }
    }

    // Cookies
    fun importCookiesFromUri(uri: Uri) {
        viewModelScope.launch {
            val ok = cookieManagerStore.importCookiesFromUri(uri)
            if (ok) {
                settingsRepository.setCookiesConfigured(true)
                _uiState.update { it.copy(hasCookiesFile = true) }
                _events.tryEmit(SettingsUiEvent.CookiesImported)
            }
        }
    }

    suspend fun saveWebViewNetscapeCookies(content: String): Boolean {
        val ok = cookieManagerStore.saveNetscapeCookies(content)
        if (ok) {
            settingsRepository.setCookiesConfigured(true)
            _uiState.update { it.copy(hasCookiesFile = true) }
        }
        return ok
    }

    fun clearCookies() {
        viewModelScope.launch {
            cookieManagerStore.clearCookies()
            settingsRepository.setCookiesConfigured(false)
            _uiState.update { it.copy(hasCookiesFile = false) }
            _events.tryEmit(SettingsUiEvent.CookiesCleared)
        }
    }

    // Network, aria2c & Queue
    fun setMaxParallelDownloads(count: Int) {
        viewModelScope.launch { settingsRepository.setMaxParallelDownloads(count) }
    }

    fun setUseAria2c(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseAria2c(enabled) }
    }

    fun setConcurrentFragments(count: Int) {
        viewModelScope.launch { settingsRepository.setConcurrentFragments(count) }
    }

    fun setRetries(count: Int) {
        viewModelScope.launch { settingsRepository.setRetries(count) }
    }

    fun setSmartClipboard(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSmartClipboard(enabled) }
    }

    fun setRateLimit(value: String) {
        viewModelScope.launch { settingsRepository.setRateLimit(value) }
    }

    fun setProxyUrl(value: String) {
        viewModelScope.launch { settingsRepository.setProxyUrl(value) }
    }

    // Defaults & Archive
    fun setFilenameTemplate(template: String) {
        viewModelScope.launch { settingsRepository.setFilenameTemplate(template) }
    }

    fun resetFilenameTemplate() {
        viewModelScope.launch { settingsRepository.setFilenameTemplate(DownloadConfig.DEFAULT_FILENAME_TEMPLATE) }
    }

    fun setUseDownloadArchive(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseDownloadArchive(enabled) }
    }

    fun clearDownloadArchive() {
        viewModelScope.launch {
            archiveManager.clearArchive()
            _uiState.update { it.copy(archiveEntryCount = 0) }
            _events.tryEmit(SettingsUiEvent.ArchiveCleared)
        }
    }

    fun setSponsorBlockMode(mode: SponsorBlockMode) {
        viewModelScope.launch {
            val current = _uiState.value.settings.sponsorBlockCategories
            val cats = if (mode != SponsorBlockMode.OFF && current.isEmpty()) {
                setOf(SponsorBlockCategory.SPONSOR)
            } else {
                current
            }
            settingsRepository.setSponsorBlock(mode, cats)
        }
    }

    fun toggleSponsorBlockCategory(category: SponsorBlockCategory) {
        viewModelScope.launch {
            val current = _uiState.value.settings
            val updated = if (category in current.sponsorBlockCategories) {
                current.sponsorBlockCategories - category
            } else {
                current.sponsorBlockCategories + category
            }
            settingsRepository.setSponsorBlock(current.sponsorBlockMode, updated)
        }
    }

    // yt-dlp Updater
    fun setYtDlpChannel(channel: YtDlpUpdateChannel) {
        viewModelScope.launch { settingsRepository.setYtDlpChannel(channel) }
    }

    fun updateYtDlpNow() {
        if (_uiState.value.isUpdatingYtDlp) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingYtDlp = true) }
            try {
                val result = ytDlpEngine.updateBinary(_uiState.value.settings.ytDlpChannel)
                if (result.version.isNotBlank()) {
                    settingsRepository.setYtDlpVersion(result.version)
                }
                when (result.outcome) {
                    EngineUpdateOutcome.UPDATED ->
                        _events.tryEmit(SettingsUiEvent.UpdateSuccess(result.version))
                    EngineUpdateOutcome.ALREADY_UP_TO_DATE ->
                        _events.tryEmit(SettingsUiEvent.AlreadyUpToDate)
                }
            } catch (t: Throwable) {
                val mapped = YtDlpErrorMapper.map(t)
                _events.tryEmit(SettingsUiEvent.ErrorMessage(mapped.titleRes, mapped.messageRes))
            } finally {
                _uiState.update { it.copy(isUpdatingYtDlp = false) }
            }
        }
    }
}
