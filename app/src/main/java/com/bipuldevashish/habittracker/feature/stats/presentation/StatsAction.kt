package com.bipuldevashish.habittracker.feature.stats.presentation

sealed interface StatsAction {
    data object OnBackClick : StatsAction
    data class OnHabitClick(val habitId: Long) : StatsAction
}
