package com.dlpdroid.app.core.worker

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.dlpdroid.app.MainActivity
import com.dlpdroid.app.R
import com.dlpdroid.app.core.util.Formatters
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val activeChannel = NotificationChannel(
            CHANNEL_ACTIVE,
            context.getString(R.string.notification_channel_active),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.notification_channel_active_desc)
            setShowBadge(false)
        }

        val finishedChannel = NotificationChannel(
            CHANNEL_FINISHED,
            context.getString(R.string.notification_channel_finished),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_finished_desc)
        }

        manager.createNotificationChannels(listOf(activeChannel, finishedChannel))
    }

    fun notificationIdFor(taskId: String): Int = 10_000 + (taskId.hashCode() and 0x7FFF)

    fun buildProgressNotification(
        taskId: String,
        title: String,
        progressFraction: Float,
        speedText: String,
        etaSeconds: Long,
        stageLabel: String,
    ): Notification {
        ensureChannels()
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val pauseIntent = Intent(context, DownloadActionReceiver::class.java).apply {
            action = DownloadActionReceiver.ACTION_PAUSE
            putExtra(DownloadActionReceiver.EXTRA_TASK_ID, taskId)
        }
        val pausePendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + "_pause").hashCode(),
            pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val cancelIntent = Intent(context, DownloadActionReceiver::class.java).apply {
            action = DownloadActionReceiver.ACTION_CANCEL
            putExtra(DownloadActionReceiver.EXTRA_TASK_ID, taskId)
        }
        val cancelPendingIntent = PendingIntent.getBroadcast(
            context,
            (taskId + "_cancel").hashCode(),
            cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val indeterminate = progressFraction < 0f
        val progressPercent = if (indeterminate) 0 else (progressFraction * 100f).toInt().coerceIn(0, 100)
        val details = buildList {
            if (!indeterminate) add("$progressPercent%")
            if (speedText.isNotBlank()) add(speedText)
            if (etaSeconds > 0L) add(context.getString(R.string.eta_format, Formatters.formatDuration(etaSeconds)))
            if (isEmpty()) add(stageLabel.ifBlank { context.getString(R.string.notification_preparing) })
        }.joinToString(" · ")

        return NotificationCompat.Builder(context, CHANNEL_ACTIVE)
            .setSmallIcon(R.drawable.ic_notification_download)
            .setContentTitle(title.ifBlank { context.getString(R.string.app_name) })
            .setContentText(details)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setProgress(100, progressPercent, indeterminate)
            .setContentIntent(contentPendingIntent)
            .addAction(0, context.getString(R.string.action_pause), pausePendingIntent)
            .addAction(0, context.getString(R.string.action_cancel), cancelPendingIntent)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()
    }

    fun notifyCompleted(
        taskId: String,
        title: String,
        fileName: String,
        fileUri: String?,
        mimeType: String,
    ) {
        if (!canPostNotifications()) return
        ensureChannels()
        val openPendingIntent = if (!fileUri.isNullOrBlank()) {
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(fileUri), mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            PendingIntent.getActivity(
                context,
                (taskId + "_open").hashCode(),
                viewIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        } else {
            val appIntent = Intent(context, MainActivity::class.java)
            PendingIntent.getActivity(
                context,
                (taskId + "_app").hashCode(),
                appIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_FINISHED)
            .setSmallIcon(R.drawable.ic_notification_download)
            .setContentTitle(context.getString(R.string.notification_complete_title))
            .setContentText(title.ifBlank { fileName })
            .setSubText(fileName)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationIdFor(taskId) + 50_000, notification)
    }

    fun notifyFailed(
        taskId: String,
        title: String,
        errorMessage: String,
    ) {
        if (!canPostNotifications()) return
        ensureChannels()
        val appIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            (taskId + "_fail").hashCode(),
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_FINISHED)
            .setSmallIcon(R.drawable.ic_notification_download)
            .setContentTitle(context.getString(R.string.notification_failed_title))
            .setContentText(errorMessage.ifBlank { title })
            .setStyle(NotificationCompat.BigTextStyle().bigText("$title\n$errorMessage"))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationIdFor(taskId) + 50_000, notification)
    }

    fun cancelActiveNotification(taskId: String) {
        NotificationManagerCompat.from(context).cancel(notificationIdFor(taskId))
    }

    private fun canPostNotifications(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        const val CHANNEL_ACTIVE = "dlpdroid_active_downloads"
        const val CHANNEL_FINISHED = "dlpdroid_finished_downloads"
    }
}
