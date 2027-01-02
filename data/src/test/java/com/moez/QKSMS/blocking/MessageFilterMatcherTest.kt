package dev.octoshrimpy.quik.blocking

import dev.octoshrimpy.quik.model.MessageContentFilter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageFilterMatcherTest {

    private fun filter(
        value: String = "",
        caseSensitive: Boolean = false,
        isRegex: Boolean = false,
        senderValue: String = "",
        senderCaseSensitive: Boolean = false,
        senderIsRegex: Boolean = false
    ) = MessageContentFilter(
        value = value,
        caseSensitive = caseSensitive,
        isRegex = isRegex,
        senderValue = senderValue,
        senderCaseSensitive = senderCaseSensitive,
        senderIsRegex = senderIsRegex
    )

    @Test
    fun `blank filter never matches`() {
        assertFalse(MessageFilterMatcher.matches(filter(), "anything", "+15551234567"))
    }

    @Test
    fun `content only matches whole word ignoring case`() {
        val f = filter(value = "promo")
        assertTrue(MessageFilterMatcher.matches(f, "Big PROMO today", "+1"))
        assertFalse(MessageFilterMatcher.matches(f, "promotion today", "+1"))
    }

    @Test
    fun `content case sensitive`() {
        val f = filter(value = "Promo", caseSensitive = true)
        assertTrue(MessageFilterMatcher.matches(f, "Promo code", "+1"))
        assertFalse(MessageFilterMatcher.matches(f, "promo code", "+1"))
    }

    @Test
    fun `content regex matches whole body`() {
        val f = filter(value = "\\d{6} is your code", isRegex = true)
        assertTrue(MessageFilterMatcher.matches(f, "123456 is your code", "+1"))
        assertFalse(MessageFilterMatcher.matches(f, "Hi, 123456 is your code", "+1"))
    }

    @Test
    fun `sender only plain contains ignoring case`() {
        val f = filter(senderValue = "mybank")
        assertTrue(MessageFilterMatcher.matches(f, "hello", "MyBank-Alerts"))
        assertFalse(MessageFilterMatcher.matches(f, "hello", "OtherBank"))
    }

    @Test
    fun `sender plain case sensitive`() {
        val f = filter(senderValue = "MyBank", senderCaseSensitive = true)
        assertTrue(MessageFilterMatcher.matches(f, "hello", "MyBank"))
        assertFalse(MessageFilterMatcher.matches(f, "hello", "MYBANK"))
    }

    @Test
    fun `sender plain matches part of number`() {
        assertTrue(MessageFilterMatcher.matches(filter(senderValue = "555"), "hi", "+15551234567"))
    }

    @Test
    fun `sender regex matches whole address`() {
        val f = filter(senderValue = "\\+1555\\d+", senderIsRegex = true)
        assertTrue(MessageFilterMatcher.matches(f, "hi", "+15551234567"))
        assertFalse(MessageFilterMatcher.matches(f, "hi", "+15561234567"))
    }

    @Test
    fun `both fields require both to match`() {
        val f = filter(value = "win", senderValue = "555")
        assertTrue(MessageFilterMatcher.matches(f, "You win!", "+15551234567"))
        assertFalse(MessageFilterMatcher.matches(f, "You win!", "+14441234567"))
        assertFalse(MessageFilterMatcher.matches(f, "Hello", "+15551234567"))
    }

    @Test
    fun `sender matches contact name when given`() {
        val f = filter(senderValue = "mom")
        assertTrue(MessageFilterMatcher.matches(f, "hi", "+15551234567", "Mom"))
        assertFalse(MessageFilterMatcher.matches(f, "hi", "+15551234567"))
        assertFalse(MessageFilterMatcher.matches(f, "hi", "+15551234567", "Dad"))
    }

    @Test
    fun `sender regex matches contact name`() {
        val f = filter(senderValue = "Work .*", senderIsRegex = true)
        assertTrue(MessageFilterMatcher.matches(f, "hi", "+15551234567", "Work Alice"))
    }

    @Test
    fun `invalid regex does not match or throw`() {
        assertFalse(MessageFilterMatcher.matches(filter(senderValue = "(", senderIsRegex = true), "hi", "("))
        assertFalse(MessageFilterMatcher.matches(filter(value = "[", isRegex = true), "[", "+1"))
    }

}
