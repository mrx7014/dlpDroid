package com.dlpdroid.app.feature.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.SupportedLanguage
import com.dlpdroid.app.core.model.ThemeMode
import com.dlpdroid.app.core.model.YtDlpUpdateChannel
import com.dlpdroid.app.core.ui.components.ExpressiveConnectedButtonGroup
import com.dlpdroid.app.core.ui.components.ExpressiveLoadingBanner
import com.dlpdroid.app.core.ui.components.ExpressiveToggleOption
import com.dlpdroid.app.feature.home.sponsorBlockCategoryLabel
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onOpenWebViewLogin: () -> Unit,
    bottomBarPadding: PaddingValues = PaddingValues(bottom = 96.dp),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var rateLimitField by remember(settings.rateLimit) { mutableStateOf(settings.rateLimit) }
    var proxyField by remember(settings.proxyUrl) { mutableStateOf(settings.proxyUrl) }
    var templateField by remember(settings.filenameTemplate) { mutableStateOf(settings.filenameTemplate) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            viewModel.setSaveFolderUri(uri)
        }
    }

    val cookiesPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importCookiesFromUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshStorageStats()
        viewModel.events.collect { event ->
            val msg = when (event) {
                is SettingsUiEvent.UpdateSuccess ->
                    context.getString(R.string.update_success, event.version)
                SettingsUiEvent.AlreadyUpToDate ->
                    context.getString(R.string.update_already_latest)
                SettingsUiEvent.CookiesImported ->
                    context.getString(R.string.cookies_imported_snackbar)
                SettingsUiEvent.CookiesCleared ->
                    context.getString(R.string.cookies_cleared_snackbar)
                SettingsUiEvent.ArchiveCleared ->
                    context.getString(R.string.archive_cleared_snackbar)
                is SettingsUiEvent.ErrorMessage ->
                    "${context.getString(event.titleRes)}: ${context.getString(event.messageRes)}"
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.nav_settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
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
            // 1. Save Folder (SAF / MediaStore)
            item(key = "save_folder") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_save_folder),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = settings.saveFolderDisplayName.ifBlank {
                                stringResource(R.string.settings_save_folder_default)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { folderPickerLauncher.launch(null) }) {
                                Text(stringResource(R.string.settings_choose_folder))
                            }
                            if (!settings.saveTreeUri.isNullOrBlank()) {
                                TextButton(onClick = { viewModel.setSaveFolderUri(null) }) {
                                    Text(stringResource(R.string.settings_reset_folder))
                                }
                            }
                        }
                    }
                }
            }

            // 2. Cookies & Authentication (cookies.txt import + in-app WebView login)
            item(key = "cookies") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Cookie, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_cookies_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = stringResource(
                                if (uiState.hasCookiesFile) {
                                    R.string.settings_cookies_configured
                                } else {
                                    R.string.settings_cookies_not_configured
                                },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (uiState.hasCookiesFile) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { cookiesPickerLauncher.launch(arrayOf("text/*", "*/*")) },
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_cookies_import))
                            }
                            FilledTonalButton(onClick = onOpenWebViewLogin) {
                                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_cookies_webview))
                            }
                            if (uiState.hasCookiesFile) {
                                TextButton(onClick = viewModel::clearCookies) {
                                    Text(stringResource(R.string.settings_cookies_clear))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Network, aria2c & Queue
            item(key = "network_queue") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_network_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        // Parallel downloads slider (1..4)
                        val parallelState = rememberSliderState(
                            value = settings.maxParallelDownloads.coerceIn(1, 4).toFloat(),
                            steps = 2,
                            trackRange = 1f..4f,
                        )
                        LaunchedEffect(settings.maxParallelDownloads) {
                            val target = settings.maxParallelDownloads.coerceIn(1, 4).toFloat()
                            if (parallelState.value != target) parallelState.value = target
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.extra_max_parallel, settings.maxParallelDownloads),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                state = parallelState,
                                onValueChange = { v ->
                                    parallelState.value = v
                                    viewModel.setMaxParallelDownloads(v.roundToInt())
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        SettingSwitchRow(
                            title = stringResource(R.string.extra_use_aria2c),
                            checked = settings.useAria2c,
                            onCheckedChange = viewModel::setUseAria2c,
                        )

                        // Concurrent fragments slider (1..16)
                        val fragmentsState = rememberSliderState(
                            value = settings.concurrentFragments.coerceIn(1, 16).toFloat(),
                            steps = 14,
                            trackRange = 1f..16f,
                        )
                        LaunchedEffect(settings.concurrentFragments) {
                            val target = settings.concurrentFragments.coerceIn(1, 16).toFloat()
                            if (fragmentsState.value != target) fragmentsState.value = target
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.extra_concurrent_fragments, settings.concurrentFragments),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                state = fragmentsState,
                                onValueChange = { v ->
                                    fragmentsState.value = v
                                    viewModel.setConcurrentFragments(v.roundToInt())
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        // Retries slider (0..30)
                        val retriesState = rememberSliderState(
                            value = settings.retries.coerceIn(0, 30).toFloat(),
                            steps = 29,
                            trackRange = 0f..30f,
                        )
                        LaunchedEffect(settings.retries) {
                            val target = settings.retries.coerceIn(0, 30).toFloat()
                            if (retriesState.value != target) retriesState.value = target
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.extra_retries, settings.retries),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                state = retriesState,
                                onValueChange = { v ->
                                    retriesState.value = v
                                    viewModel.setRetries(v.roundToInt())
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        SettingSwitchRow(
                            title = stringResource(R.string.extra_smart_clipboard),
                            checked = settings.smartClipboardEnabled,
                            onCheckedChange = viewModel::setSmartClipboard,
                        )

                        OutlinedTextField(
                            value = rateLimitField,
                            onValueChange = { rateLimitField = it },
                            label = { Text(stringResource(R.string.extra_rate_limit)) },
                            placeholder = { Text(stringResource(R.string.extra_rate_limit_hint)) },
                            singleLine = true,
                            trailingIcon = {
                                if (rateLimitField != settings.rateLimit) {
                                    TextButton(onClick = { viewModel.setRateLimit(rateLimitField) }) {
                                        Text(stringResource(R.string.action_save))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = proxyField,
                            onValueChange = { proxyField = it },
                            label = { Text(stringResource(R.string.extra_proxy)) },
                            placeholder = { Text(stringResource(R.string.extra_proxy_hint)) },
                            singleLine = true,
                            trailingIcon = {
                                if (proxyField != settings.proxyUrl) {
                                    TextButton(onClick = { viewModel.setProxyUrl(proxyField) }) {
                                        Text(stringResource(R.string.action_save))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // 4. Default Options, Output Filename Template, SponsorBlock & Download Archive
            item(key = "defaults_archive") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_defaults_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }

                        OutlinedTextField(
                            value = templateField,
                            onValueChange = { templateField = it },
                            label = { Text(stringResource(R.string.extra_filename_template)) },
                            placeholder = { Text(stringResource(R.string.extra_filename_template_hint)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (templateField != settings.filenameTemplate) {
                                FilledTonalButton(onClick = { viewModel.setFilenameTemplate(templateField) }) {
                                    Text(stringResource(R.string.action_save))
                                }
                            }
                            TextButton(onClick = viewModel::resetFilenameTemplate) {
                                Text(stringResource(R.string.settings_reset_template))
                            }
                        }

                        // Default SponsorBlock settings
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.section_sponsorblock),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ExpressiveConnectedButtonGroup(
                            options = listOf(
                                ExpressiveToggleOption(SponsorBlockMode.OFF, stringResource(R.string.sponsorblock_off)),
                                ExpressiveToggleOption(SponsorBlockMode.MARK, stringResource(R.string.sponsorblock_mark)),
                                ExpressiveToggleOption(SponsorBlockMode.REMOVE, stringResource(R.string.sponsorblock_remove)),
                            ),
                            selected = settings.sponsorBlockMode,
                            onSelect = viewModel::setSponsorBlockMode,
                            tonal = true,
                        )
                        AnimatedVisibility(visible = settings.sponsorBlockMode != SponsorBlockMode.OFF) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                SponsorBlockCategory.entries.forEach { cat ->
                                    val selected = cat in settings.sponsorBlockCategories
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.toggleSponsorBlockCategory(cat) },
                                        label = { Text(sponsorBlockCategoryLabel(cat)) },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                    )
                                }
                            }
                        }

                        // Download archive section
                        SettingSwitchRow(
                            title = stringResource(R.string.playlist_use_archive),
                            checked = settings.useDownloadArchive,
                            onCheckedChange = viewModel::setUseDownloadArchive,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Archive, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = stringResource(R.string.settings_archive_count, uiState.archiveEntryCount),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (uiState.archiveEntryCount > 0) {
                                TextButton(onClick = viewModel::clearDownloadArchive) {
                                    Text(stringResource(R.string.settings_archive_clear))
                                }
                            }
                        }
                    }
                }
            }

            // 5. Appearance & Theme
            item(key = "appearance") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_appearance),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveConnectedButtonGroup(
                            options = listOf(
                                ExpressiveToggleOption(
                                    ThemeMode.SYSTEM,
                                    stringResource(R.string.theme_system),
                                    Icons.Rounded.BrightnessAuto,
                                ),
                                ExpressiveToggleOption(
                                    ThemeMode.LIGHT,
                                    stringResource(R.string.theme_light),
                                    Icons.Rounded.LightMode,
                                ),
                                ExpressiveToggleOption(
                                    ThemeMode.DARK,
                                    stringResource(R.string.theme_dark),
                                    Icons.Rounded.DarkMode,
                                ),
                            ),
                            selected = settings.themeMode,
                            onSelect = viewModel::setThemeMode,
                        )

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            SettingSwitchRow(
                                title = stringResource(R.string.settings_dynamic_color),
                                checked = settings.dynamicColor,
                                onCheckedChange = viewModel::setDynamicColor,
                            )
                        }

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_amoled_black),
                            checked = settings.amoledBlack,
                            onCheckedChange = viewModel::setAmoledBlack,
                        )
                    }
                }
            }

            // 6. Multi-language selector (12 languages + System, full RTL support)
            item(key = "language") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        val currentLang = SupportedLanguage.fromTag(settings.languageTag)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SupportedLanguage.entries.forEach { lang ->
                                val selected = lang == currentLang
                                val label = if (lang == SupportedLanguage.SYSTEM) {
                                    stringResource(R.string.language_system)
                                } else {
                                    lang.nativeName
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.setLanguage(lang.bcp47Tag) },
                                    label = { Text(label) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                )
                            }
                        }
                    }
                }
            }

            // 7. yt-dlp Engine Updater (Stable / Nightly)
            item(key = "ytdlp_updater") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.settings_engine_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.settings_ytdlp_version,
                                settings.ytDlpVersion.ifBlank { stringResource(R.string.settings_ytdlp_unknown) },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_update_channel),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ExpressiveConnectedButtonGroup(
                            options = listOf(
                                ExpressiveToggleOption(
                                    YtDlpUpdateChannel.STABLE,
                                    stringResource(R.string.channel_stable),
                                ),
                                ExpressiveToggleOption(
                                    YtDlpUpdateChannel.NIGHTLY,
                                    stringResource(R.string.channel_nightly),
                                ),
                            ),
                            selected = settings.ytDlpChannel,
                            onSelect = viewModel::setYtDlpChannel,
                            tonal = true,
                        )

                        if (uiState.isUpdatingYtDlp) {
                            ExpressiveLoadingBanner(
                                label = stringResource(R.string.settings_updating),
                                contained = false,
                            )
                        } else {
                            FilledTonalButton(onClick = viewModel::updateYtDlpNow) {
                                Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.settings_update_now))
                            }
                        }
                    }
                }
            }

            // 8. GPL-3.0 Open-Source License Card
            item(key = "license") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(
                                text = stringResource(R.string.settings_license_title),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = stringResource(R.string.settings_license_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
