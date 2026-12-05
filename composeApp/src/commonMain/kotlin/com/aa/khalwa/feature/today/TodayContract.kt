package com.aa.khalwa.feature.today

import com.aa.khalwa.core.mvi.UiEffect
import com.aa.khalwa.core.mvi.UiIntent
import com.aa.khalwa.core.mvi.UiState

data class TodayState(
    val loading: Boolean = true,
    val stopId: String = "",
    val stopRef: String = "",
    val stopTitle: String = "",
    val minutes: Int = 0,
    val weekDone: Int = 0,
    val weekGoal: Int = 3,
    val totalGoalWeeks: Int = 0,
    val todayDone: Boolean = false,
    val error: Boolean = false,
    val daysAway: Int = 0,
    val planMode: String = "mark",
) : UiState

sealed interface TodayIntent : UiIntent {
    data object Load : TodayIntent
    data object Refresh : TodayIntent
    data object StartStop : TodayIntent
    data object OpenChurchReadings : TodayIntent
}

sealed interface TodayEffect : UiEffect {
    data class OpenReader(val stopId: String) : TodayEffect
    data object OpenLectionary : TodayEffect
}
