package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek

sealed interface HabitEditorAction {
    data object OnBackClick : HabitEditorAction
    data object OnIconPickerToggle : HabitEditorAction
    data class OnIconSelect(val icon: HabitIcon) : HabitEditorAction
    data class OnNameChange(val name: String) : HabitEditorAction
    data class OnDayToggle(val day: DayOfWeek) : HabitEditorAction
    data object OnSaveClick : HabitEditorAction
    data object OnDiscardClick : HabitEditorAction
    data object OnDeleteClick : HabitEditorAction
    data object OnDeleteDismiss : HabitEditorAction
    data object OnDeleteConfirm : HabitEditorAction
}
