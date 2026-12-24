package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import com.bipuldevashish.habittracker.core.presentation.UiText

sealed interface HabitEditorEvent {
    data object Close : HabitEditorEvent
    data class ShowMessage(val message: UiText) : HabitEditorEvent
}
