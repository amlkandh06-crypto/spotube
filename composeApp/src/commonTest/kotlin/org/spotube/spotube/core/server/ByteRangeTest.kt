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
import kotlin.test.assertNull

class ByteRangeTest {

    @Test
    fun `an explicit range is served as asked`() {
        assertEquals(0L to 99L, parseRange("bytes=0-99", fileSize = 1000))
        assertEquals(500L to 999L, parseRange("bytes=500-999", fileSize = 1000))
    }

    @Test
    fun `an open ended range runs to the last byte`() {
        assertEquals(500L to 999L, parseRange("bytes=500-", fileSize = 1000))
        assertEquals(0L to 999L, parseRange("bytes=0-", fileSize = 1000))
    }

    @Test
    fun `a suffix range serves the last bytes, not the first ones`() {
        assertEquals(500L to 999L, parseRange("bytes=-500", fileSize = 1000))
        assertEquals(999L to 999L, parseRange("bytes=-1", fileSize = 1000))
    }

    @Test
    fun `a suffix longer than the file is the whole file`() {
        assertEquals(0L to 999L, parseRange("bytes=-5000", fileSize = 1000))
    }

    @Test
    fun `an end past the file is clamped to the last byte`() {
        assertEquals(0L to 999L, parseRange("bytes=0-999999", fileSize = 1000))
    }

    @Test
    fun `a range that cannot be served is rejected`() {
        assertNull(parseRange("bytes=1000-", fileSize = 1000))
        assertNull(parseRange("bytes=200-100", fileSize = 1000))
        assertNull(parseRange("bytes=-", fileSize = 1000))
        assertNull(parseRange("bytes=-0", fileSize = 1000))
        assertNull(parseRange("bytes=abc-def", fileSize = 1000))
        assertNull(parseRange("items=0-10", fileSize = 1000))
        assertNull(parseRange("bytes=0-10", fileSize = 0))
    }
}
