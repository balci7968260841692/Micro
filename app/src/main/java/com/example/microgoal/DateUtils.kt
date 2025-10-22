package com.example.microgoal

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

object DateUtils {
    private val dayZone: ZoneId = ZoneId.of("America/Los_Angeles")
    private val isoFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val prettyFormatter: DateTimeFormatter =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

    fun todayKey(): String {
        return LocalDate.now(dayZone).format(isoFormatter)
    }

    fun prettyToday(): String = prettyFromKey(todayKey())

    fun prettyFromKey(key: String): String {
        val date = LocalDate.parse(key, isoFormatter)
        return date.format(prettyFormatter.withLocale(Locale.getDefault()))
    }

    fun lastNDaysKeys(n: Int): List<String> {
        val today = LocalDate.now(dayZone)
        return (0 until n).map { offset ->
            today.minusDays(offset.toLong()).format(isoFormatter)
        }
    }

    fun computeStreak(doneDateKeys: Set<String>): Int {
        var streak = 0
        var date = LocalDate.now(dayZone)
        while (doneDateKeys.contains(date.format(isoFormatter))) {
            streak += 1
            date = date.minusDays(1)
        }
        return streak
    }

    fun dayZone(): ZoneId = dayZone
}
