package com.bipuldevashish.habittracker.feature.stats.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bipuldevashish.habittracker.core.domain.CurrentDateSource
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import com.bipuldevashish.habittracker.core.domain.habit.progressOn
import com.bipuldevashish.habittracker.core.domain.habit.progressThisWeek
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StatsViewModel(habits: HabitLocalDataSource, currentDate: CurrentDateSource) : ViewModel() {
    val state = combine(habits.observeHabits(), currentDate.observeToday(), ::toState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), StatsState())

    private val _events = Channel<StatsEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: StatsAction) {
        val event = when (action) {
            StatsAction.OnBackClick -> StatsEvent.NavigateBack
            is StatsAction.OnHabitClick -> StatsEvent.NavigateToEditor(action.habitId)
        }
        viewModelScope.launch { _events.send(event) }
    }

    private fun toState(all: List<HabitHistory>, today: LocalDate): StatsState {
        val habits = all.map { it.toHabitStreakUi(today) }
        return StatsState(
            isLoaded = true,
            weekPercent = (all.progressThisWeek(today).ratio * PERCENT).roundToInt(),
            bestStreak = habits.maxOfOrNull { it.bestStreak } ?: 0,
            weeks = all.toHeatmap(today),
            habits = habits
        )
    }

    private fun HabitHistory.toHabitStreakUi(today: LocalDate) = HabitStreakUi(
        id = habit.id,
        name = habit.name,
        icon = habit.icon,
        currentStreak = currentStreak(today),
        bestStreak = bestStreak(today)
    )

    private fun List<HabitHistory>.toHeatmap(today: LocalDate): List<List<HeatmapDayUi>> {
        val firstDay = today
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .minusWeeks(HEATMAP_WEEKS - 1L)
        val dayCount = HEATMAP_WEEKS * DayOfWeek.entries.size
        return List(dayCount) { index ->
            val date = firstDay.plusDays(index.toLong())
            val progress = progressOn(date)
            HeatmapDayUi(
                date = date,
                progress = progress,
                level = progress.toLevel(),
                isToday = date == today,
                isFuture = date > today
            )
        }.chunked(DayOfWeek.entries.size)
    }

    /** Only a day with everything completed gets the highest level. */
    private fun Progress.toLevel(): CompletionLevel = when {
        completed == 0 -> CompletionLevel.NONE
        completed == scheduled -> CompletionLevel.FULL
        ratio <= LOW_MAX -> CompletionLevel.LOW
        ratio <= MEDIUM_MAX -> CompletionLevel.MEDIUM
        else -> CompletionLevel.HIGH
    }

    private companion object {
        /** Keeps the state during a rotation. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val PERCENT = 100
        const val HEATMAP_WEEKS = 4
        const val LOW_MAX = 0.25f
        const val MEDIUM_MAX = 0.5f
    }
}
