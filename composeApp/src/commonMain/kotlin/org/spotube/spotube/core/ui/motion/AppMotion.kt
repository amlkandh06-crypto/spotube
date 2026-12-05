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

package org.spotube.spotube.core.ui.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween

/**
 * The app's motion vocabulary.
 *
 * Durations used to be raw millis at each call site (120, 140, 150, 180, 200, 300), so two parts
 * of the same interaction could move at different speeds: a page sliding at 200ms while its
 * content faded at 180ms reads as two animations, not one.
 *
 * Three steps cover everything the app does. Reach for the smallest one that still reads:
 * - [fast]: a control answering a touch, a row appearing, a chip fading out.
 * - [standard]: a panel, list or label changing because the user asked for it.
 * - [emphasized]: movement big enough to be watched, or a hand-over from one line to the next.
 *
 * Everything shares [FastOutSlowInEasing], Compose's default curve, so unifying durations did not
 * quietly change the feel of any animation.
 */
object AppMotion {
    const val FastMillis = 140
    const val StandardMillis = 200
    const val EmphasizedMillis = 300

    fun <T> fast(): TweenSpec<T> = tween(durationMillis = FastMillis, easing = FastOutSlowInEasing)

    fun <T> standard(): TweenSpec<T> = tween(durationMillis = StandardMillis, easing = FastOutSlowInEasing)

    fun <T> emphasized(): TweenSpec<T> =
        tween(durationMillis = EmphasizedMillis, easing = FastOutSlowInEasing)
}
