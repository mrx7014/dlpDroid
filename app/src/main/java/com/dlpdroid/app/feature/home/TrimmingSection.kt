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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ViewTimeline
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.ChapterInfo
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.TrimSection
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrimmingSection(
    mediaInfo: MediaInfo?,
    trimStartSec: Long,
    trimEndSec: Long,
    trimSections: List<TrimSection>,
    forceKeyframesAtCuts: Boolean,
    splitChapters: Boolean,
    onUpdateTrimRange: (Long, Long) -> Unit,
    onAddTrimSection: () -> Unit,
    onAddChapterSection: (ChapterInfo) -> Unit,
    onRemoveTrimSection: (Int) -> Unit,
    onClearTrimSections: () -> Unit,
    onToggleForceKeyframes: () -> Unit,
    onToggleSplitChapters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var startFieldText by rememberSaveable { mutableStateOf(TrimSection.formatTimestamp(trimStartSec)) }
    var endFieldText by rememberSaveable { mutableStateOf(TrimSection.formatTimestamp(trimEndSec)) }
    var rangeInvalid by remember { mutableStateOf(false) }

    val durationSec = mediaInfo?.durationSeconds?.coerceAtLeast(0L) ?: 0L
    val chapters = mediaInfo?.chapters.orEmpty()

    LaunchedEffect(trimStartSec) {
        val parsed = TrimSection.parseTimestamp(startFieldText)
        if (parsed != trimStartSec) {
            startFieldText = TrimSection.formatTimestamp(trimStartSec)
        }
    }
    LaunchedEffect(trimEndSec) {
        val parsed = TrimSection.parseTimestamp(endFieldText)
        if (parsed != trimEndSec) {
            endFieldText = TrimSection.formatTimestamp(trimEndSec)
        }
    }

    val activeSummary = buildList {
        if (trimSections.isNotEmpty()) {
            add(stringResource(R.string.trim_sections_list, trimSections.size))
        } else if (durationSec > 0L && (trimStartSec > 0L || trimEndSec < durationSec) && trimEndSec > trimStartSec) {
            add("${TrimSection.formatTimestamp(trimStartSec)}–${TrimSection.formatTimestamp(trimEndSec)}")
        }
        if (splitChapters) add(stringResource(R.string.trim_split_chapters))
        if (forceKeyframesAtCuts) add("--force-keyframes-at-cuts")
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
                    imageVector = Icons.Rounded.ContentCut,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_trimming),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (activeSummary.isNotBlank()) {
                        Text(
                            text = activeSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else if (chapters.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.trim_chapters_title, chapters.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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

                    // RangeSlider when media duration is known (Material 3 1.5.0 stateful API)
                    if (durationSec > 1L) {
                        val safeStart = trimStartSec.coerceIn(0L, durationSec).toFloat()
                        val safeEnd = trimEndSec.coerceIn(safeStart.toLong(), durationSec).toFloat()
                        val sliderState = androidx.compose.runtime.key(durationSec) {
                            androidx.compose.material3.rememberRangeSliderState(
                                startValue = safeStart,
                                endValue = safeEnd,
                                trackRange = 0f..durationSec.toFloat(),
                            )
                        }
                        LaunchedEffect(safeStart, safeEnd) {
                            if (sliderState.startValue != safeStart) {
                                sliderState.startValue = safeStart
                            }
                            if (sliderState.endValue != safeEnd) {
                                sliderState.endValue = safeEnd
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = TrimSection.formatTimestamp(safeStart.roundToLong()),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = TrimSection.formatTimestamp(safeEnd.roundToLong()),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            RangeSlider(
                                state = sliderState,
                                onValueChange = { range ->
                                    rangeInvalid = false
                                    val newStart = range.start.roundToLong().coerceIn(0L, durationSec)
                                    val newEnd = range.endInclusive.roundToLong().coerceIn(newStart, durationSec)
                                    sliderState.startValue = newStart.toFloat()
                                    sliderState.endValue = newEnd.toFloat()
                                    onUpdateTrimRange(newStart, newEnd)
                                    startFieldText = TrimSection.formatTimestamp(newStart)
                                    endFieldText = TrimSection.formatTimestamp(newEnd)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Exact HH:MM:SS start & end fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = startFieldText,
                            onValueChange = { text ->
                                startFieldText = text
                                val parsed = TrimSection.parseTimestamp(text)
                                if (parsed != null) {
                                    val clamped = if (durationSec > 0L) parsed.coerceIn(0L, durationSec) else parsed.coerceAtLeast(0L)
                                    onUpdateTrimRange(clamped, trimEndSec)
                                    rangeInvalid = trimEndSec <= clamped
                                }
                            },
                            label = { Text(stringResource(R.string.trim_start_label)) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            modifier = Modifier.weight(1f),
                        )

                        OutlinedTextField(
                            value = endFieldText,
                            onValueChange = { text ->
                                endFieldText = text
                                val parsed = TrimSection.parseTimestamp(text)
                                if (parsed != null) {
                                    val clamped = if (durationSec > 0L) parsed.coerceIn(0L, durationSec) else parsed.coerceAtLeast(0L)
                                    onUpdateTrimRange(trimStartSec, clamped)
                                    rangeInvalid = clamped <= trimStartSec
                                }
                            },
                            label = { Text(stringResource(R.string.trim_end_label)) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (rangeInvalid) {
                        Text(
                            text = stringResource(R.string.trim_invalid_range),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalButton(
                            onClick = {
                                val parsedStart = TrimSection.parseTimestamp(startFieldText)
                                val parsedEnd = TrimSection.parseTimestamp(endFieldText)
                                if (parsedStart == null || parsedEnd == null || parsedEnd <= parsedStart) {
                                    rangeInvalid = true
                                } else {
                                    rangeInvalid = false
                                    onUpdateTrimRange(parsedStart, parsedEnd)
                                    onAddTrimSection()
                                }
                            },
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.trim_add_section))
                        }

                        if (trimSections.isNotEmpty()) {
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = onClearTrimSections) {
                                Text(stringResource(R.string.trim_clear_all))
                            }
                        }
                    }

                    // Multiple sections list
                    if (trimSections.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.trim_sections_list, trimSections.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            trimSections.forEachIndexed { index, section ->
                                InputChip(
                                    selected = true,
                                    onClick = { onRemoveTrimSection(index) },
                                    label = {
                                        Text(
                                            text = "${TrimSection.formatTimestamp(section.startSeconds)} – ${TrimSection.formatTimestamp(section.endSeconds)}",
                                            fontFamily = FontFamily.Monospace,
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.action_delete),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Force keyframes at cuts
                    TrimSwitchRow(
                        title = stringResource(R.string.trim_force_keyframes),
                        description = stringResource(R.string.trim_force_keyframes_desc),
                        checked = forceKeyframesAtCuts,
                        onCheckedChange = { onToggleForceKeyframes() },
                    )

                    // Split by chapters
                    TrimSwitchRow(
                        title = stringResource(R.string.trim_split_chapters),
                        description = stringResource(R.string.trim_split_chapters_desc),
                        checked = splitChapters,
                        onCheckedChange = { onToggleSplitChapters() },
                    )

                    // Interactive chapters list
                    if (chapters.isNotEmpty()) {
                        HorizontalDivider()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewTimeline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.trim_chapters_title, chapters.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            chapters.forEach { chapter ->
                                val start = chapter.startTimeSec.roundToLong().coerceAtLeast(0L)
                                val end = chapter.endTimeSec.roundToLong().coerceAtLeast(start)
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAddChapterSection(chapter) },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text(
                                            text = "${TrimSection.formatTimestamp(start)}–${TrimSection.formatTimestamp(end)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = chapter.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.trim_add_section),
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
}

@Composable
private fun TrimSwitchRow(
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
