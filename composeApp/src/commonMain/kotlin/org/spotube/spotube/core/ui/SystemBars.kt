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

package org.spotube.spotube.core.ui

import androidx.compose.runtime.Composable

/**
 * Keeps the platform's system bars (status and navigation) legible against the app's own
 * background.
 *
 * The window is edge-to-edge, so the bars are transparent and sit over whatever the app draws.
 * The system picks the icon tint from the *system* night mode, but Spotube has its own
 * appearance setting (Light / Dark / System). With the app set to Dark on a light phone the
 * icons were dark-on-dark and effectively invisible; with the app set to Light on a dark phone
 * they were light-on-light. [isDark] is the appearance the app actually rendered.
 *
 * A no-op on platforms without system bar styling.
 */
@Composable
expect fun AppSystemBars(isDark: Boolean)
