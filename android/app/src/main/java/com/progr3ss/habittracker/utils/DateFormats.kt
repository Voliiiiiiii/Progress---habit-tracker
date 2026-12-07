package com.progr3ss.habittracker.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateFormats {

    // The server sends "2025-11-26" or a full ISO timestamp, show it as "Wed, 26 Nov 2025"
    fun formatDay(raw: String?): String? {
        if (raw == null) return null
        return try {
            LocalDate.parse(raw.take(10)).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
        } catch (_: Exception) {
            raw
        }
    }
}
