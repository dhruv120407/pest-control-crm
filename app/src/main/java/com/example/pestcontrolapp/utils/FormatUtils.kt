package com.example.pestcontrolapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Formatting helpers for phone numbers and dates across customer views.
 */
object FormatUtils {

    private const val TIMESTAMP_PATTERN = "dd MMM yyyy, hh:mm a"

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "N/A"
        val df = SimpleDateFormat(TIMESTAMP_PATTERN, Locale.getDefault())
        return df.format(Date(millis))
    }

    fun formatPhone(rawPhone: String): String {
        val trimmed = rawPhone.trim()
        if (trimmed.isBlank()) return "Not provided"
        val digits = trimmed.filter { it.isDigit() }
        // Format plain 10-digit numbers as XXXXX XXXXX for readability; leave international formats intact.
        return if (!trimmed.startsWith("+") && digits.length == 10 && trimmed.all { it.isDigit() || it == ' ' || it == '-' }) {
            "${digits.substring(0, 5)} ${digits.substring(5)}"
        } else {
            trimmed
        }
    }

    fun formatServiceDate(dateStr: String, fallback: String = "Not scheduled"): String {
        return dateStr.trim().ifBlank { fallback }
    }
}
