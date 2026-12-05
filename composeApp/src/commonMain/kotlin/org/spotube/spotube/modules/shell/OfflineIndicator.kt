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

package org.spotube.spotube.modules.shell

import org.spotube.spotube.core.ui.motion.AppMotion
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.millennium.theme.millenniumSurface
import org.spotube.spotube.core.network.rememberIsOnline
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.core.ui.theming.appPanelBrush
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.offline_banner_message

/** How long the connection has to stay down before the app says so. */
private const val OFFLINE_CONFIRM_MILLIS = 1_500L

/**
 * A small, quiet "no internet" chip. Offline used to be silent: the next tap failed with a
 * generic error, which reads as the app being broken rather than the phone being offline.
 *
 * It appears only after the connection has been down for a moment, so a Wi-Fi to mobile
 * handover doesn't flash it, and it goes away as soon as the connection is back.
 */
@Composable
fun OfflineIndicator(modifier: Modifier = Modifier) {
    val isOnline = rememberIsOnline()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(isOnline) {
        if (isOnline) {
            visible = false
            return@LaunchedEffect
        }
        delay(OFFLINE_CONFIRM_MILLIS)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(AppMotion.fast()) + slideInVertically(AppMotion.fast()) { -it / 3 },
        exit = fadeOut(AppMotion.fast())
    ) {
        Row(
            modifier = Modifier
                .millenniumSurface(
                    background = appPanelBrush(),
                    shape = RoundedCornerShape(50),
                    borderColor = MillenniumTheme.colors.border,
                    borderWidth = 1.dp,
                    shadowElevation = 6.dp
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(Res.string.offline_banner_message),
                style = AppTheme.typography.labelMedium,
                color = AppTheme.colors.onSurface
            )
        }
    }
}
