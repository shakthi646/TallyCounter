package com.ksp.tallycounter.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class TimeRange { TODAY, THIS_WEEK, LAST_WEEK, THIS_MONTH }

data class DateWindow(val startMillis: Long, val endMillisExclusive: Long) {
    operator fun contains(timestamp: Long) = timestamp in startMillis until endMillisExclusive
}

fun TimeRange.window(zone: ZoneId = ZoneId.systemDefault(), today: LocalDate = LocalDate.now(zone)): DateWindow {
    val startOfDay = today.atStartOfDay()
    val (start, end) = when (this) {
        TimeRange.TODAY -> startOfDay to startOfDay.plusDays(1)
        TimeRange.THIS_WEEK -> {
            val mon = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay()
            mon to mon.plusDays(7)
        }
        TimeRange.LAST_WEEK -> {
            val mon = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(1).atStartOfDay()
            mon to mon.plusDays(7)
        }
        TimeRange.THIS_MONTH -> {
            val first = today.withDayOfMonth(1).atStartOfDay()
            first to first.plusMonths(1)
        }
    }
    return DateWindow(start.toMillis(zone), end.toMillis(zone))
}

private fun LocalDateTime.toMillis(zone: ZoneId) = atZone(zone).toInstant().toEpochMilli()

fun daysBetween(startMillis: Long, endMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Int {
    val a = java.time.Instant.ofEpochMilli(startMillis).atZone(zone).toLocalDate()
    val b = java.time.Instant.ofEpochMilli(endMillis).atZone(zone).toLocalDate()
    return ChronoUnit.DAYS.between(a, b).toInt()
}
