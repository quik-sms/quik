/*
 * Copyright (C) 2026
 *
 * This file is part of QUIK.
 *
 * QUIK is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * QUIK is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with QUIK.  If not, see <http://www.gnu.org/licenses/>.
 */
package dev.octoshrimpy.quik.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Contact sync merges all of the phone numbers that have the same key into one contact */
class LookupKeyTest {

    @Test
    fun differentContactsWithSameLookupKey_haveDifferentKeys() {
        assertNotEquals(uniqueLookupKey("1234i", 1), uniqueLookupKey("1234i", 2))
    }

    @Test
    fun differentContactsWithoutLookupKey_haveDifferentKeys() {
        assertNotEquals(uniqueLookupKey(null, 1), uniqueLookupKey("", 2))
    }

    @Test
    fun sameContact_hasSameKey() {
        assertEquals("1234i1/1", uniqueLookupKey("1234i1", 1))
    }

}
