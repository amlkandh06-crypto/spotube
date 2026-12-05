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

package org.spotube.spotube.core.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.spotube.spotube.core.ui.theming.AppTheme
import kotlin.math.PI
import kotlin.math.sin

/**
 * Three bars that stand where a track number usually sits, so the list says which row is
 * playing without opening the player. The bars move while playing and hold still when paused,
 * which is the only difference a user needs to read.
 *
 * Sized to the row's index column, so it never shifts the title next to it.
 */
@Composable
fun NowPlayingIndicator(
    playing: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = AppTheme.colors.primary,
    barWidth: Dp = 3.dp,
    barHeight: Dp = 14.dp
) {
    val scales = if (playing) {
        val transition = rememberInfiniteTransition(label = "now_playing")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "now_playing_phase"
        )
        // Each bar lags the previous one by a fixed offset, so the three read as a wave
        // instead of one block of colour breathing in unison.
        List(3) { index ->
            val wave = sin(phase * 2f * PI.toFloat() + index * 1.1f)
            0.35f + 0.65f * ((wave + 1f) / 2f)
        }
    } else {
        listOf(0.45f, 0.75f, 0.55f)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        scales.forEach { scale ->
            Box(
                Modifier
                    .width(barWidth)
                    .height(barHeight * scale)
                    .clip(RoundedCornerShape(barWidth / 2))
                    .background(tint)
            )
        }
    }
}
