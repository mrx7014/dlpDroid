package com.dlpdroid.app.core.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DownloadActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var coordinator: DownloadQueueCoordinator

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_PAUSE -> coordinator.pauseTask(taskId)
                    ACTION_CANCEL -> coordinator.cancelTask(taskId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_PAUSE = "com.dlpdroid.app.ACTION_PAUSE_DOWNLOAD"
        const val ACTION_CANCEL = "com.dlpdroid.app.ACTION_CANCEL_DOWNLOAD"
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
