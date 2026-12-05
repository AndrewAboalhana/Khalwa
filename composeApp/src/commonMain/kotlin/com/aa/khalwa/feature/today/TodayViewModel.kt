package com.aa.khalwa.feature.today

import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import com.aa.khalwa.data.PlanRepository
import com.aa.khalwa.data.Stop
import com.aa.khalwa.data.StreakCalculator
import com.aa.khalwa.data.UserRepository
import com.aa.khalwa.data.todayLocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class TodayViewModel(
    private val plan: PlanRepository,
    private val user: UserRepository,
) : MviViewModel<TodayState, TodayIntent, TodayEffect>(TodayState()) {
    init { onIntent(TodayIntent.Load) }

    override fun handle(intent: TodayIntent) {
        when (intent) {
            TodayIntent.Load, TodayIntent.Refresh -> viewModelScope.launch {
                if (intent == TodayIntent.Load) setState { copy(loading = true, error = false) }
                try {
                    val today = todayLocalDate()
                    val result = withContext(Dispatchers.IO) { loadData(today) }
                    if (result.planMode == "church") {
                        setState { copy(loading = false, planMode = "church", todayDone = result.todayDone, daysAway = result.daysAway, weekDone = result.weekDone, weekGoal = result.weekGoal, totalGoalWeeks = result.totalGoalWeeks) }
                    } else if (result.stop == null) {
                        setState { copy(loading = false, error = true) }
                    } else {
                        setState {
                            copy(
                                loading = false,
                                stopId = result.stop.id,
                                stopRef = result.stop.ref,
                                stopTitle = result.stop.title,
                                minutes = result.stop.minutes,
                                weekDone = result.weekDone,
                                weekGoal = result.weekGoal,
                                totalGoalWeeks = result.totalGoalWeeks,
                                todayDone = result.todayDone,
                                daysAway = result.daysAway,
                                planMode = "mark",
                            )
                        }
                    }
                } catch (_: Exception) {
                    setState { copy(loading = false, error = true) }
                }
            }
            TodayIntent.StartStop -> emit(TodayEffect.OpenReader(state.value.stopId))
            TodayIntent.OpenChurchReadings -> emit(TodayEffect.OpenLectionary)
        }
    }

    private suspend fun loadData(today: LocalDate): LoadResult {
        val completed = user.completedDays()
        val todayStr = today.toString()
        val todayDone = user.isDayDone(todayStr)
        val mode = user.planMode()
        val pos = user.planPos(mode, completed.size)
        val stopIndex = if (todayDone) (pos - 1).coerceAtLeast(0) else pos
        val stop = if (mode == "church") null else plan.stopAt(stopIndex, mode)
        val goal = user.weekGoal()
        val weekDone = StreakCalculator.weekDone(completed, today)
        val totalGoalWeeks = StreakCalculator.totalGoalWeeks(completed, goal, today)
        val away = user.daysSinceLastReading(today) ?: 0
        return LoadResult(stop, weekDone, goal, totalGoalWeeks, todayDone, away, mode)
    }

    private data class LoadResult(
        val stop: Stop?,
        val weekDone: Int,
        val weekGoal: Int,
        val totalGoalWeeks: Int,
        val todayDone: Boolean,
        val daysAway: Int,
        val planMode: String,
    )
}
