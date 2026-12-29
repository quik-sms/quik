package dev.octoshrimpy.quik.common.util

/**
 * Detects a one-time password / verification code inside an incoming SMS body.
 * Added for the OTP copy-code feature (notification action + in-app copy).
 */
object OtpUtils {

    // the message must look like an OTP / verification message
    private val keywordRegex = Regex(
        "(?i)\\b(otp|one[\\s-]?time|verification|verify|code|passcode|pin|password|2fa|" +
        "two[\\s-]?factor|authentication|auth|security code|login code|access code)\\b"
    )

    // 4-8 consecutive digits, not part of a longer number
    private val codeRegex = Regex("(?<!\\d)\\d{4,8}(?!\\d)")

    /** Returns the detected code (digits only) or null if the body isn't an OTP message. */
    fun extract(body: String?): String? {
        if (body.isNullOrBlank()) return null
        if (!keywordRegex.containsMatchIn(body)) return null

        // collapse single separators sitting between two digits: "123 456" / "123-456" -> "123456"
        val normalized = body.replace(Regex("(?<=\\d)[\\s-](?=\\d)"), "")

        return codeRegex.findAll(normalized)
            .map { it.value }
            .firstOrNull { it.length in 4..8 }
    }

    fun hasCode(body: String?): Boolean = extract(body) != null
}
