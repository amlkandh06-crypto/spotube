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

package org.spotube.spotube.core.crash

/**
 * The crash log this platform keeps, newest last, or null where the platform keeps none.
 *
 * Android writes one from [org.spotube.spotube.core.crash.CrashGuard]; the other targets have no
 * process-wide crash handler to read from yet, so they answer null and the settings row says there is
 * nothing recorded rather than pretending.
 */
expect fun readCrashLog(): String?

/** Drops the stored crash log. Returns true when something was removed. */
expect fun clearCrashLog(): Boolean
