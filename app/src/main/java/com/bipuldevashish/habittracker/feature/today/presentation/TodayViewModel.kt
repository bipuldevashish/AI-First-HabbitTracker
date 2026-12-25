package com.bipuldevashish.habittracker.feature.today.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bipuldevashish.habittracker.core.domain.CurrentDateSource
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import com.bipuldevashish.habittracker.core.domain.habit.progressOn
import com.bipuldevashish.habittracker.core.domain.onFailure
import com.bipuldevashish.habittracker.core.presentation.toUiText
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodayViewModel(private val habits: HabitLocalDataSource, currentDate: CurrentDateSource) : ViewModel() {
    val state = combine(habits.observeHabits(), currentDate.observeToday(), ::toState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), TodayState())

    private val _events = Channel<TodayEvent>()
    val events = _events.receiveAsFlow()

    fun onAction(action: TodayAction) {
        when (action) {
            TodayAction.OnStatsClick -> send(TodayEvent.NavigateToStats)
            TodayAction.OnAddHabitClick -> send(TodayEvent.NavigateToEditor(habitId = null))
            is TodayAction.OnHabitClick -> send(TodayEvent.NavigateToEditor(action.habitId))
            is TodayAction.OnCompletedChange -> setCompleted(action.habitId, action.isCompleted)
        }
    }

    private fun setCompleted(habitId: Long, isCompleted: Boolean) {
        // The date on screen, so a tap right at midnight counts for the day the user was looking at.
        val date = state.value.date ?: return
        viewModelScope.launch {
            habits.setCompleted(habitId, date, isCompleted)
                .onFailure { _events.send(TodayEvent.ShowMessage(it.toUiText())) }
        }
    }

    private fun send(event: TodayEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    private fun toState(all: List<HabitHistory>, today: LocalDate) = TodayState(
        date = today,
        habits = all.filter { it.habit.isScheduledOn(today) }.map { it.toTodayHabitUi(today) },
        progress = all.progressOn(today),
        hasAnyHabits = all.isNotEmpty()
    )

    private fun HabitHistory.toTodayHabitUi(today: LocalDate) = TodayHabitUi(
        id = habit.id,
        name = habit.name,
        icon = habit.icon,
        streak = currentStreak(today),
        isCompleted = isCompletedOn(today)
    )

    private companion object {
        /** Keeps the state during a rotation. */
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
