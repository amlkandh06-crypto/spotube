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

package org.spotube.spotube.modules.library.local

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import org.spotube.spotube.core.ui.misc.SkeletonTree
import org.spotube.spotube.core.ui.misc.shimmerApply

/**
 * Loading stand-in for a local album, artist or playlist page.
 *
 * These pages read from the device and can take a moment on a large library. A spinner in the
 * middle of an empty screen says nothing about what is coming; this keeps the header and row
 * rhythm of [LocalCollectionScreen] in place, so the content settles into a layout the eye has
 * already seen instead of replacing a spinner.
 */
@Composable
internal fun LocalCollectionSkeleton(
    artworkShape: Shape = RoundedCornerShape(12.dp),
    trackRows: Int = 8
) {
    SkeletonTree(true) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(180.dp).clip(artworkShape).shimmerApply())
                Box(
                    Modifier.padding(top = 4.dp).fillMaxWidth(0.6f).height(22.dp)
                        .clip(RoundedCornerShape(6.dp)).shimmerApply()
                )
                Box(Modifier.fillMaxWidth(0.4f).height(14.dp).clip(RoundedCornerShape(6.dp)).shimmerApply())
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(22.dp)).shimmerApply())
                    Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(22.dp)).shimmerApply())
                }
            }
            Column(
                modifier = Modifier.padding(top = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(trackRows) { index ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(6.dp)).shimmerApply())
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier.fillMaxWidth(if (index % 2 == 0) 0.6f else 0.45f)
                                    .height(14.dp).clip(RoundedCornerShape(4.dp)).shimmerApply()
                            )
                            Box(
                                Modifier.fillMaxWidth(0.3f).height(10.dp)
                                    .clip(RoundedCornerShape(4.dp)).shimmerApply()
                            )
                        }
                    }
                }
            }
        }
    }
}
