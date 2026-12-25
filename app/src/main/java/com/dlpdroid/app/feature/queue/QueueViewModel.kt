package com.dlpdroid.app.feature.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dlpdroid.app.core.model.DownloadStatus
import com.dlpdroid.app.core.model.DownloadTask
import com.dlpdroid.app.core.worker.DownloadQueueCoordinator
import com.dlpdroid.app.core.ytdlp.LiveLogBus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QueueFilter {
    ALL,
    ACTIVE,
    PAUSED,
    COMPLETED,
    FAILED,
}

data class QueueUiState(
    val allTasks: List<DownloadTask> = emptyList(),
    val selectedFilter: QueueFilter = QueueFilter.ALL,
    val inspectingLogTaskId: String? = null,
    val inspectingLogTitle: String = "",
    val liveLogLines: List<String> = emptyList(),
) {
    val filteredTasks: List<DownloadTask>
        get() = when (selectedFilter) {
            QueueFilter.ALL -> allTasks
            QueueFilter.ACTIVE -> allTasks.filter { it.isActive }
            QueueFilter.PAUSED -> allTasks.filter { it.status == DownloadStatus.PAUSED }
            QueueFilter.COMPLETED -> allTasks.filter { it.status == DownloadStatus.COMPLETED }
            QueueFilter.FAILED -> allTasks.filter {
                it.status == DownloadStatus.FAILED || it.status == DownloadStatus.CANCELED
            }
        }

    val activeCount: Int get() = allTasks.count { it.isActive }
    val pausedCount: Int get() = allTasks.count { it.status == DownloadStatus.PAUSED }
    val completedCount: Int get() = allTasks.count { it.status == DownloadStatus.COMPLETED }
    val failedCount: Int get() = allTasks.count {
        it.status == DownloadStatus.FAILED || it.status == DownloadStatus.CANCELED
    }
}

@HiltViewModel
class QueueViewModel @Inject constructor(
    private val queueCoordinator: DownloadQueueCoordinator,
    private val liveLogBus: LiveLogBus,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QueueUiState())
    val uiState: StateFlow<QueueUiState> = _uiState.asStateFlow()

    private var logStreamJob: Job? = null

    init {
        viewModelScope.launch {
            queueCoordinator.observeAllTasks().collect { tasks ->
                _uiState.update { it.copy(allTasks = tasks) }
            }
        }
    }

    fun selectFilter(filter: QueueFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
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

    fun pauseAll() {
        viewModelScope.launch { queueCoordinator.pauseAllActive() }
    }

    fun resumeAll() {
        viewModelScope.launch { queueCoordinator.resumeAllPaused() }
    }

    fun clearFinished() {
        viewModelScope.launch { queueCoordinator.clearFinished() }
    }

    fun openLiveLog(task: DownloadTask) {
        logStreamJob?.cancel()
        val initialLines = liveLogBus.getAllLines(task.id).ifEmpty {
            task.logTail.lines().filter { it.isNotBlank() }
        }
        _uiState.update {
            it.copy(
                inspectingLogTaskId = task.id,
                inspectingLogTitle = task.title,
                liveLogLines = initialLines,
            )
        }
        logStreamJob = viewModelScope.launch {
            liveLogBus.events.collect { entry ->
                if (entry.taskId == task.id) {
                    _uiState.update { state ->
                        val updated = (state.liveLogLines + entry.line).takeLast(500)
                        state.copy(liveLogLines = updated)
                    }
                }
            }
        }
    }

    fun closeLiveLog() {
        logStreamJob?.cancel()
        logStreamJob = null
        _uiState.update {
            it.copy(
                inspectingLogTaskId = null,
                inspectingLogTitle = "",
                liveLogLines = emptyList(),
            )
        }
    }
}
