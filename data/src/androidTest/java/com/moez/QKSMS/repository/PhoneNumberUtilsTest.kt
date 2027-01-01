/*
 * Copyright (C) 2019 Moez Bhatti <moez.bhatti@gmail.com>
 *
 * This file is part of QKSMS.
 *
 * QKSMS is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * QKSMS is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with QKSMS.  If not, see <http://www.gnu.org/licenses/>.
 */
package dev.octoshrimpy.quik.repository

import androidx.test.InstrumentationRegistry
import androidx.test.runner.AndroidJUnit4
import dev.octoshrimpy.quik.util.PhoneNumberUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class PhoneNumberUtilsTest {

    private val context = InstrumentationRegistry.getInstrumentation().context
    private val phoneNumberUtils = PhoneNumberUtils(context)

    @Before
    fun setup() {
        Locale.setDefault(Locale.US)
    }

    @Test
    fun compare_identicalNumbers_returnsTrue() {
        assertTrue(phoneNumberUtils.compare("+1 123 456 7890", "+1 123 456 7890"))
    }

    @Test
    fun compare_IdenticalNsnsWithOneMissingCountryCode_returnsTrue() {
        assertTrue(phoneNumberUtils.compare("+1 123 456 7890", "123 456 7890"))
    }

    @Test
    fun compare_IdenticalNsnsWithOnePoorlyFormattedCountryCode_returnsTrue() {
        assertTrue(phoneNumberUtils.compare("+1 123 456 7890", "1 123 456 7890"))
    }

    @Test
    fun compare_IdenticalFullNationalAustralianNsnsWithOneMissingCountryCode_returnsTrue() {
        assertTrue(phoneNumberUtils.compare("+61 4 1234 5678", "04 1234 5678"))
    }

    @Test
    fun compare_InvalidShortNsnMatch_returnsFalse() {
        assertFalse(phoneNumberUtils.compare("+1 123 456 7890", "67890"))
    }

    @Test
    fun compare_unequalNumbers_returnsFalse() {
        assertFalse(phoneNumberUtils.compare("123 456 7890", "234 567 8901"))
    }

    @Test
    fun compare_formatted_SenderID_returnsTrue() {
        assertTrue(phoneNumberUtils.compare("Vi-CARE-S", "ViCARES"))
    }

    @Test
    fun compare_different_SenderID_returnsFalse() {
        assertFalse(phoneNumberUtils.compare("VM-ViCARE-S", "VZ-ViCARE-S"))
    }

    @Test
    fun restoreInternationalPrefix_simCountryCodeWithoutPlus_addsPlus() {
        assertEquals("+33612345678", phoneNumberUtils.restoreInternationalPrefix("33612345678", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_nanpNumberWithLeadingOne_addsPlus() {
        assertEquals("+12015550123", phoneNumberUtils.restoreInternationalPrefix("12015550123", "US"))
    }

    @Test
    fun restoreInternationalPrefix_numberWithPlus_isUnchanged() {
        assertEquals("+33612345678", phoneNumberUtils.restoreInternationalPrefix("+33612345678", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_nationalNumber_isUnchanged() {
        assertEquals("0612345678", phoneNumberUtils.restoreInternationalPrefix("0612345678", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_nationalNumberFromAnotherRegion_isUnchanged() {
        assertEquals("2015550123", phoneNumberUtils.restoreInternationalPrefix("2015550123", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_otherCountryCodeWithoutPlus_isUnchanged() {
        assertEquals("4915123456789", phoneNumberUtils.restoreInternationalPrefix("4915123456789", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_shortCode_isUnchanged() {
        assertEquals("36179", phoneNumberUtils.restoreInternationalPrefix("36179", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_senderId_isUnchanged() {
        assertEquals("ViCARES", phoneNumberUtils.restoreInternationalPrefix("ViCARES", "FR"))
    }

    @Test
    fun restoreInternationalPrefix_unknownRegion_isUnchanged() {
        assertEquals("33612345678", phoneNumberUtils.restoreInternationalPrefix("33612345678", ""))
    }
}
