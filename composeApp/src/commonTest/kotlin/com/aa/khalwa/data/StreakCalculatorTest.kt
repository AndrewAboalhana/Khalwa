package com.aa.khalwa.data

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakCalculatorTest {

    private val monday = LocalDate(2025, 1, 6)   // Monday
    private val wednesday = LocalDate(2025, 1, 8) // Wednesday
    private val sunday = LocalDate(2025, 1, 12)  // Sunday (same week)
    private val nextMonday = LocalDate(2025, 1, 13)

    @Test
    fun weekDone_countsOnlyCurrentWeek() {
        val days = listOf("2025-01-06", "2025-01-08", "2024-12-30") // 2 this week, 1 prior week
        assertEquals(2, StreakCalculator.weekDone(days, wednesday))
    }

    @Test
    fun weekDone_zeroWhenNoReadingsThisWeek() {
        val days = listOf("2024-12-30", "2024-12-31")
        assertEquals(0, StreakCalculator.weekDone(days, monday))
    }

    @Test
    fun weekDone_sundayStillInSameWeek() {
        val days = listOf("2025-01-06", "2025-01-12")
        assertEquals(2, StreakCalculator.weekDone(days, sunday))
    }

    @Test
    fun totalGoalWeeks_countsCompletedPastWeeks() {
        // Week of Dec 30 (Mon): 3 days done → goal week (goal=3)
        // Week of Jan 6 (Mon, current): partial — not counted yet
        val days = listOf("2024-12-30", "2024-12-31", "2025-01-02", "2025-01-06")
        assertEquals(1, StreakCalculator.totalGoalWeeks(days, goal = 3, today = wednesday))
    }

    @Test
    fun totalGoalWeeks_missedWeekNotCounted() {
        val days = listOf("2024-12-30", "2024-12-31") // only 2 out of goal 3
        assertEquals(0, StreakCalculator.totalGoalWeeks(days, goal = 3, today = wednesday))
    }

    @Test
    fun totalGoalWeeks_neverResetsAcrossWeeks() {
        // Two past goal weeks, check cumulative count
        val days = listOf(
            "2024-12-23", "2024-12-24", "2024-12-25", // week 1: 3 days ✓
            "2024-12-30", "2024-12-31", "2025-01-02", // week 2: 3 days ✓
        )
        assertEquals(2, StreakCalculator.totalGoalWeeks(days, goal = 3, today = wednesday))
    }

    @Test
    fun totalGoalWeeks_emptyIsZero() {
        assertEquals(0, StreakCalculator.totalGoalWeeks(emptyList(), goal = 3, today = monday))
    }

    @Test
    fun totalGoalWeeks_currentWeekExcluded() {
        val days = listOf("2025-01-06", "2025-01-07", "2025-01-08") // all this week
        assertEquals(0, StreakCalculator.totalGoalWeeks(days, goal = 3, today = wednesday))
    }
}
