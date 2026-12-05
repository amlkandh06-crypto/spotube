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

package org.spotube.spotube.core.network

import androidx.compose.runtime.Composable

/**
 * Whether the device currently has a working internet connection, observed live.
 *
 * "Working" means the platform validated the connection, not merely that an interface is up:
 * a phone on a Wi-Fi network with no internet reports offline here, which is the case users
 * actually care about.
 *
 * Platforms without a cheap, reliable check report `true` (assume online); nothing in the app
 * blocks on this value.
 */
@Composable
expect fun rememberIsOnline(): Boolean
