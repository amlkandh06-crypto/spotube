/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.downloads

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.koin.core.context.GlobalContext
import org.spotube.spotube.MainActivity
import org.spotube.spotube.R

private const val CHANNEL_ID = "downloads"
private const val NOTIFICATION_ID_BASE = 7100

private fun notificationId(id: String): Int = NOTIFICATION_ID_BASE + (id.hashCode() and 0x0FFF)

private fun appContext(): Context? = runCatching { GlobalContext.get().get<Context>() }.getOrNull()

private fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    if (manager.getNotificationChannel(CHANNEL_ID) != null) return
    manager.createNotificationChannel(
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.downloads_notification_channel_name),
            // Progress posts every percent step; LOW keeps it quiet instead of buzzing 100 times.
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.downloads_notification_channel_description)
            setShowBadge(false)
        }
    )
}

private fun baseBuilder(
    context: Context,
    title: String,
    artists: String,
    text: String
): NotificationCompat.Builder {
    val open = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    return NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_spotube)
        .setContentTitle(title)
        .setSubText(artists)
        .setContentText(text)
        .setContentIntent(open)
        .setOnlyAlertOnce(true)
}

private fun post(id: String, build: (Context) -> Notification) {
    val context = appContext() ?: return
    ensureChannel(context)
    runCatching { NotificationManagerCompat.from(context).notify(notificationId(id), build(context)) }
}

internal actual fun notifyDownloadProgress(id: String, title: String, artists: String, percent: Int) {
    post(id) { context ->
        baseBuilder(context, title, artists, context.getString(R.string.downloads_notification_progress, percent))
            .setProgress(100, percent.coerceIn(0, 100), false)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }
}

internal actual fun notifyDownloadCompleted(id: String, title: String, artists: String) {
    post(id) { context ->
        baseBuilder(context, title, artists, context.getString(R.string.downloads_notification_completed))
            .setAutoCancel(true)
            .build()
    }
}

internal actual fun notifyDownloadFailed(id: String, title: String, artists: String, message: String?) {
    post(id) { context ->
        baseBuilder(
            context,
            title,
            artists,
            message?.takeIf { it.isNotBlank() } ?: context.getString(R.string.downloads_notification_failed)
        ).setAutoCancel(true).build()
    }
}

internal actual fun cancelDownloadNotification(id: String) {
    val context = appContext() ?: return
    runCatching { NotificationManagerCompat.from(context).cancel(notificationId(id)) }
}

@Composable
internal actual fun rememberDownloadNotificationPermissionRequester(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        // Nothing to do with the answer: downloads run either way, only the notice is lost.
    }
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
