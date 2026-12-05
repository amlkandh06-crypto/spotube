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

import androidx.compose.runtime.Composable

/**
 * Keeps downloads visible outside the app: a live progress notification per track, then one
 * that says it finished or failed. No-ops where the platform has no notification centre.
 *
 * Notifications are best effort. A missing runtime grant on Android 13+ drops them silently,
 * and the download itself never depends on them.
 */
internal expect fun notifyDownloadProgress(id: String, title: String, artists: String, percent: Int)

internal expect fun notifyDownloadCompleted(id: String, title: String, artists: String)

internal expect fun notifyDownloadFailed(id: String, title: String, artists: String, message: String?)

internal expect fun cancelDownloadNotification(id: String)

/**
 * Returns a lambda that asks for the notification permission downloads need. No-op on
 * platforms that grant it implicitly or have no notification centre.
 */
@Composable
internal expect fun rememberDownloadNotificationPermissionRequester(): () -> Unit
