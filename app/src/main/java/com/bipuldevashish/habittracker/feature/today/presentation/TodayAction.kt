package com.bipuldevashish.habittracker.feature.today.presentation

sealed interface TodayAction {
    data object OnStatsClick : TodayAction
    data object OnAddHabitClick : TodayAction
    data class OnHabitClick(val habitId: Long) : TodayAction
    data class OnCompletedChange(val habitId: Long, val isCompleted: Boolean) : TodayAction
}
