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

package org.spotube.spotube.modules.settings.sections

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.spotube.spotube.core.crash.clearCrashLog
import org.spotube.spotube.core.crash.readCrashLog
import org.spotube.spotube.core.ui.component.ErrorLogDialog
import org.spotube.spotube.modules.settings.components.SettingCardItem
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxInformation
import org.jetbrains.compose.resources.stringResource
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.settings_crash_log_empty
import spotube.composeapp.generated.resources.settings_crash_log_subtitle
import spotube.composeapp.generated.resources.settings_crash_log_title
import spotube.composeapp.generated.resources.settings_section_diagnostics

/**
 * The one thing a user can do about a crash: read what the app recorded and copy it out.
 *
 * Without this the log sits in the app's private storage where nothing but adb can reach it.
 */
internal fun LazyListScope.diagnosticsSection() {
    settingsSectionHeader(Res.string.settings_section_diagnostics)
    settingsSectionCard(items = listOf { CrashLogCard() })
}

@Composable
private fun CrashLogCard() {
    var log by remember { mutableStateOf(readCrashLog()) }
    var showLog by remember { mutableStateOf(false) }
    val title = stringResource(Res.string.settings_crash_log_title)

    SettingCardItem(
        title = title,
        subtitle = if (log.isNullOrBlank()) {
            stringResource(Res.string.settings_crash_log_empty)
        } else {
            stringResource(Res.string.settings_crash_log_subtitle)
        },
        icon = { SettingsItemIcon(Iconsax.IconsaxInformation, title) },
        onClick = { if (!log.isNullOrBlank()) showLog = true })

    if (showLog) {
        log?.let { text ->
            ErrorLogDialog(
                errorMessage = text,
                onDismiss = {
                    showLog = false
                    clearCrashLog()
                    log = readCrashLog()
                },
                title = title)
        }
    }
}
