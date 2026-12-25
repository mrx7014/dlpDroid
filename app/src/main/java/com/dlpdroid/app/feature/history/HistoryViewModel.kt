package com.dlpdroid.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dlpdroid.app.core.database.HistoryDao
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.HistoryItem
import com.dlpdroid.app.core.storage.OutputFileExporter
import com.dlpdroid.app.core.worker.DownloadQueueCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

enum class HistoryFilter {
    ALL,
    VIDEO,
    AUDIO,
}

data class HistoryUiState(
    val allItems: List<HistoryItem> = emptyList(),
    val searchQuery: String = "",
    val filter: HistoryFilter = HistoryFilter.ALL,
    val selectedIds: Set<String> = emptySet(),
    val pendingDeleteItems: List<HistoryItem> = emptyList(),
) {
    val isSelectionMode: Boolean get() = selectedIds.isNotEmpty()

    val filteredItems: List<HistoryItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return allItems.filter { item ->
                val matchesType = when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.VIDEO -> !item.isAudioOnly
                    HistoryFilter.AUDIO -> item.isAudioOnly
                }
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.channel.lowercase().contains(q) ||
                    item.fileName.lowercase().contains(q)
                matchesType && matchesQuery
            }
        }
}

sealed interface HistoryUiEvent {
    data object ReDownloadStarted : HistoryUiEvent
    data object ItemsDeleted : HistoryUiEvent
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyDao: HistoryDao,
    private val outputFileExporter: OutputFileExporter,
    private val queueCoordinator: DownloadQueueCoordinator,
    private val json: Json,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HistoryUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<HistoryUiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            historyDao.observeAll().collect { entities ->
                val domain = entities.map { it.toDomain() }
                val validIds = domain.map { it.id }.toSet()
                _uiState.update { state ->
                    state.copy(
                        allItems = domain,
                        selectedIds = state.selectedIds.intersect(validIds),
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(filter = filter) }
    }

    fun toggleSelection(id: String) {
        _uiState.update { state ->
            val updated = if (id in state.selectedIds) {
                state.selectedIds - id
            } else {
                state.selectedIds + id
            }
            state.copy(selectedIds = updated)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }

    fun requestDeleteSingle(item: HistoryItem) {
        _uiState.update { it.copy(pendingDeleteItems = listOf(item)) }
    }

    fun requestDeleteSelected() {
        val state = _uiState.value
        val targets = state.allItems.filter { it.id in state.selectedIds }
        if (targets.isNotEmpty()) {
            _uiState.update { it.copy(pendingDeleteItems = targets) }
        }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteItems = emptyList()) }
    }

    fun confirmDelete(alsoDeleteFiles: Boolean) {
        val targets = _uiState.value.pendingDeleteItems
        if (targets.isEmpty()) return
        _uiState.update { it.copy(pendingDeleteItems = emptyList(), selectedIds = emptySet()) }

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (alsoDeleteFiles) {
                    targets.forEach { item ->
                        outputFileExporter.deleteExportedFile(item.fileUri, item.filePath)
                    }
                }
                historyDao.deleteByIds(targets.map { it.id })
            }
            _events.tryEmit(HistoryUiEvent.ItemsDeleted)
        }
    }

    fun reDownload(item: HistoryItem) {
        viewModelScope.launch {
            val config = runCatching {
                json.decodeFromString(DownloadConfig.serializer(), item.configJson)
            }.getOrElse {
                DownloadConfig(url = item.sourceUrl)
            }.copy(useDownloadArchive = false)

            queueCoordinator.enqueueDownload(
                config = config,
                title = item.title,
                channel = item.channel,
                thumbnailUrl = item.thumbnailUrl,
            )
            _events.tryEmit(HistoryUiEvent.ReDownloadStarted)
        }
    }
}
