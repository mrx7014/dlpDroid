package com.dlpdroid.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.dlpdroid.app.R
import com.dlpdroid.app.core.model.PlaylistEntry
import com.dlpdroid.app.core.util.Formatters
import com.dlpdroid.app.core.util.PlaylistItemQuality

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaylistSection(
    entries: List<PlaylistEntry>,
    selectedIndices: Set<Int>,
    rangeInput: String,
    itemQualityOverrides: Map<Int, PlaylistItemQuality>,
    useDownloadArchive: Boolean,
    onSelectAll: () -> Unit,
    onSelectNone: () -> Unit,
    onInvertSelection: () -> Unit,
    onRangeInputChanged: (String) -> Unit,
    onApplyRange: () -> Unit,
    onToggleItem: (Int) -> Unit,
    onSetItemQuality: (Int, PlaylistItemQuality) -> Unit,
    onToggleUseDownloadArchive: () -> Unit,
    onEnqueueSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAllEntries by rememberSaveable(entries.size) { mutableStateOf(false) }

    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.playlist_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.playlist_selected_count, selectedIndices.size, entries.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Bulk selection controls
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AssistChip(
                    onClick = onSelectAll,
                    label = { Text(stringResource(R.string.playlist_select_all)) },
                )
                AssistChip(
                    onClick = onSelectNone,
                    label = { Text(stringResource(R.string.playlist_select_none)) },
                )
                AssistChip(
                    onClick = onInvertSelection,
                    label = { Text(stringResource(R.string.playlist_invert_selection)) },
                )
            }

            // Index range selector (e.g. 1-5, 8, 12-15)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = rangeInput,
                    onValueChange = onRangeInputChanged,
                    label = { Text(stringResource(R.string.playlist_range_label)) },
                    placeholder = { Text(stringResource(R.string.playlist_range_placeholder)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onApplyRange() }),
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = onApplyRange,
                    enabled = rangeInput.isNotBlank(),
                ) {
                    Text(stringResource(R.string.playlist_apply_range))
                }
            }

            // Download archive toggle (--download-archive)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.playlist_use_archive),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.playlist_use_archive_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = useDownloadArchive,
                    onCheckedChange = { onToggleUseDownloadArchive() },
                )
            }

            HorizontalDivider()

            val visibleEntries = if (showAllEntries || entries.size <= INITIAL_VISIBLE_PLAYLIST_ITEMS) {
                entries
            } else {
                entries.take(INITIAL_VISIBLE_PLAYLIST_ITEMS)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleEntries.forEach { entry ->
                    val checked = entry.index in selectedIndices
                    val quality = itemQualityOverrides[entry.index] ?: PlaylistItemQuality.DEFAULT
                    PlaylistItemRow(
                        entry = entry,
                        checked = checked,
                        quality = quality,
                        onToggle = { onToggleItem(entry.index) },
                        onSelectQuality = { onSetItemQuality(entry.index, it) },
                    )
                }
            }

            if (entries.size > INITIAL_VISIBLE_PLAYLIST_ITEMS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(onClick = { showAllEntries = !showAllEntries }) {
                        Text(
                            text = if (showAllEntries) {
                                stringResource(R.string.action_close)
                            } else {
                                "${stringResource(R.string.playlist_select_all)} (${entries.size})"
                            },
                        )
                    }
                }
            }

            Button(
                onClick = onEnqueueSelected,
                enabled = selectedIndices.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.playlist_download_selected, selectedIndices.size))
            }
        }
    }
}

@Composable
private fun PlaylistItemRow(
    entry: PlaylistEntry,
    checked: Boolean,
    quality: PlaylistItemQuality,
    onToggle: () -> Unit,
    onSelectQuality: (PlaylistItemQuality) -> Unit,
) {
    var qualityMenuOpen by remember { mutableStateOf(false) }

    Surface(
        color = if (checked) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
            )

            if (entry.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                    model = entry.thumbnailUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 64.dp, height = 40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "${entry.index}. ${entry.title.ifBlank { entry.url }}",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildList {
                    if (entry.channel.isNotBlank()) add(entry.channel)
                    if (entry.durationSeconds > 0L) add(Formatters.formatDuration(entry.durationSeconds))
                }.joinToString(" · ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Per-item quality override menu
            Box {
                Surface(
                    color = if (quality == PlaylistItemQuality.DEFAULT) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (quality == PlaylistItemQuality.DEFAULT) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.clickable { qualityMenuOpen = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = quality.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.SansSerif,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.playlist_item_quality),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                DropdownMenu(
                    expanded = qualityMenuOpen,
                    onDismissRequest = { qualityMenuOpen = false },
                ) {
                    PlaylistItemQuality.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                qualityMenuOpen = false
                                onSelectQuality(option)
                            },
                        )
                    }
                }
            }
        }
    }
}

private const val INITIAL_VISIBLE_PLAYLIST_ITEMS = 25
