package com.aa.khalwa.data

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

object StreakCalculator {

    // Monday of the week containing `date` (ISO week: Mon-Sun)
    private fun weekStart(date: LocalDate): LocalDate {
        val dow = date.dayOfWeek.ordinal // Mon=0 … Sun=6
        return date.minus(dow, DateTimeUnit.DAY)
    }

    fun weekDone(completedDays: List<String>, today: LocalDate): Int {
        val start = weekStart(today)
        val end = start.plus(6, DateTimeUnit.DAY)
        return completedDays.count { day ->
            runCatching { LocalDate.parse(day) }.getOrNull()
                ?.let { it >= start && it <= end } == true
        }
    }

    fun totalGoalWeeks(completedDays: List<String>, goal: Int, today: LocalDate): Int {
        val dates = completedDays.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
        if (dates.isEmpty()) return 0
        val currentWeekStart = weekStart(today)
        // Group by week start, count only weeks before the current week
        return dates
            .groupBy { weekStart(it) }
            .filter { (ws, _) -> ws < currentWeekStart }
            .count { (_, days) -> days.size >= goal }
    }
}
