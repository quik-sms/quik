package dev.octoshrimpy.quik.blocking

import dev.octoshrimpy.quik.model.MessageContentFilter
import timber.log.Timber
import java.util.regex.PatternSyntaxException

object MessageFilterMatcher {

    fun matches(
        filter: MessageContentFilter,
        messageBody: String,
        address: String,
        contactName: String? = null
    ): Boolean {
        if (filter.value.isEmpty() && filter.senderValue.isEmpty()) return false

        return try {
            matchesContent(filter, messageBody) &&
                (matchesSender(filter, address) || (contactName != null && matchesSender(filter, contactName)))
        } catch (e: PatternSyntaxException) {
            Timber.w("Invalid regex in content filter, skipping")
            false
        }
    }

    private fun matchesContent(filter: MessageContentFilter, messageBody: String): Boolean = when {
        filter.value.isEmpty() -> true
        filter.isRegex -> Regex(filter.value).matches(messageBody)
        filter.caseSensitive -> wholeWordRegex(filter.value).matches(messageBody)
        else -> wholeWordRegex(filter.value.lowercase()).matches(messageBody.lowercase())
    }

    private fun matchesSender(filter: MessageContentFilter, address: String): Boolean = when {
        filter.senderValue.isEmpty() -> true
        filter.senderIsRegex -> Regex(filter.senderValue).matches(address)
        else -> address.contains(filter.senderValue, ignoreCase = !filter.senderCaseSensitive)
    }

    private fun wholeWordRegex(word: String) = Regex("[\\s\\S]*\\b" + Regex.escape(word) + "\\b[\\s\\S]*")

}
