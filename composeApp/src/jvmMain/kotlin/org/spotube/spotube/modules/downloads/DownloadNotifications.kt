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

// No notification centre to post to: downloads stay inside the app's own downloads screen.
internal actual fun notifyDownloadProgress(id: String, title: String, artists: String, percent: Int) = Unit

internal actual fun notifyDownloadCompleted(id: String, title: String, artists: String) = Unit

internal actual fun notifyDownloadFailed(id: String, title: String, artists: String, message: String?) = Unit

internal actual fun cancelDownloadNotification(id: String) = Unit

@Composable
internal actual fun rememberDownloadNotificationPermissionRequester(): () -> Unit = {}
