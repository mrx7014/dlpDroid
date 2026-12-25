package com.dlpdroid.app.core.ytdlp

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class LiveLogEntry(
    val taskId: String,
    val line: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

@Singleton
class LiveLogBus @Inject constructor() {

    private val buffers = ConcurrentHashMap<String, ArrayDeque<String>>()
    private val _events = MutableSharedFlow<LiveLogEntry>(extraBufferCapacity = 256)
    val events: SharedFlow<LiveLogEntry> = _events.asSharedFlow()

    fun append(taskId: String, line: String) {
        if (line.isBlank()) return
        val deque = buffers.getOrPut(taskId) { ArrayDeque(MAX_LINES_PER_TASK) }
        synchronized(deque) {
            if (deque.size >= MAX_LINES_PER_TASK) {
                deque.removeFirst()
            }
            deque.addLast(line)
        }
        _events.tryEmit(LiveLogEntry(taskId = taskId, line = line))
    }

    fun getTail(taskId: String, maxLines: Int = 60): String {
        val deque = buffers[taskId] ?: return ""
        return synchronized(deque) {
            deque.takeLast(maxLines).joinToString("\n")
        }
    }

    fun getAllLines(taskId: String): List<String> {
        val deque = buffers[taskId] ?: return emptyList()
        return synchronized(deque) { deque.toList() }
    }

    fun clear(taskId: String) {
        buffers.remove(taskId)
    }

    companion object {
        private const val MAX_LINES_PER_TASK = 500
    }
}
