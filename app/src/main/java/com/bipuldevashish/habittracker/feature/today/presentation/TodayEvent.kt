package com.bipuldevashish.habittracker.feature.today.presentation

import com.bipuldevashish.habittracker.core.presentation.UiText

sealed interface TodayEvent {
    data object NavigateToStats : TodayEvent

    /** A null [habitId] creates a new habit. */
    data class NavigateToEditor(val habitId: Long?) : TodayEvent
    data class ShowMessage(val message: UiText) : TodayEvent
}
