package com.dlpdroid.app.feature.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.AudioBitrate
import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.VideoContainer
import com.dlpdroid.app.core.model.YtDlpError
import com.dlpdroid.app.core.ui.components.ExpressiveConnectedButtonGroup
import com.dlpdroid.app.core.ui.components.ExpressiveLoadingBanner
import com.dlpdroid.app.core.ui.components.ExpressiveSplitActionButton
import com.dlpdroid.app.core.ui.components.ExpressiveToggleOption
import com.dlpdroid.app.core.ui.components.SplitMenuAction
import com.dlpdroid.app.core.util.Formatters
import com.dlpdroid.app.feature.queue.DownloadTaskCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenQueue: () -> Unit,
    bottomBarPadding: PaddingValues = PaddingValues(bottom = 96.dp),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Smart clipboard inspection whenever screen resumes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onClipboardInspected(readClipboardText(context))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                HomeUiEvent.DownloadStarted -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.download_started_snackbar))
                }
                is HomeUiEvent.CopyCommand -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("yt-dlp", event.command))
                    snackbarHostState.showSnackbar(context.getString(R.string.command_copied))
                }
            }
        }
    }

    if (uiState.isSearchSheetOpen) {
        YouTubeSearchSheet(
            query = uiState.searchQuery,
            isSearching = uiState.isSearchingYouTube,
            results = uiState.searchResults,
            error = uiState.searchError,
            onQueryChanged = viewModel::onYouTubeSearchQueryChanged,
            onSearch = viewModel::runYouTubeSearch,
            onInspectResult = viewModel::inspectSearchResult,
            onDownloadResult = viewModel::quickDownloadSearchResult,
            onDismiss = viewModel::closeYouTubeSearch,
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    FilledTonalIconButton(onClick = viewModel::openYouTubeSearch) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.search_youtube_title),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    FilledTonalIconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.nav_settings),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomBarPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Smart Clipboard Detection Banner
            item(key = "clipboard_banner") {
                AnimatedVisibility(
                    visible = uiState.clipboardDetectedUrl != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    uiState.clipboardDetectedUrl?.let { detectedUrl ->
                        ClipboardDetectedCard(
                            url = detectedUrl,
                            onUse = viewModel::useClipboardUrl,
                            onDismiss = viewModel::dismissClipboardBanner,
                        )
                    }
                }
            }

            // URL Input Card (Paste, In-App YouTube Search, Analyze)
            item(key = "url_input_card") {
                UrlInputCard(
                    url = uiState.urlInput,
                    isAnalyzing = uiState.isAnalyzing,
                    onUrlChanged = viewModel::onUrlInputChanged,
                    onPaste = { viewModel.pasteUrl(readClipboardText(context)) },
                    onOpenYouTubeSearch = viewModel::openYouTubeSearch,
                    onClear = viewModel::clearUrl,
                    onAnalyze = viewModel::analyzeUrl,
                )
            }

            // Loading Indicator while fetching media metadata
            item(key = "loading_indicator") {
                AnimatedVisibility(
                    visible = uiState.isAnalyzing,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    ExpressiveLoadingBanner(
                        label = stringResource(R.string.action_analyzing),
                        contained = true,
                    )
                }
            }

            // Error Card
            item(key = "analyze_error") {
                AnimatedVisibility(
                    visible = uiState.analyzeError != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    uiState.analyzeError?.let { error ->
                        ErrorFeedbackCard(error = error)
                    }
                }
            }

            // Real Media Preview Card
            item(key = "media_preview") {
                AnimatedVisibility(
                    visible = uiState.mediaInfo != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    uiState.mediaInfo?.let { info ->
                        MediaPreviewCard(info = info)
                    }
                }
            }

            // Playlists & Channels Selector (when analyzed URL is a playlist or channel)
            val playlistEntries = uiState.mediaInfo?.takeIf { it.isPlaylist }?.entries.orEmpty()
            if (playlistEntries.isNotEmpty()) {
                item(key = "playlist_section") {
                    PlaylistSection(
                        entries = playlistEntries,
                        selectedIndices = uiState.selectedPlaylistIndices,
                        rangeInput = uiState.playlistRangeInput,
                        itemQualityOverrides = uiState.playlistItemQualityOverrides,
                        useDownloadArchive = uiState.useDownloadArchive,
                        onSelectAll = viewModel::selectAllPlaylistItems,
                        onSelectNone = viewModel::clearPlaylistSelection,
                        onInvertSelection = viewModel::invertPlaylistSelection,
                        onRangeInputChanged = viewModel::onPlaylistRangeInputChanged,
                        onApplyRange = viewModel::applyPlaylistIndexRange,
                        onToggleItem = viewModel::togglePlaylistItem,
                        onSetItemQuality = viewModel::setPlaylistItemQuality,
                        onToggleUseDownloadArchive = viewModel::toggleUseDownloadArchive,
                        onEnqueueSelected = viewModel::enqueueSelectedPlaylistItems,
                    )
                }
            }

            // Download Mode & Format Options Card
            item(key = "download_options") {
                DownloadOptionsCard(
                    uiState = uiState,
                    onSelectMode = viewModel::selectMode,
                    onSelectHeight = viewModel::selectQualityHeight,
                    onSelectContainer = viewModel::selectVideoContainer,
                    onSelectAudioFormat = viewModel::selectAudioFormat,
                    onSelectAudioBitrate = viewModel::selectAudioBitrate,
                    onToggleEmbedThumbnail = viewModel::toggleEmbedThumbnail,
                    onToggleEmbedMetadata = viewModel::toggleEmbedMetadata,
                    onToggleEmbedChapters = viewModel::toggleEmbedChapters,
                    onDownload = viewModel::startDownload,
                    onQuickBestVideo = viewModel::startQuickBestVideo,
                    onQuickAudioMp3 = viewModel::startQuickAudioMp3,
                    onCopyCommand = viewModel::copyCurrentCommand,
                )
            }

            // All Real Formats Explorer (resolution up to 8K, fps, codec, HDR, size)
            item(key = "formats_explorer") {
                FormatExplorerSection(
                    mediaInfo = uiState.mediaInfo,
                    selectedVideoFormatId = uiState.selectedVideoFormatId,
                    selectedAudioFormatId = uiState.selectedAudioFormatId,
                    resolvedSelector = uiState.resolvedExplicitFormatSelector,
                    videoCodecPreference = uiState.videoCodecPreference,
                    onSelectVideoCodecPreference = viewModel::selectVideoCodecPreference,
                    onToggleFormat = viewModel::toggleFormatSelection,
                    onClearSelection = viewModel::clearFormatSelection,
                )
            }

            // Trimming & Chapters (--download-sections, --force-keyframes-at-cuts, --split-chapters)
            item(key = "trimming_section") {
                TrimmingSection(
                    mediaInfo = uiState.mediaInfo,
                    trimStartSec = uiState.trimStartSec,
                    trimEndSec = uiState.trimEndSec,
                    trimSections = uiState.trimSections,
                    forceKeyframesAtCuts = uiState.forceKeyframesAtCuts,
                    splitChapters = uiState.splitChapters,
                    onUpdateTrimRange = viewModel::updateTrimRange,
                    onAddTrimSection = viewModel::addCurrentTrimSection,
                    onAddChapterSection = viewModel::addChapterAsTrimSection,
                    onRemoveTrimSection = viewModel::removeTrimSection,
                    onClearTrimSections = viewModel::clearTrimSections,
                    onToggleForceKeyframes = viewModel::toggleForceKeyframesAtCuts,
                    onToggleSplitChapters = viewModel::toggleSplitChapters,
                )
            }

            // Subtitles (manual, auto-generated, multi-language, SRT conversion, embed vs separate)
            item(key = "subtitles_section") {
                SubtitlesSection(
                    mediaInfo = uiState.mediaInfo,
                    mode = uiState.mode,
                    writeSubtitles = uiState.writeSubtitles,
                    writeAutoSubtitles = uiState.writeAutoSubtitles,
                    selectedLanguages = uiState.selectedSubtitleLanguages,
                    convertToSrt = uiState.convertSubtitlesToSrt,
                    embedSubtitles = uiState.embedSubtitles,
                    searchQuery = uiState.subtitleSearchQuery,
                    onToggleWriteSubtitles = viewModel::toggleWriteSubtitles,
                    onToggleWriteAutoSubtitles = viewModel::toggleWriteAutoSubtitles,
                    onToggleLanguage = viewModel::toggleSubtitleLanguage,
                    onSearchQueryChanged = viewModel::onSubtitleSearchQueryChanged,
                    onToggleConvertToSrt = viewModel::toggleConvertSubtitlesToSrt,
                    onSetEmbedSubtitles = viewModel::setEmbedSubtitles,
                )
            }

            // Phase 4: SponsorBlock (Mark / Remove selected categories)
            item(key = "sponsorblock_section") {
                SponsorBlockSection(
                    mode = uiState.sponsorBlockMode,
                    categories = uiState.sponsorBlockCategories,
                    onSelectMode = viewModel::selectSponsorBlockMode,
                    onToggleCategory = viewModel::toggleSponsorBlockCategory,
                )
            }

            // Phase 4: Advanced Extras (live stream, aria2c, fragments, retries, rate limit, proxy, template, cookies)
            item(key = "advanced_extras_section") {
                AdvancedExtrasSection(
                    liveFromStart = uiState.liveFromStart,
                    useAria2c = uiState.useAria2c,
                    concurrentFragments = uiState.concurrentFragments,
                    retries = uiState.retries,
                    rateLimit = uiState.rateLimit,
                    proxyUrl = uiState.proxyUrl,
                    filenameTemplate = uiState.filenameTemplate,
                    hasCookies = uiState.hasCookies,
                    onToggleLiveFromStart = viewModel::toggleLiveFromStart,
                    onToggleAria2c = viewModel::toggleUseAria2c,
                    onConcurrentFragmentsChanged = viewModel::setConcurrentFragments,
                    onRetriesChanged = viewModel::setRetries,
                    onRateLimitChanged = viewModel::onRateLimitChanged,
                    onProxyUrlChanged = viewModel::onProxyUrlChanged,
                    onFilenameTemplateChanged = viewModel::onFilenameTemplateChanged,
                    onOpenSettings = onOpenSettings,
                )
            }

            // Active & Recent Downloads Header
            item(key = "downloads_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.active_downloads_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (uiState.recentTasks.isNotEmpty()) {
                        TextButton(onClick = onOpenQueue) {
                            Text(stringResource(R.string.nav_queue))
                        }
                    }
                }
            }

            if (uiState.recentTasks.isEmpty()) {
                item(key = "empty_downloads") {
                    EmptyDownloadsCard()
                }
            } else {
                items(
                    items = uiState.recentTasks,
                    key = { it.id },
                ) { task ->
                    DownloadTaskCard(
                        task = task,
                        onPause = { viewModel.pauseTask(task.id) },
                        onResume = { viewModel.resumeTask(task.id) },
                        onCancel = { viewModel.cancelTask(task.id) },
                        onRetry = { viewModel.retryTask(task.id) },
                        onDelete = { viewModel.deleteTask(task.id) },
                        onOpen = {
                            val uri = task.outputUris.firstOrNull().orEmpty()
                            val mime = if (task.config.mode == DownloadMode.AUDIO) "audio/*" else "video/*"
                            Formatters.openMediaUri(context, uri, mime)
                        },
                        onShare = {
                            val uri = task.outputUris.firstOrNull().orEmpty()
                            val mime = if (task.config.mode == DownloadMode.AUDIO) "audio/*" else "video/*"
                            Formatters.shareMediaUri(context, uri, mime, task.title)
                        },
                        onViewLog = onOpenQueue,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardDetectedCard(
    url: String,
    onUse: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(imageVector = Icons.Rounded.Link, contentDescription = null)
                Text(
                    text = stringResource(R.string.clipboard_detected_title),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Text(
                text = url,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.clipboard_dismiss))
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(onClick = onUse) {
                    Text(stringResource(R.string.clipboard_use_link))
                }
            }
        }
    }
}

@Composable
private fun UrlInputCard(
    url: String,
    isAnalyzing: Boolean,
    onUrlChanged: (String) -> Unit,
    onPaste: () -> Unit,
    onOpenYouTubeSearch: () -> Unit,
    onClear: () -> Unit,
    onAnalyze: () -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = url,
                onValueChange = onUrlChanged,
                label = { Text(stringResource(R.string.url_input_label)) },
                placeholder = { Text(stringResource(R.string.url_input_placeholder)) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(onSearch = { onAnalyze() }),
                trailingIcon = {
                    if (url.isNotEmpty()) {
                        IconButton(onClick = onClear) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = stringResource(R.string.action_clear),
                            )
                        }
                    } else {
                        IconButton(onClick = onPaste) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = stringResource(R.string.action_paste),
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssistChip(
                    onClick = onPaste,
                    label = { Text(stringResource(R.string.action_paste)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                AssistChip(
                    onClick = onOpenYouTubeSearch,
                    label = { Text(stringResource(R.string.search_youtube_button)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.TravelExplore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                Spacer(Modifier.weight(1f))
                FilledTonalButton(
                    onClick = onAnalyze,
                    enabled = url.isNotBlank() && !isAnalyzing,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_analyze))
                }
            }
        }
    }
}

@Composable
private fun ErrorFeedbackCard(error: YtDlpError) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(error.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(error.messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                )
                error.hintRes?.let { hintRes ->
                    Text(
                        text = stringResource(hintRes),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaPreviewCard(info: MediaInfo) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            if (info.bestThumbnailUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    AsyncImage(
                        model = info.bestThumbnailUrl,
                        contentDescription = info.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (info.isLive) {
                            Surface(
                                color = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.live_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        } else if (info.durationSeconds > 0L) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.78f),
                                contentColor = Color.White,
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = Formatters.formatDuration(info.durationSeconds),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (info.channel.isNotBlank()) {
                        Text(
                            text = info.channel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    if (info.isPlaylist) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.playlist_badge, info.playlistCount),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else if (info.formats.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.formats_count, info.formats.size),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadOptionsCard(
    uiState: HomeUiState,
    onSelectMode: (DownloadMode) -> Unit,
    onSelectHeight: (Int?) -> Unit,
    onSelectContainer: (VideoContainer) -> Unit,
    onSelectAudioFormat: (AudioFormat) -> Unit,
    onSelectAudioBitrate: (AudioBitrate) -> Unit,
    onToggleEmbedThumbnail: () -> Unit,
    onToggleEmbedMetadata: () -> Unit,
    onToggleEmbedChapters: () -> Unit,
    onDownload: () -> Unit,
    onQuickBestVideo: () -> Unit,
    onQuickAudioMp3: () -> Unit,
    onCopyCommand: () -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ExpressiveConnectedButtonGroup(
                options = listOf(
                    ExpressiveToggleOption(
                        value = DownloadMode.VIDEO,
                        label = stringResource(R.string.mode_video),
                        icon = Icons.Rounded.Videocam,
                    ),
                    ExpressiveToggleOption(
                        value = DownloadMode.AUDIO,
                        label = stringResource(R.string.mode_audio),
                        icon = Icons.Rounded.Audiotrack,
                    ),
                ),
                selected = if (uiState.mode == DownloadMode.AUDIO) DownloadMode.AUDIO else DownloadMode.VIDEO,
                onSelect = onSelectMode,
            )

            AnimatedContent(
                targetState = uiState.mode == DownloadMode.AUDIO,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mode_options_transition",
            ) { isAudio ->
                if (!isAudio) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.section_video_options),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        val heights = remember(uiState.mediaInfo) {
                            val detected = uiState.mediaInfo?.availableHeights.orEmpty()
                            if (detected.isNotEmpty()) detected else listOf(4320, 2160, 1440, 1080, 720, 480, 360)
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilterChip(
                                selected = uiState.selectedQualityHeight == null && uiState.selectedVideoFormatId == null,
                                onClick = { onSelectHeight(null) },
                                label = { Text(stringResource(R.string.quality_best)) },
                                leadingIcon = if (uiState.selectedQualityHeight == null && uiState.selectedVideoFormatId == null) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                            )
                            heights.forEach { height ->
                                val selected = uiState.selectedQualityHeight == height && uiState.selectedVideoFormatId == null
                                val label = when (height) {
                                    4320 -> "8K (4320p)"
                                    2160 -> "4K (2160p)"
                                    1440 -> "2K (1440p)"
                                    else -> "${height}p"
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectHeight(height) },
                                    label = { Text(label) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.container_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveConnectedButtonGroup(
                            options = VideoContainer.entries.map {
                                ExpressiveToggleOption(value = it, label = it.label)
                            },
                            selected = uiState.videoContainer,
                            onSelect = onSelectContainer,
                            tonal = true,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.section_audio_options),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Text(
                            text = stringResource(R.string.audio_format_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            AudioFormat.entries.forEach { fmt ->
                                val selected = uiState.audioFormat == fmt
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectAudioFormat(fmt) },
                                    label = { Text(fmt.label) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                )
                            }
                        }

                        if (uiState.audioFormat != AudioFormat.WAV && uiState.audioFormat != AudioFormat.FLAC) {
                            Text(
                                text = stringResource(R.string.audio_bitrate_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AudioBitrate.entries.forEach { bitrate ->
                                    val selected = uiState.audioBitrate == bitrate
                                    val text = if (bitrate == AudioBitrate.BEST) {
                                        stringResource(R.string.bitrate_best)
                                    } else {
                                        bitrate.label
                                    }
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectAudioBitrate(bitrate) },
                                        label = { Text(text) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Metadata / Thumbnail / Chapters embed chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = uiState.embedThumbnail,
                    onClick = onToggleEmbedThumbnail,
                    label = { Text(stringResource(R.string.option_embed_thumbnail)) },
                )
                FilterChip(
                    selected = uiState.embedMetadata,
                    onClick = onToggleEmbedMetadata,
                    label = { Text(stringResource(R.string.option_embed_metadata)) },
                )
                if (uiState.mode == DownloadMode.VIDEO) {
                    FilterChip(
                        selected = uiState.embedChapters,
                        onClick = onToggleEmbedChapters,
                        label = { Text(stringResource(R.string.option_embed_chapters)) },
                    )
                }
            }

            // Expressive Split Button for primary download + quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                ExpressiveSplitActionButton(
                    primaryLabel = stringResource(R.string.action_download),
                    primaryIcon = Icons.Rounded.Download,
                    enabled = uiState.urlInput.isNotBlank(),
                    onPrimaryClick = onDownload,
                    menuActions = listOf(
                        SplitMenuAction(
                            label = stringResource(R.string.action_quick_best_video),
                            icon = Icons.Rounded.HighQuality,
                            onClick = onQuickBestVideo,
                        ),
                        SplitMenuAction(
                            label = stringResource(R.string.action_quick_audio_mp3),
                            icon = Icons.Rounded.Audiotrack,
                            onClick = onQuickAudioMp3,
                        ),
                        SplitMenuAction(
                            label = stringResource(R.string.action_copy_command),
                            icon = Icons.Rounded.ContentCopy,
                            onClick = onCopyCommand,
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun EmptyDownloadsCard() {
    OutlinedCard(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = stringResource(R.string.empty_downloads_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.empty_downloads_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun readClipboardText(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
