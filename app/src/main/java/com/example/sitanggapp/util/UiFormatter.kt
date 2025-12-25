package com.example.sitanggapp.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object UiFormatter {
    fun normalizeText(input: String?): String {
        var s = input ?: return ""
        s = s.replace("\\r\\n", "\n")
        s = s.replace("\\n", "\n")
        s = s.replace("\\r", "\r")
        s = s.replace("\\t", "\t")
        s = s.replace("\\\"", "\"")
        while (s.contains("\"\"")) {
            s = s.replace("\"\"", "\"")
        }

        s = s.trim()
        while (s.length >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length - 1).trim()
        }
        while (s.length >= 2 && s.startsWith("'") && s.endsWith("'")) {
            s = s.substring(1, s.length - 1).trim()
        }
        while (s.length >= 2 && s.startsWith("“") && s.endsWith("”")) {
            s = s.substring(1, s.length - 1).trim()
        }

        while (s.isNotEmpty() && (s.startsWith("\"") || s.startsWith("'") || s.startsWith("“"))) {
            s = s.drop(1).trimStart()
        }
        while (s.isNotEmpty() && (s.endsWith("\"") || s.endsWith("'") || s.endsWith("”"))) {
            s = s.dropLast(1).trimEnd()
        }
        return s
    }

    fun formatTanggalFromServer(createdAt: String?): String {
        val raw = createdAt?.trim().orEmpty()
        val out = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        if (raw.isBlank()) return out.format(Date())

        val parsers = listOf(
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            },
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            },
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US),
            SimpleDateFormat("yyyy-MM-dd", Locale.US)
        )

        for (parser in parsers) {
            try {
                val date = parser.parse(raw)
                if (date != null) return out.format(date)
            } catch (_: Exception) {
                // ignore
            }
        }
        return raw
    }
}
