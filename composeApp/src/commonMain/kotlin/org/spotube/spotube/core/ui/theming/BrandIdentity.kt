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

package org.spotube.spotube.core.ui.theming

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.spotube.millennium.composables.MillenniumBottomNavigationBarTheme
import org.spotube.millennium.composables.defaultMillenniumBottomNavigationBarTheme
import org.spotube.millennium.theme.MillenniumColorSchemes
import org.spotube.millennium.theme.MillenniumColors
import org.spotube.millennium.theme.MillenniumControlStateProperty
import org.spotube.millennium.theme.MillenniumPalette
import org.spotube.millennium.theme.resolve

/*
 * Nocturne: the app's own visual identity, applied on top of whatever palette and appearance the
 * user picked. It replaces only the neutral ladder and the lighting; the accent family still comes
 * from `UserSettings.palette`, so Blue/Orange/Lime keep meaning something.
 *
 * The rules, so a new surface stays on-system:
 *  - Depth comes from tone, not from shadow. Four neutral steps (background < surface < raised, with
 *    inset for wells) and one hairline border. Content surfaces carry no drop shadow; only the
 *    navigation dock lifts off the page.
 *  - Neutrals are violet-ink in the dark appearance and warm paper in the light one, instead of the
 *    library's neutral zinc. Text and muted keep the palette's contrast relationship.
 *  - Accent is scarce: selection, focus and the one primary action per screen. Its gel endpoints are
 *    derived from the accent so the gradient belongs to the same family.
 *  - Type is a two-voice scale (see `AppDefaultTypography`): serif for display and section headings,
 *    sans for everything the user operates. Tracking tightens as size grows.
 *  - Shape is a single ladder (12 / 20 / 28) plus the pill for chips and the navigation items.
 *  - Motion is short and linear-ish: 90 / 130 / 180 ms (see `AppMotion`), no decorative scale.
 *
 * This file is the only place the identity's colours and the navigation chrome live; `AppSlots*`
 * carry the same identity for the in-house components (cards, players, rows).
 */

/** Dark appearance neutrals: ink with a violet cast, so panels separate without borders doing all the work. */
private val NocturneDark = NocturneNeutrals(
    background = Color(0xFF08070D),
    surface = Color(0xFF121019),
    raised = Color(0xFF1B1727),
    inset = Color(0xFF0B0A11),
    text = Color(0xFFF5F2FF),
    muted = Color(0xFFA9A2C0),
    border = Color(0xFF2A2540),
    highlight = Color(0xFF453D63),
    scrim = Color(0xCC050308),
)

/** Light appearance neutrals: warm paper, ink text, and a border that reads as a printed rule. */
private val NocturneLight = NocturneNeutrals(
    background = Color(0xFFF7F4EF),
    surface = Color(0xFFFFFFFF),
    raised = Color(0xFFFFFFFF),
    inset = Color(0xFFEEE9E1),
    text = Color(0xFF171320),
    muted = Color(0xFF5B5470),
    border = Color(0xFFDAD3C6),
    highlight = Color(0xFFFFFFFF),
    scrim = Color(0x990D0A14),
)

private data class NocturneNeutrals(
    val background: Color,
    val surface: Color,
    val raised: Color,
    val inset: Color,
    val text: Color,
    val muted: Color,
    val border: Color,
    val highlight: Color,
    val scrim: Color,
)

/**
 * The palette the app renders with: the library's resolved scheme (which owns the accent family and
 * its contrast-tested `onAccent`) with Nocturne's neutrals and a gel derived from that accent.
 */
internal fun brandColors(palette: MillenniumPalette, dark: Boolean): MillenniumColors {
    val base = MillenniumColorSchemes().resolve(palette, dark)
    val n = if (dark) NocturneDark else NocturneLight
    return base.copy(
        background = n.background,
        surface = n.surface,
        raised = n.raised,
        inset = n.inset,
        text = n.text,
        muted = n.muted,
        border = n.border,
        highlight = n.highlight,
        scrim = n.scrim,
        accentTop = lerp(base.accent, if (dark) Color.White else Color.Black, if (dark) 0.22f else 0.12f),
        accentBottom = lerp(base.accent, Color.Black, if (dark) 0.45f else 0.38f),
    )
}

/**
 * The page backdrop: the flat background with a faint wash of the accent at the bottom, so screens
 * read as one continuous surface instead of a stack of rectangles. Themes that set
 * `tokens.app.background` replace it.
 */
internal fun brandBackground(colors: MillenniumColors): Brush = Brush.verticalGradient(
    0f to colors.background,
    0.55f to colors.background,
    1f to lerp(colors.background, colors.accent, 0.07f),
)

/**
 * Nocturne's navigation dock: a detached, heavily rounded bar with no drop shadow, and pill items
 * whose selection animates in 90 ms instead of the library's 150 ms.
 */
internal fun brandBottomNavigationBarTheme(): MillenniumBottomNavigationBarTheme {
    val base = defaultMillenniumBottomNavigationBarTheme()
    val chrome = base.states.default.copy(
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        itemSpacing = 2.dp,
        minimumHeight = 62.dp,
        shadowElevation = 0.dp,
        borderWidth = 1.dp,
        margin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
    )
    val item = base.item.default.copy(
        shape = RoundedCornerShape(20.dp),
        animationMillis = 90,
        pressedScale = 0.97f,
        hoverScale = 1f,
    )
    return MillenniumBottomNavigationBarTheme(
        states = MillenniumControlStateProperty.all(chrome),
        item = MillenniumControlStateProperty(
            default = item,
            hovered = item.copy(shadowElevation = 0.dp),
            focused = item.copy(borderWidth = 2.dp),
            pressed = item.copy(shadowElevation = 0.dp),
            disabled = item.copy(alpha = 0.45f),
            selected = item.copy(labelStyle = item.labelStyle.copy(fontWeight = FontWeight.SemiBold)),
        ),
    )
}
