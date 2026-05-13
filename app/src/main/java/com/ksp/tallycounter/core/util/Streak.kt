package com.ksp.tallycounter.core.util

import com.ksp.tallycounter.domain.model.CounterEntry
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Returns a Pair<currentStreak, bestStreak> based on consecutive days with at least one positive delta. */
fun computeStreaks(entries: List<CounterEntry>, zone: ZoneId = ZoneId.systemDefault()): Pair<Int, Int> {
    if (entries.isEmpty()) return 0 to 0
    val days = entries
        .filter { it.delta > 0 }
        .map { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
        .toSortedSet()
    if (days.isEmpty()) return 0 to 0

    var best = 1
    var run = 1
    val ordered = days.toList()
    for (i in 1 until ordered.size) {
        if (ordered[i] == ordered[i - 1].plusDays(1)) {
            run++; best = maxOf(best, run)
        } else run = 1
    }
    val today = LocalDate.now(zone)
    val current = when {
        today in days -> {
            var c = 1; var d = today
            while (d.minusDays(1) in days) { c++; d = d.minusDays(1) }
            c
        }
        today.minusDays(1) in days -> {
            var c = 1; var d = today.minusDays(1)
            while (d.minusDays(1) in days) { c++; d = d.minusDays(1) }
            c
        }
        else -> 0
    }
    return current to best
}
