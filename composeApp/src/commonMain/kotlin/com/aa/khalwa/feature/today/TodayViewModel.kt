package com.aa.khalwa.feature.today

import androidx.lifecycle.viewModelScope
import com.aa.khalwa.core.mvi.MviViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TodayViewModel : MviViewModel<TodayState, TodayIntent, TodayEffect>(TodayState()) {
    init { onIntent(TodayIntent.Load) }

    override fun handle(intent: TodayIntent) {
        when (intent) {
            TodayIntent.Load -> viewModelScope.launch {
                setState { copy(loading = true, error = false) }
                delay(400) // TODO: Katameros + UserRepository
                setState { copy(loading = false, stopRef = "مرقس ١: ١٤–٢٠", stopTitle = "يسوع بيدعو أول تلاميذه", minutes = 3, weekDone = 1, weekGoal = 3) }
            }
            TodayIntent.StartStop -> emit(TodayEffect.OpenReader(state.value.stopRef))
        }
    }
}
