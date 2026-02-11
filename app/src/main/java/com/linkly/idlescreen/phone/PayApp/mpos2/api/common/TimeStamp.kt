package com.linkly.idlescreen.phone.PayApp.mpos2.api.common//package com.linkly.companion.api.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Removes magic strings and uses a more structured approach for timestamp formats
enum class TimeStampFormat(
    val format: String,
) {
    BASIC_DATE("yyyy-MM-dd"),
    BASIC_TIME("HH:mm:ss"),
    BASIC_DATE_TIME("yyyy-MM-dd'T'HH:mm:ss"),
    ISO_8601("yyyy-MM-dd'T'HH:mm:ssXXX"),
    CUSTOM("yyyy-MM-dd'T'HH:mm:ss.SSSZ"),
}

/**
 * Generates timestamp strings in various formats.
 */
object TimeStamp {
    fun generateTimeStamp(format: TimeStampFormat): String {
        // Note we api 24 requirement means we can't use 26 api...
        val dateFormat = SimpleDateFormat(format.format, Locale.getDefault())
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(Date())
    }

    // Generate timestamp with specific date offset can be + or minus
    fun generateTimeStampWithOffset(
        format: TimeStampFormat,
        days: Int = 0,
        hours: Int = 0,
        minutes: Int = 0,
    ): String {
        val dateFormat = SimpleDateFormat(format.format, Locale.getDefault())
        dateFormat.timeZone = TimeZone.getDefault()

        val offsetMillis =
            (days * 24 * 60 * 60 * 1000L) +
                    (hours * 60 * 60 * 1000L) +
                    (minutes * 60 * 1000L)

        val offsetDate = Date(System.currentTimeMillis() + offsetMillis)
        return dateFormat.format(offsetDate)
    }

    // Returns the current timezone in IANA format
    fun getTimezone(): String = TimeZone.getDefault().id
}
