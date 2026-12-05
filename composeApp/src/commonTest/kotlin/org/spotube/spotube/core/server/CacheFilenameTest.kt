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

package org.spotube.spotube.core.server

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CacheFilenameTest {

    @Test
    fun `the suffix is a stable eight digit hex string`() {
        assertEquals("local:0f1e2d3c".cacheFileNameSuffix(), "local:0f1e2d3c".cacheFileNameSuffix())
        assertEquals(8, "youtube:v1abc".cacheFileNameSuffix().length)
        assertTrue("youtube:v1abc".cacheFileNameSuffix().all { it in "0123456789abcdef" })
    }

    @Test
    fun `different track ids get different suffixes`() {
        assertNotEquals("youtube:aaa".cacheFileNameSuffix(), "youtube:aab".cacheFileNameSuffix())
    }
}
