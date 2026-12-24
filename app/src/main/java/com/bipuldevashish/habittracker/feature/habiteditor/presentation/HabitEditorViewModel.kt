package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.EmptyResult
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import com.bipuldevashish.habittracker.core.domain.map
import com.bipuldevashish.habittracker.core.domain.onFailure
import com.bipuldevashish.habittracker.core.domain.onSuccess
import com.bipuldevashish.habittracker.core.presentation.toUiText
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

class HabitEditorViewModel(
    route: HabitEditorRoute,
    private val savedStateHandle: SavedStateHandle,
    private val habits: HabitLocalDataSource,
    private val today: () -> LocalDate = LocalDate::now
) : ViewModel() {
    private val habitId = route.habitId

    private val _state = MutableStateFlow(HabitEditorState(isNewHabit = habitId == null, isLoaded = habitId == null))
    val state = _state.asStateFlow()

    private val _events = Channel<HabitEditorEvent>()
    val events = _events.receiveAsFlow()

    init {
        if (!restoreForm() && habitId != null) loadHabit(habitId)
    }

    fun onAction(action: HabitEditorAction) {
        when (action) {
            HabitEditorAction.OnBackClick, HabitEditorAction.OnDiscardClick -> close()

            HabitEditorAction.OnIconPickerToggle -> _state.update { it.copy(isIconPickerOpen = !it.isIconPickerOpen) }

            is HabitEditorAction.OnIconSelect -> updateForm { it.copy(icon = action.icon) }

            is HabitEditorAction.OnNameChange -> updateForm {
                it.copy(name = action.name.limitLength(), isNameMissing = false)
            }

            is HabitEditorAction.OnDayToggle -> updateForm {
                it.copy(
                    days = if (action.day in it.days) it.days - action.day else it.days + action.day,
                    areDaysMissing = false
                )
            }

            HabitEditorAction.OnSaveClick -> save()

            HabitEditorAction.OnDeleteClick -> _state.update { it.copy(isDeleteDialogOpen = true) }

            HabitEditorAction.OnDeleteDismiss -> _state.update { it.copy(isDeleteDialogOpen = false) }

            HabitEditorAction.OnDeleteConfirm -> delete()
        }
    }

    private fun loadHabit(id: Long) {
        viewModelScope.launch {
            habits.getHabit(id)
                .onSuccess { habit ->
                    updateForm { it.copy(isLoaded = true, icon = habit.icon, name = habit.name, days = habit.days) }
                }
                .onFailure { _events.send(HabitEditorEvent.ShowMessage(it.toUiText())) }
        }
    }

    private fun save() {
        val form = _state.updateAndGet {
            it.copy(isNameMissing = it.name.isBlank(), areDaysMissing = it.days.isEmpty())
        }
        if (form.isNameMissing || form.areDaysMissing) return
        closeAfter {
            val name = form.name.trim()
            if (habitId == null) {
                habits.insertHabit(Habit(name = name, icon = form.icon, days = form.days, createdOn = today())).map { }
            } else {
                when (val stored = habits.getHabit(habitId)) {
                    is Result.Error -> stored

                    is Result.Success ->
                        habits.updateHabit(stored.data.copy(name = name, icon = form.icon, days = form.days))
                }
            }
        }
    }

    private fun delete() {
        _state.update { it.copy(isDeleteDialogOpen = false) }
        if (habitId != null) closeAfter { habits.deleteHabit(habitId) }
    }

    /** Runs [change] once, then closes the screen, or stays open with a message if it failed. */
    private fun closeAfter(change: suspend () -> EmptyResult<DataError.Local>) {
        if (_state.value.isBusy) return
        _state.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            change()
                .onSuccess { _events.send(HabitEditorEvent.Close) }
                .onFailure { error ->
                    _state.update { it.copy(isBusy = false) }
                    _events.send(HabitEditorEvent.ShowMessage(error.toUiText()))
                }
        }
    }

    private fun close() {
        viewModelScope.launch { _events.send(HabitEditorEvent.Close) }
    }

    /** Changes what the user can edit and keeps it in case Android stops the app in the background. */
    private fun updateForm(change: (HabitEditorState) -> HabitEditorState) {
        val form = _state.updateAndGet(change)
        savedStateHandle[KEY_ICON] = form.icon.id
        savedStateHandle[KEY_NAME] = form.name
        savedStateHandle[KEY_DAYS] = form.days.map { it.value }.toIntArray()
    }

    private fun restoreForm(): Boolean {
        val icon = HabitIcon.entries.find { it.id == savedStateHandle.get<String>(KEY_ICON) }
        val name = savedStateHandle.get<String>(KEY_NAME)
        val days = savedStateHandle.get<IntArray>(KEY_DAYS)
        if (icon == null || name == null || days == null) return false
        _state.update {
            it.copy(isLoaded = true, icon = icon, name = name, days = days.map(DayOfWeek::of).toSet())
        }
        return true
    }

    /** Also drops half an emoji left at the end by the cut. */
    private fun String.limitLength(): String = take(MAX_NAME_LENGTH).dropLastWhile { it.isHighSurrogate() }

    private companion object {
        const val MAX_NAME_LENGTH = 50
        const val KEY_ICON = "icon"
        const val KEY_NAME = "name"
        const val KEY_DAYS = "days"
    }
}
