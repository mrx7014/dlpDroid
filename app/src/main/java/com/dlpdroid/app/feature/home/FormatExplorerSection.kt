package com.dlpdroid.app.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.MediaFormat
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.VideoCodecPreference
import com.dlpdroid.app.core.ui.components.ExpressiveConnectedButtonGroup
import com.dlpdroid.app.core.ui.components.ExpressiveToggleOption
import com.dlpdroid.app.core.util.FormatSelectionHelper
import com.dlpdroid.app.core.util.Formatters
import kotlin.math.roundToInt

private enum class FormatFilterTab {
    ALL,
    COMBINED,
    VIDEO_ONLY,
    AUDIO_ONLY,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormatExplorerSection(
    mediaInfo: MediaInfo?,
    selectedVideoFormatId: String?,
    selectedAudioFormatId: String?,
    resolvedSelector: String?,
    videoCodecPreference: VideoCodecPreference,
    onSelectVideoCodecPreference: (VideoCodecPreference) -> Unit,
    onToggleFormat: (MediaFormat) -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var activeTab by rememberSaveable { mutableStateOf(FormatFilterTab.ALL) }
    var showAllRows by rememberSaveable(mediaInfo?.id) { mutableStateOf(false) }

    val formats = remember(mediaInfo) {
        mediaInfo?.formats
            ?.filter { it.hasVideo || it.hasAudio }
            ?.sortedWith(
                compareByDescending<MediaFormat> { it.hasVideo }
                    .thenByDescending { it.height ?: 0 }
                    .thenByDescending { it.fps ?: 0.0 }
                    .thenByDescending { it.tbr ?: it.abr ?: 0.0 },
            )
            .orEmpty()
    }

    val combinedFormats = remember(formats) { formats.filter { it.isCombined } }
    val videoOnlyFormats = remember(formats) { formats.filter { it.isVideoOnly } }
    val audioOnlyFormats = remember(formats) { formats.filter { it.isAudioOnly } }

    val filteredFormats = remember(formats, activeTab) {
        when (activeTab) {
            FormatFilterTab.ALL -> formats
            FormatFilterTab.COMBINED -> combinedFormats
            FormatFilterTab.VIDEO_ONLY -> videoOnlyFormats
            FormatFilterTab.AUDIO_ONLY -> audioOnlyFormats
        }
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_formats_explorer),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val subtitle = when {
                        resolvedSelector != null -> stringResource(R.string.formats_selected_pair, resolvedSelector)
                        formats.isNotEmpty() -> "${stringResource(R.string.formats_count, formats.size)} · ${stringResource(R.string.formats_auto_best)}"
                        else -> stringResource(R.string.formats_auto_best)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (resolvedSelector != null) {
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

                    // Preferred video codec selector (used when in auto mode)
                    Text(
                        text = stringResource(R.string.formats_codec_preference),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ExpressiveConnectedButtonGroup(
                        options = VideoCodecPreference.entries.map { codec ->
                            val label = if (codec == VideoCodecPreference.AUTO) {
                                stringResource(R.string.formats_codec_auto)
                            } else {
                                codec.label
                            }
                            ExpressiveToggleOption(value = codec, label = label)
                        },
                        selected = videoCodecPreference,
                        onSelect = onSelectVideoCodecPreference,
                        tonal = true,
                    )

                    if (formats.isEmpty()) {
                        Text(
                            text = stringResource(R.string.formats_no_formats_yet),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        // Active selection banner
                        if (selectedVideoFormatId != null || selectedAudioFormatId != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.formats_selected_pair,
                                                resolvedSelector.orEmpty(),
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TextButton(onClick = onClearSelection) {
                                            Text(stringResource(R.string.formats_clear_selection))
                                        }
                                    }
                                    val selectedVideoFmt = formats.firstOrNull { it.formatId == selectedVideoFormatId }
                                    if (selectedVideoFmt?.isVideoOnly == true) {
                                        Text(
                                            text = stringResource(R.string.formats_pair_audio_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    }
                                }
                            }
                        }

                        // Filter tabs
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FormatFilterTab.entries.forEach { tab ->
                                val count = when (tab) {
                                    FormatFilterTab.ALL -> formats.size
                                    FormatFilterTab.COMBINED -> combinedFormats.size
                                    FormatFilterTab.VIDEO_ONLY -> videoOnlyFormats.size
                                    FormatFilterTab.AUDIO_ONLY -> audioOnlyFormats.size
                                }
                                val title = when (tab) {
                                    FormatFilterTab.ALL -> stringResource(R.string.formats_tab_all)
                                    FormatFilterTab.COMBINED -> stringResource(R.string.formats_tab_combined)
                                    FormatFilterTab.VIDEO_ONLY -> stringResource(R.string.formats_tab_video_only)
                                    FormatFilterTab.AUDIO_ONLY -> stringResource(R.string.formats_tab_audio_only)
                                }
                                FilterChip(
                                    selected = activeTab == tab,
                                    onClick = { activeTab = tab },
                                    label = { Text("$title ($count)") },
                                )
                            }
                        }

                        val displayList = if (showAllRows || filteredFormats.size <= INITIAL_VISIBLE_FORMATS) {
                            filteredFormats
                        } else {
                            filteredFormats.take(INITIAL_VISIBLE_FORMATS)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            displayList.forEach { format ->
                                val isSelected = format.formatId == selectedVideoFormatId ||
                                    format.formatId == selectedAudioFormatId
                                FormatRowItem(
                                    format = format,
                                    durationSeconds = mediaInfo?.durationSeconds ?: 0L,
                                    selected = isSelected,
                                    onClick = { onToggleFormat(format) },
                                )
                            }
                        }

                        if (filteredFormats.size > INITIAL_VISIBLE_FORMATS) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                TextButton(onClick = { showAllRows = !showAllRows }) {
                                    Text(
                                        text = if (showAllRows) {
                                            stringResource(R.string.action_close)
                                        } else {
                                            "${stringResource(R.string.formats_tab_all)} (${filteredFormats.size})"
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormatRowItem(
    format: MediaFormat,
    durationSeconds: Long,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val sizeEstimate = remember(format, durationSeconds) {
        FormatSelectionHelper.estimateFormatSize(format, durationSeconds)
    }
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val border = if (selected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val trackIcon = when {
                format.isCombined -> Icons.Rounded.Layers
                format.isVideoOnly -> Icons.Rounded.Videocam
                else -> Icons.Rounded.Audiotrack
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else trackIcon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val primaryResolution = buildString {
                        val h = format.height
                        when {
                            h != null && h >= 4320 -> append("8K (${h}p)")
                            h != null && h >= 2160 -> append("4K (${h}p)")
                            h != null && h >= 1440 -> append("2K (${h}p)")
                            h != null && h > 0 -> append("${h}p")
                            format.isAudioOnly -> append(format.abr?.let { "${it.roundToInt()} kbps" } ?: stringResource(R.string.mode_audio))
                            else -> append(format.resolutionLabel)
                        }
                        val fps = format.fps?.roundToInt()
                        if (fps != null && fps > 0 && format.hasVideo) {
                            append(" · ${fps}fps")
                        }
                    }
                    Text(
                        text = primaryResolution,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (format.isHdr) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HdrOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = format.dynamicRange?.uppercase() ?: "HDR",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    FormatMetaBadge("#${format.formatId}", monospace = true)
                    if (format.ext.isNotBlank()) {
                        FormatMetaBadge(format.ext.uppercase())
                    }
                    if (format.normalizedVideoCodec.isNotBlank()) {
                        FormatMetaBadge(format.normalizedVideoCodec)
                    }
                    if (format.normalizedAudioCodec.isNotBlank()) {
                        FormatMetaBadge(format.normalizedAudioCodec)
                    }
                    val trackBadge = when {
                        format.isVideoOnly -> stringResource(R.string.formats_video_track)
                        format.isAudioOnly -> stringResource(R.string.formats_audio_track)
                        else -> stringResource(R.string.formats_tab_combined)
                    }
                    FormatMetaBadge(trackBadge)
                    if (!format.language.isNullOrBlank()) {
                        FormatMetaBadge(format.language.uppercase())
                    }
                }
            }

            if (sizeEstimate != null) {
                val formatted = Formatters.formatFileSize(sizeEstimate.bytes)
                val sizeLabel = if (sizeEstimate.isExact) {
                    formatted
                } else {
                    stringResource(R.string.formats_estimated_size, formatted)
                }
                Text(
                    text = sizeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FormatMetaBadge(
    text: String,
    monospace: Boolean = false,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            maxLines = 1,
        )
    }
}

private const val INITIAL_VISIBLE_FORMATS = 12
