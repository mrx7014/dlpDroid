package com.dlpdroid.app.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.ui.components.ExpressiveConnectedButtonGroup
import com.dlpdroid.app.core.ui.components.ExpressiveToggleOption
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SponsorBlockSection(
    mode: SponsorBlockMode,
    categories: Set<SponsorBlockCategory>,
    onSelectMode: (SponsorBlockMode) -> Unit,
    onToggleCategory: (SponsorBlockCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    val summary = when (mode) {
        SponsorBlockMode.OFF -> stringResource(R.string.sponsorblock_off)
        SponsorBlockMode.MARK -> "${stringResource(R.string.sponsorblock_mark)} (${categories.size})"
        SponsorBlockMode.REMOVE -> "${stringResource(R.string.sponsorblock_remove)} (${categories.size})"
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_sponsorblock),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (mode != SponsorBlockMode.OFF) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider()

                    ExpressiveConnectedButtonGroup(
                        options = listOf(
                            ExpressiveToggleOption(SponsorBlockMode.OFF, stringResource(R.string.sponsorblock_off)),
                            ExpressiveToggleOption(SponsorBlockMode.MARK, stringResource(R.string.sponsorblock_mark)),
                            ExpressiveToggleOption(SponsorBlockMode.REMOVE, stringResource(R.string.sponsorblock_remove)),
                        ),
                        selected = mode,
                        onSelect = onSelectMode,
                        tonal = true,
                    )

                    AnimatedVisibility(visible = mode != SponsorBlockMode.OFF) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SponsorBlockCategory.entries.forEach { cat ->
                                val selected = cat in categories
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleCategory(cat) },
                                    label = { Text(sponsorBlockCategoryLabel(cat)) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedExtrasSection(
    liveFromStart: Boolean,
    useAria2c: Boolean,
    concurrentFragments: Int,
    retries: Int,
    rateLimit: String,
    proxyUrl: String,
    filenameTemplate: String,
    hasCookies: Boolean,
    onToggleLiveFromStart: () -> Unit,
    onToggleAria2c: () -> Unit,
    onConcurrentFragmentsChanged: (Int) -> Unit,
    onRetriesChanged: (Int) -> Unit,
    onRateLimitChanged: (String) -> Unit,
    onProxyUrlChanged: (String) -> Unit,
    onFilenameTemplateChanged: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    val activeBadges = buildList {
        if (liveFromStart) add(stringResource(R.string.live_badge))
        if (useAria2c) add("aria2c")
        if (rateLimit.isNotBlank()) add(rateLimit)
        if (proxyUrl.isNotBlank()) add("Proxy")
        if (hasCookies) add("cookies.txt")
    }.joinToString(" · ")

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_extras),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (activeBadges.isNotBlank()) {
                        Text(
                            text = activeBadges,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider()

                    // Live stream from start
                    ExtraSwitchRow(
                        title = stringResource(R.string.extra_live_from_start),
                        description = stringResource(R.string.extra_live_from_start_desc),
                        checked = liveFromStart,
                        onCheckedChange = { onToggleLiveFromStart() },
                    )

                    // Aria2c accelerator
                    ExtraSwitchRow(
                        title = stringResource(R.string.extra_use_aria2c),
                        description = stringResource(R.string.extra_use_aria2c_desc),
                        checked = useAria2c,
                        onCheckedChange = { onToggleAria2c() },
                    )

                    // Concurrent fragments slider (when not using aria2c)
                    if (!useAria2c) {
                        val fragSliderState = rememberSliderState(
                            value = concurrentFragments.coerceIn(1, 16).toFloat(),
                            steps = 14,
                            trackRange = 1f..16f,
                        )
                        LaunchedEffect(concurrentFragments) {
                            val target = concurrentFragments.coerceIn(1, 16).toFloat()
                            if (fragSliderState.value != target) fragSliderState.value = target
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.extra_concurrent_fragments, concurrentFragments),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                state = fragSliderState,
                                onValueChange = { v ->
                                    fragSliderState.value = v
                                    onConcurrentFragmentsChanged(v.roundToInt().coerceIn(1, 16))
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Retries slider
                    val retriesSliderState = rememberSliderState(
                        value = retries.coerceIn(0, 30).toFloat(),
                        steps = 29,
                        trackRange = 0f..30f,
                    )
                    LaunchedEffect(retries) {
                        val target = retries.coerceIn(0, 30).toFloat()
                        if (retriesSliderState.value != target) retriesSliderState.value = target
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.extra_retries, retries),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Slider(
                            state = retriesSliderState,
                            onValueChange = { v ->
                                retriesSliderState.value = v
                                onRetriesChanged(v.roundToInt().coerceIn(0, 30))
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    OutlinedTextField(
                        value = rateLimit,
                        onValueChange = onRateLimitChanged,
                        label = { Text(stringResource(R.string.extra_rate_limit)) },
                        placeholder = { Text(stringResource(R.string.extra_rate_limit_hint)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = proxyUrl,
                        onValueChange = onProxyUrlChanged,
                        label = { Text(stringResource(R.string.extra_proxy)) },
                        placeholder = { Text(stringResource(R.string.extra_proxy_hint)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = filenameTemplate,
                        onValueChange = onFilenameTemplateChanged,
                        label = { Text(stringResource(R.string.extra_filename_template)) },
                        placeholder = { Text(stringResource(R.string.extra_filename_template_hint)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        trailingIcon = {
                            if (filenameTemplate != DownloadConfig.DEFAULT_FILENAME_TEMPLATE) {
                                TextButton(
                                    onClick = { onFilenameTemplateChanged(DownloadConfig.DEFAULT_FILENAME_TEMPLATE) },
                                ) {
                                    Text(stringResource(R.string.settings_reset_template))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Cookies status shortcut
                    Surface(
                        color = if (hasCookies) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cookie,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(
                                    if (hasCookies) {
                                        R.string.settings_cookies_configured
                                    } else {
                                        R.string.settings_cookies_not_configured
                                    },
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onOpenSettings) {
                                Text(stringResource(R.string.nav_settings))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun sponsorBlockCategoryLabel(category: SponsorBlockCategory): String = when (category) {
    SponsorBlockCategory.SPONSOR -> stringResource(R.string.sb_sponsor)
    SponsorBlockCategory.SELFPROMO -> stringResource(R.string.sb_selfpromo)
    SponsorBlockCategory.INTERACTION -> stringResource(R.string.sb_interaction)
    SponsorBlockCategory.INTRO -> stringResource(R.string.sb_intro)
    SponsorBlockCategory.OUTRO -> stringResource(R.string.sb_outro)
    SponsorBlockCategory.PREVIEW -> stringResource(R.string.sb_preview)
    SponsorBlockCategory.FILLER -> stringResource(R.string.sb_filler)
    SponsorBlockCategory.MUSIC_OFFTOPIC -> stringResource(R.string.sb_music_offtopic)
}

@Composable
private fun ExtraSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
