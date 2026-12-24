package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.compose.runtime.Stable
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek

/**
 * @property isLoaded False until the habit being edited has been read.
 * @property isBusy True while saving or deleting.
 */
@Stable
data class HabitEditorState(
    val isNewHabit: Boolean = true,
    val isLoaded: Boolean = true,
    val icon: HabitIcon = HabitIcon.RUN,
    val name: String = "",
    val days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
    val isIconPickerOpen: Boolean = isNewHabit,
    val isNameMissing: Boolean = false,
    val areDaysMissing: Boolean = false,
    val isDeleteDialogOpen: Boolean = false,
    val isBusy: Boolean = false
)
