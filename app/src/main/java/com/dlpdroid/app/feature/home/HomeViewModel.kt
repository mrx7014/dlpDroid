package com.dlpdroid.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dlpdroid.app.core.datastore.SettingsRepository
import com.dlpdroid.app.core.model.AppSettings
import com.dlpdroid.app.core.model.AudioBitrate
import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.ChapterInfo
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.DownloadTask
import com.dlpdroid.app.core.model.MediaFormat
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.PlaylistEntry
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.TrimSection
import com.dlpdroid.app.core.model.VideoCodecPreference
import com.dlpdroid.app.core.model.VideoContainer
import com.dlpdroid.app.core.model.YtDlpError
import com.dlpdroid.app.core.storage.CookieManagerStore
import com.dlpdroid.app.core.util.FormatSelectionHelper
import com.dlpdroid.app.core.util.Formatters
import com.dlpdroid.app.core.util.PlaylistItemQuality
import com.dlpdroid.app.core.util.PlaylistRangeParser
import com.dlpdroid.app.core.worker.DownloadQueueCoordinator
import com.dlpdroid.app.core.ytdlp.YtDlpCommandBuilder
import com.dlpdroid.app.core.ytdlp.YtDlpEngine
import com.dlpdroid.app.core.ytdlp.YtDlpErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToLong
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val urlInput: String = "",
    val clipboardDetectedUrl: String? = null,
    val isAnalyzing: Boolean = false,
    val mediaInfo: MediaInfo? = null,
    val analyzeError: YtDlpError? = null,
    val mode: DownloadMode = DownloadMode.VIDEO,
    val selectedQualityHeight: Int? = null,
    val selectedVideoFormatId: String? = null,
    val selectedAudioFormatId: String? = null,
    val videoContainer: VideoContainer = VideoContainer.MP4,
    val videoCodecPreference: VideoCodecPreference = VideoCodecPreference.AUTO,
    val audioFormat: AudioFormat = AudioFormat.MP3,
    val audioBitrate: AudioBitrate = AudioBitrate.K192,
    val embedThumbnail: Boolean = true,
    val embedMetadata: Boolean = true,
    val embedChapters: Boolean = true,
    // Trimming & Chapters
    val trimStartSec: Long = 0L,
    val trimEndSec: Long = 0L,
    val trimSections: List<TrimSection> = emptyList(),
    val forceKeyframesAtCuts: Boolean = false,
    val splitChapters: Boolean = false,
    // Subtitles
    val writeSubtitles: Boolean = false,
    val writeAutoSubtitles: Boolean = false,
    val selectedSubtitleLanguages: Set<String> = emptySet(),
    val convertSubtitlesToSrt: Boolean = true,
    val embedSubtitles: Boolean = false,
    val subtitleSearchQuery: String = "",
    // Playlists & Channels
    val selectedPlaylistIndices: Set<Int> = emptySet(),
    val playlistRangeInput: String = "",
    val playlistItemQualityOverrides: Map<Int, PlaylistItemQuality> = emptyMap(),
    val useDownloadArchive: Boolean = false,
    // SponsorBlock
    val sponsorBlockMode: SponsorBlockMode = SponsorBlockMode.OFF,
    val sponsorBlockCategories: Set<SponsorBlockCategory> = setOf(SponsorBlockCategory.SPONSOR),
    // Advanced Extras
    val liveFromStart: Boolean = false,
    val useAria2c: Boolean = false,
    val concurrentFragments: Int = 4,
    val retries: Int = 10,
    val rateLimit: String = "",
    val proxyUrl: String = "",
    val filenameTemplate: String = DownloadConfig.DEFAULT_FILENAME_TEMPLATE,
    val hasCookies: Boolean = false,
    // In-App YouTube Search
    val isSearchSheetOpen: Boolean = false,
    val searchQuery: String = "",
    val isSearchingYouTube: Boolean = false,
    val searchResults: List<PlaylistEntry> = emptyList(),
    val searchError: YtDlpError? = null,
    val recentTasks: List<DownloadTask> = emptyList(),
) {
    val resolvedExplicitFormatSelector: String?
        get() = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = mode,
            mediaInfo = mediaInfo,
            selectedVideoFormatId = selectedVideoFormatId,
            selectedAudioFormatId = selectedAudioFormatId,
        )
}

sealed interface HomeUiEvent {
    data object DownloadStarted : HomeUiEvent
    data class CopyCommand(val command: String) : HomeUiEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ytDlpEngine: YtDlpEngine,
    private val settingsRepository: SettingsRepository,
    private val cookieManagerStore: CookieManagerStore,
    private val queueCoordinator: DownloadQueueCoordinator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeUiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<HomeUiEvent> = _events.asSharedFlow()

    private var analyzeJob: Job? = null
    private var searchJob: Job? = null
    private var lastDismissedClipboardUrl: String? = null
    private var latestSettings: AppSettings = AppSettings()

    init {
        viewModelScope.launch {
            val initial = settingsRepository.settingsFlow.first()
            latestSettings = initial
            _uiState.update { state ->
                state.copy(
                    videoContainer = initial.defaultVideoContainer,
                    videoCodecPreference = initial.defaultVideoCodec,
                    audioFormat = initial.defaultAudioFormat,
                    audioBitrate = initial.defaultAudioBitrate,
                    embedThumbnail = initial.embedThumbnail,
                    embedMetadata = initial.embedMetadata,
                    embedChapters = initial.embedChapters,
                    useDownloadArchive = initial.useDownloadArchive,
                    sponsorBlockMode = initial.sponsorBlockMode,
                    sponsorBlockCategories = initial.sponsorBlockCategories.ifEmpty {
                        setOf(SponsorBlockCategory.SPONSOR)
                    },
                    useAria2c = initial.useAria2c,
                    concurrentFragments = initial.concurrentFragments,
                    retries = initial.retries,
                    rateLimit = initial.rateLimit,
                    proxyUrl = initial.proxyUrl,
                    filenameTemplate = initial.filenameTemplate,
                    hasCookies = cookieManagerStore.hasCookies(),
                )
            }
            settingsRepository.settingsFlow.collect { updated ->
                latestSettings = updated
                _uiState.update { it.copy(hasCookies = cookieManagerStore.hasCookies()) }
            }
        }

        viewModelScope.launch {
            queueCoordinator.observeAllTasks().collect { tasks ->
                _uiState.update { it.copy(recentTasks = tasks.take(5)) }
            }
        }
    }

    fun onUrlInputChanged(value: String) {
        _uiState.update { state ->
            val clearPreview = state.mediaInfo != null && value.trim() != state.mediaInfo.url
            if (clearPreview) {
                state.copy(
                    urlInput = value,
                    analyzeError = null,
                    mediaInfo = null,
                    selectedVideoFormatId = null,
                    selectedAudioFormatId = null,
                    trimStartSec = 0L,
                    trimEndSec = 0L,
                    trimSections = emptyList(),
                    selectedSubtitleLanguages = emptySet(),
                    subtitleSearchQuery = "",
                    selectedPlaylistIndices = emptySet(),
                    playlistRangeInput = "",
                    playlistItemQualityOverrides = emptyMap(),
                )
            } else {
                state.copy(
                    urlInput = value,
                    analyzeError = null,
                )
            }
        }
    }

    fun clearUrl() {
        analyzeJob?.cancel()
        _uiState.update {
            it.copy(
                urlInput = "",
                isAnalyzing = false,
                mediaInfo = null,
                analyzeError = null,
                selectedQualityHeight = null,
                selectedVideoFormatId = null,
                selectedAudioFormatId = null,
                trimStartSec = 0L,
                trimEndSec = 0L,
                trimSections = emptyList(),
                forceKeyframesAtCuts = false,
                splitChapters = false,
                writeSubtitles = false,
                writeAutoSubtitles = false,
                selectedSubtitleLanguages = emptySet(),
                subtitleSearchQuery = "",
                selectedPlaylistIndices = emptySet(),
                playlistRangeInput = "",
                playlistItemQualityOverrides = emptyMap(),
                liveFromStart = false,
            )
        }
    }

    fun onSharedTextReceived(sharedText: String) {
        val url = Formatters.extractFirstUrl(sharedText) ?: return
        _uiState.update {
            it.copy(
                urlInput = url,
                clipboardDetectedUrl = null,
                analyzeError = null,
            )
        }
        analyzeUrl()
    }

    fun onClipboardInspected(clipboardText: String?) {
        _uiState.update { it.copy(hasCookies = cookieManagerStore.hasCookies()) }
        if (!latestSettings.smartClipboardEnabled) return
        val detected = Formatters.extractFirstUrl(clipboardText) ?: return
        val current = _uiState.value.urlInput.trim()
        if (detected == current || detected == lastDismissedClipboardUrl) return
        _uiState.update { it.copy(clipboardDetectedUrl = detected) }
    }

    fun useClipboardUrl() {
        val url = _uiState.value.clipboardDetectedUrl ?: return
        lastDismissedClipboardUrl = url
        _uiState.update {
            it.copy(
                urlInput = url,
                clipboardDetectedUrl = null,
                analyzeError = null,
            )
        }
        analyzeUrl()
    }

    fun dismissClipboardBanner() {
        lastDismissedClipboardUrl = _uiState.value.clipboardDetectedUrl
        _uiState.update { it.copy(clipboardDetectedUrl = null) }
    }

    fun pasteUrl(clipboardText: String?) {
        val extracted = Formatters.extractFirstUrl(clipboardText) ?: clipboardText?.trim().orEmpty()
        if (extracted.isBlank()) return
        _uiState.update {
            it.copy(
                urlInput = extracted,
                clipboardDetectedUrl = null,
                analyzeError = null,
            )
        }
        if (Formatters.isLikelyMediaUrl(extracted)) {
            analyzeUrl()
        }
    }

    fun analyzeUrl() {
        val rawUrl = Formatters.extractFirstUrl(_uiState.value.urlInput)
            ?: _uiState.value.urlInput.trim()
        if (rawUrl.isBlank()) return

        analyzeJob?.cancel()
        analyzeJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    urlInput = rawUrl,
                    isAnalyzing = true,
                    analyzeError = null,
                )
            }
            try {
                val info = ytDlpEngine.fetchMediaInfo(
                    url = rawUrl,
                    cookiesFilePath = cookieManagerStore.getCookiesPathIfPresent(),
                    proxyUrl = _uiState.value.proxyUrl.ifBlank { latestSettings.proxyUrl },
                )
                _uiState.update { state ->
                    val availableHeights = info.availableHeights
                    val preservedHeight = state.selectedQualityHeight?.takeIf { it in availableHeights }
                    val defaultPlaylistSelection = if (info.isPlaylist) {
                        info.entries.map { it.index }.toSet()
                    } else {
                        emptySet()
                    }
                    state.copy(
                        isAnalyzing = false,
                        mediaInfo = info,
                        selectedQualityHeight = preservedHeight,
                        selectedVideoFormatId = null,
                        selectedAudioFormatId = null,
                        trimStartSec = 0L,
                        trimEndSec = info.durationSeconds.coerceAtLeast(0L),
                        trimSections = emptyList(),
                        splitChapters = false,
                        selectedSubtitleLanguages = emptySet(),
                        subtitleSearchQuery = "",
                        selectedPlaylistIndices = defaultPlaylistSelection,
                        playlistRangeInput = "",
                        playlistItemQualityOverrides = emptyMap(),
                        liveFromStart = info.isLive,
                        analyzeError = null,
                    )
                }
            } catch (t: Throwable) {
                val mapped = YtDlpErrorMapper.map(t)
                if (mapped !is YtDlpError.Cancelled) {
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            analyzeError = mapped,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isAnalyzing = false) }
                }
            }
        }
    }

    // In-App YouTube Search
    fun openYouTubeSearch() {
        _uiState.update { it.copy(isSearchSheetOpen = true, searchError = null) }
    }

    fun closeYouTubeSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(isSearchSheetOpen = false, isSearchingYouTube = false) }
    }

    fun onYouTubeSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchError = null) }
    }

    fun runYouTubeSearch() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isBlank()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearchingYouTube = true, searchError = null) }
            try {
                val result = ytDlpEngine.searchYouTube(
                    query = query,
                    maxResults = 15,
                    proxyUrl = _uiState.value.proxyUrl.ifBlank { latestSettings.proxyUrl },
                )
                _uiState.update {
                    it.copy(
                        isSearchingYouTube = false,
                        searchResults = result.entries,
                        searchError = null,
                    )
                }
            } catch (t: Throwable) {
                val mapped = YtDlpErrorMapper.map(t)
                if (mapped !is YtDlpError.Cancelled) {
                    _uiState.update {
                        it.copy(
                            isSearchingYouTube = false,
                            searchError = mapped,
                        )
                    }
                } else {
                    _uiState.update { it.copy(isSearchingYouTube = false) }
                }
            }
        }
    }

    fun inspectSearchResult(entry: PlaylistEntry) {
        if (entry.url.isBlank()) return
        _uiState.update {
            it.copy(
                isSearchSheetOpen = false,
                urlInput = entry.url,
                analyzeError = null,
            )
        }
        analyzeUrl()
    }

    fun quickDownloadSearchResult(entry: PlaylistEntry) {
        if (entry.url.isBlank()) return
        val base = buildCurrentConfig(overrideUrl = entry.url) ?: return
        viewModelScope.launch {
            queueCoordinator.enqueueDownload(
                config = base.copy(explicitFormatSelector = null),
                title = entry.title.ifBlank { entry.url },
                channel = entry.channel,
                thumbnailUrl = entry.thumbnailUrl,
            )
            _events.tryEmit(HomeUiEvent.DownloadStarted)
        }
    }

    // Playlists & Channels
    fun selectAllPlaylistItems() {
        val entries = _uiState.value.mediaInfo?.entries.orEmpty()
        _uiState.update { it.copy(selectedPlaylistIndices = entries.map { e -> e.index }.toSet()) }
    }

    fun clearPlaylistSelection() {
        _uiState.update { it.copy(selectedPlaylistIndices = emptySet()) }
    }

    fun invertPlaylistSelection() {
        val all = _uiState.value.mediaInfo?.entries.orEmpty().map { it.index }.toSet()
        _uiState.update { state ->
            state.copy(selectedPlaylistIndices = all - state.selectedPlaylistIndices)
        }
    }

    fun onPlaylistRangeInputChanged(spec: String) {
        _uiState.update { it.copy(playlistRangeInput = spec) }
    }

    fun applyPlaylistIndexRange() {
        val state = _uiState.value
        val maxCount = state.mediaInfo?.entries?.size ?: 0
        if (maxCount <= 0) return
        val parsed = PlaylistRangeParser.parseIndexRange(state.playlistRangeInput, maxCount)
        _uiState.update { it.copy(selectedPlaylistIndices = parsed) }
    }

    fun togglePlaylistItem(index: Int) {
        _uiState.update { state ->
            val updated = if (index in state.selectedPlaylistIndices) {
                state.selectedPlaylistIndices - index
            } else {
                state.selectedPlaylistIndices + index
            }
            state.copy(selectedPlaylistIndices = updated)
        }
    }

    fun setPlaylistItemQuality(index: Int, quality: PlaylistItemQuality) {
        _uiState.update { state ->
            val updated = state.playlistItemQualityOverrides.toMutableMap()
            if (quality == PlaylistItemQuality.DEFAULT) {
                updated.remove(index)
            } else {
                updated[index] = quality
            }
            state.copy(playlistItemQualityOverrides = updated)
        }
    }

    fun toggleUseDownloadArchive() {
        _uiState.update { it.copy(useDownloadArchive = !it.useDownloadArchive) }
    }

    fun enqueueSelectedPlaylistItems() {
        val state = _uiState.value
        val entries = state.mediaInfo?.entries.orEmpty()
        val selected = entries.filter { it.index in state.selectedPlaylistIndices && it.url.isNotBlank() }
        if (selected.isEmpty()) return
        val base = buildCurrentConfig() ?: return

        viewModelScope.launch {
            for (entry in selected) {
                val qualityOverride = state.playlistItemQualityOverrides[entry.index] ?: PlaylistItemQuality.DEFAULT
                val itemConfig = PlaylistRangeParser.applyItemQualityOverride(
                    baseConfig = base,
                    entryUrl = entry.url,
                    override = qualityOverride,
                )
                queueCoordinator.enqueueDownload(
                    config = itemConfig,
                    title = entry.title.ifBlank { entry.url },
                    channel = entry.channel.ifBlank { state.mediaInfo?.channel.orEmpty() },
                    thumbnailUrl = entry.thumbnailUrl.ifBlank { state.mediaInfo?.bestThumbnailUrl.orEmpty() },
                )
            }
            _events.tryEmit(HomeUiEvent.DownloadStarted)
        }
    }

    fun selectMode(mode: DownloadMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun selectQualityHeight(height: Int?) {
        _uiState.update {
            it.copy(
                selectedQualityHeight = height,
                selectedVideoFormatId = null,
            )
        }
    }

    fun selectVideoContainer(container: VideoContainer) {
        _uiState.update { it.copy(videoContainer = container) }
    }

    fun selectVideoCodecPreference(preference: VideoCodecPreference) {
        _uiState.update { it.copy(videoCodecPreference = preference) }
    }

    fun toggleFormatSelection(format: MediaFormat) {
        _uiState.update { state ->
            when {
                format.isAudioOnly -> {
                    val nextAudio = if (state.selectedAudioFormatId == format.formatId) null else format.formatId
                    state.copy(selectedAudioFormatId = nextAudio)
                }
                format.isVideoOnly -> {
                    val nextVideo = if (state.selectedVideoFormatId == format.formatId) null else format.formatId
                    state.copy(
                        mode = if (nextVideo != null) DownloadMode.VIDEO else state.mode,
                        selectedVideoFormatId = nextVideo,
                    )
                }
                else -> {
                    val nextCombined = if (state.selectedVideoFormatId == format.formatId) null else format.formatId
                    state.copy(
                        mode = if (nextCombined != null) DownloadMode.VIDEO else state.mode,
                        selectedVideoFormatId = nextCombined,
                        selectedAudioFormatId = if (nextCombined != null) null else state.selectedAudioFormatId,
                    )
                }
            }
        }
    }

    fun clearFormatSelection() {
        _uiState.update {
            it.copy(
                selectedVideoFormatId = null,
                selectedAudioFormatId = null,
            )
        }
    }

    fun selectAudioFormat(format: AudioFormat) {
        _uiState.update { it.copy(audioFormat = format) }
    }

    fun selectAudioBitrate(bitrate: AudioBitrate) {
        _uiState.update { it.copy(audioBitrate = bitrate) }
    }

    fun toggleEmbedThumbnail() {
        _uiState.update { it.copy(embedThumbnail = !it.embedThumbnail) }
    }

    fun toggleEmbedMetadata() {
        _uiState.update { it.copy(embedMetadata = !it.embedMetadata) }
    }

    fun toggleEmbedChapters() {
        _uiState.update { it.copy(embedChapters = !it.embedChapters) }
    }

    // Trimming & Chapters
    fun updateTrimRange(startSec: Long, endSec: Long) {
        _uiState.update {
            it.copy(
                trimStartSec = startSec.coerceAtLeast(0L),
                trimEndSec = endSec.coerceAtLeast(0L),
            )
        }
    }

    fun addCurrentTrimSection() {
        _uiState.update { state ->
            if (state.trimEndSec <= state.trimStartSec) return@update state
            val candidate = TrimSection(state.trimStartSec, state.trimEndSec)
            if (candidate in state.trimSections) return@update state
            state.copy(
                trimSections = (state.trimSections + candidate).sortedBy { it.startSeconds },
            )
        }
    }

    fun addChapterAsTrimSection(chapter: ChapterInfo) {
        val start = chapter.startTimeSec.roundToLong().coerceAtLeast(0L)
        val end = chapter.endTimeSec.roundToLong()
        if (end <= start) return
        _uiState.update { state ->
            val candidate = TrimSection(start, end)
            if (candidate in state.trimSections) return@update state
            state.copy(
                trimStartSec = start,
                trimEndSec = end,
                trimSections = (state.trimSections + candidate).sortedBy { it.startSeconds },
            )
        }
    }

    fun removeTrimSection(index: Int) {
        _uiState.update { state ->
            if (index !in state.trimSections.indices) return@update state
            state.copy(trimSections = state.trimSections.toMutableList().apply { removeAt(index) })
        }
    }

    fun clearTrimSections() {
        _uiState.update { state ->
            val duration = state.mediaInfo?.durationSeconds?.coerceAtLeast(0L) ?: 0L
            state.copy(
                trimStartSec = 0L,
                trimEndSec = duration,
                trimSections = emptyList(),
            )
        }
    }

    fun toggleForceKeyframesAtCuts() {
        _uiState.update { it.copy(forceKeyframesAtCuts = !it.forceKeyframesAtCuts) }
    }

    fun toggleSplitChapters() {
        _uiState.update { it.copy(splitChapters = !it.splitChapters) }
    }

    // Subtitles
    fun toggleWriteSubtitles() {
        _uiState.update { it.copy(writeSubtitles = !it.writeSubtitles) }
    }

    fun toggleWriteAutoSubtitles() {
        _uiState.update { it.copy(writeAutoSubtitles = !it.writeAutoSubtitles) }
    }

    fun toggleSubtitleLanguage(code: String) {
        _uiState.update { state ->
            val updated = if (code in state.selectedSubtitleLanguages) {
                state.selectedSubtitleLanguages - code
            } else {
                state.selectedSubtitleLanguages + code
            }
            state.copy(selectedSubtitleLanguages = updated)
        }
    }

    fun onSubtitleSearchQueryChanged(query: String) {
        _uiState.update { it.copy(subtitleSearchQuery = query) }
    }

    fun toggleConvertSubtitlesToSrt() {
        _uiState.update { it.copy(convertSubtitlesToSrt = !it.convertSubtitlesToSrt) }
    }

    fun setEmbedSubtitles(embed: Boolean) {
        _uiState.update { it.copy(embedSubtitles = embed) }
    }

    // SponsorBlock
    fun selectSponsorBlockMode(mode: SponsorBlockMode) {
        _uiState.update { state ->
            val cats = if (mode != SponsorBlockMode.OFF && state.sponsorBlockCategories.isEmpty()) {
                setOf(SponsorBlockCategory.SPONSOR)
            } else {
                state.sponsorBlockCategories
            }
            state.copy(sponsorBlockMode = mode, sponsorBlockCategories = cats)
        }
    }

    fun toggleSponsorBlockCategory(category: SponsorBlockCategory) {
        _uiState.update { state ->
            val updated = if (category in state.sponsorBlockCategories) {
                state.sponsorBlockCategories - category
            } else {
                state.sponsorBlockCategories + category
            }
            state.copy(sponsorBlockCategories = updated)
        }
    }

    // Advanced Extras
    fun toggleLiveFromStart() {
        _uiState.update { it.copy(liveFromStart = !it.liveFromStart) }
    }

    fun toggleUseAria2c() {
        _uiState.update { it.copy(useAria2c = !it.useAria2c) }
    }

    fun setConcurrentFragments(count: Int) {
        _uiState.update { it.copy(concurrentFragments = count.coerceIn(1, 16)) }
    }

    fun setRetries(count: Int) {
        _uiState.update { it.copy(retries = count.coerceIn(0, 30)) }
    }

    fun onRateLimitChanged(value: String) {
        _uiState.update { it.copy(rateLimit = value) }
    }

    fun onProxyUrlChanged(value: String) {
        _uiState.update { it.copy(proxyUrl = value) }
    }

    fun onFilenameTemplateChanged(value: String) {
        _uiState.update { it.copy(filenameTemplate = value) }
    }

    fun startDownload() {
        val state = _uiState.value
        if (state.mediaInfo?.isPlaylist == true && state.mediaInfo.entries.isNotEmpty() && state.selectedPlaylistIndices.isNotEmpty()) {
            enqueueSelectedPlaylistItems()
            return
        }
        val config = buildCurrentConfig() ?: return
        enqueueConfig(config)
    }

    fun startQuickBestVideo() {
        val base = buildCurrentConfig() ?: return
        enqueueConfig(
            base.copy(
                mode = DownloadMode.VIDEO,
                qualityHeight = null,
                explicitFormatSelector = null,
            ),
        )
    }

    fun startQuickAudioMp3() {
        val base = buildCurrentConfig() ?: return
        enqueueConfig(
            base.copy(
                mode = DownloadMode.AUDIO,
                explicitFormatSelector = null,
                audioFormat = AudioFormat.MP3,
                audioBitrate = AudioBitrate.K192,
                embedThumbnail = true,
                embedMetadata = true,
            ),
        )
    }

    fun copyCurrentCommand() {
        val config = buildCurrentConfig() ?: return
        val cmd = YtDlpCommandBuilder.buildDownloadCommand(
            config = config,
            stagingDir = "",
        ).toDisplayCommand()
        _events.tryEmit(HomeUiEvent.CopyCommand(cmd))
    }

    fun pauseTask(taskId: String) {
        viewModelScope.launch { queueCoordinator.pauseTask(taskId) }
    }

    fun resumeTask(taskId: String) {
        viewModelScope.launch { queueCoordinator.resumeTask(taskId) }
    }

    fun cancelTask(taskId: String) {
        viewModelScope.launch { queueCoordinator.cancelTask(taskId) }
    }

    fun retryTask(taskId: String) {
        viewModelScope.launch { queueCoordinator.retryTask(taskId) }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch { queueCoordinator.deleteTask(taskId) }
    }

    private fun buildCurrentConfig(overrideUrl: String? = null): DownloadConfig? {
        val state = _uiState.value
        val url = overrideUrl?.trim()
            ?: Formatters.extractFirstUrl(state.urlInput)
            ?: state.urlInput.trim()
        if (url.isBlank()) return null

        val effectiveTrimSections = FormatSelectionHelper.resolveEffectiveTrimSections(
            explicitSections = state.trimSections,
            sliderStartSec = state.trimStartSec,
            sliderEndSec = state.trimEndSec,
            durationSeconds = state.mediaInfo?.durationSeconds ?: 0L,
        )

        return DownloadConfig(
            url = url,
            mode = state.mode,
            qualityHeight = state.selectedQualityHeight,
            explicitFormatSelector = state.resolvedExplicitFormatSelector,
            videoContainer = state.videoContainer,
            videoCodecPreference = state.videoCodecPreference,
            audioFormat = state.audioFormat,
            audioBitrate = state.audioBitrate,
            embedThumbnail = state.embedThumbnail,
            embedMetadata = state.embedMetadata,
            embedChapters = state.embedChapters,
            trimSections = effectiveTrimSections,
            forceKeyframesAtCuts = state.forceKeyframesAtCuts,
            splitChapters = state.splitChapters,
            writeSubtitles = state.writeSubtitles,
            writeAutoSubtitles = state.writeAutoSubtitles,
            subtitleLanguages = state.selectedSubtitleLanguages.toList(),
            convertSubtitlesToSrt = state.convertSubtitlesToSrt,
            embedSubtitles = state.embedSubtitles,
            sponsorBlockMode = state.sponsorBlockMode,
            sponsorBlockCategories = state.sponsorBlockCategories,
            liveFromStart = state.liveFromStart,
            useAria2c = state.useAria2c,
            concurrentFragments = state.concurrentFragments,
            retries = state.retries,
            rateLimit = state.rateLimit.trim(),
            proxyUrl = state.proxyUrl.trim(),
            filenameTemplate = state.filenameTemplate.trim().ifBlank { DownloadConfig.DEFAULT_FILENAME_TEMPLATE },
            useDownloadArchive = state.useDownloadArchive,
            cookiesFilePath = cookieManagerStore.getCookiesPathIfPresent(),
        )
    }

    private fun enqueueConfig(config: DownloadConfig) {
        val info = _uiState.value.mediaInfo
        val title = info?.title?.takeIf { it.isNotBlank() } ?: config.url
        val channel = info?.channel.orEmpty()
        val thumb = info?.bestThumbnailUrl.orEmpty()
        viewModelScope.launch {
            queueCoordinator.enqueueDownload(
                config = config,
                title = title,
                channel = channel,
                thumbnailUrl = thumb,
            )
            _events.tryEmit(HomeUiEvent.DownloadStarted)
        }
    }
}
