package com.ksp.tallycounter.core.util

import androidx.compose.ui.graphics.Color
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun parseColorHex(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (_: Throwable) {
    Color(0xFFB69CFF)
}

fun Color.toHex(): String {
    val v = value
    val a = ((v shr 56) and 0xFFu).toInt()
    val r = ((v shr 48) and 0xFFu).toInt()
    val g = ((v shr 40) and 0xFFu).toInt()
    val b = ((v shr 32) and 0xFFu).toInt()
    return String.format(Locale.US, "#%02X%02X%02X%02X", a, r, g, b)
}

private val timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
private val dateFmt = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

fun formatTime(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(timeFmt)

fun formatDate(date: LocalDate): String = date.format(dateFmt)

fun formatSigned(value: Int): String = if (value >= 0) "+$value" else value.toString()
