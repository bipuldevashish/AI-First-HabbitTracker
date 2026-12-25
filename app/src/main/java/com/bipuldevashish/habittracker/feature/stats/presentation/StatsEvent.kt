package com.bipuldevashish.habittracker.feature.stats.presentation

sealed interface StatsEvent {
    data object NavigateBack : StatsEvent
    data class NavigateToEditor(val habitId: Long) : StatsEvent
}
