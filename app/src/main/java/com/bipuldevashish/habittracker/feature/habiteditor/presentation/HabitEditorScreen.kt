package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.BackTopBar
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.presentation.ObserveAsEvents
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun HabitEditorRoot(
    route: HabitEditorRoute,
    onClose: () -> Unit,
    viewModel: HabitEditorViewModel = koinViewModel { parametersOf(route) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            HabitEditorEvent.Close -> onClose()

            is HabitEditorEvent.ShowMessage -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(resources))
            }
        }
    }
    HabitEditorScreen(state = state, onAction = viewModel::onAction, snackbarHostState = snackbarHostState)
}

@Composable
fun HabitEditorScreen(
    state: HabitEditorState,
    onAction: (HabitEditorAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val title = if (state.isNewHabit) R.string.habit_editor_title_new else R.string.habit_editor_title_edit
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(title = stringResource(title), onBackClick = { onAction(HabitEditorAction.OnBackClick) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (state.isLoaded) {
                HabitEditorForm(state = state, onAction = onAction)
            }
        }
    }
    if (state.isDeleteDialogOpen) {
        DeleteHabitDialog(onAction = onAction)
    }
}

@Composable
private fun HabitEditorForm(state: HabitEditorState, onAction: (HabitEditorAction) -> Unit) {
    Column(
        // The maximum width keeps the icon grid usable in landscape and on tablets.
        modifier = Modifier
            .widthIn(max = 480.dp)
            .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SelectedIcon(
            icon = state.icon,
            isDashed = state.isNewHabit,
            onClick = { onAction(HabitEditorAction.OnIconPickerToggle) }
        )
        if (state.isIconPickerOpen) {
            IconPicker(selected = state.icon, onSelect = { onAction(HabitEditorAction.OnIconSelect(it)) })
        }
        NameField(
            name = state.name,
            isMissing = state.isNameMissing,
            onNameChange = { onAction(HabitEditorAction.OnNameChange(it)) }
        )
        DayPicker(
            selected = state.days,
            isMissing = state.areDaysMissing,
            onToggle = { onAction(HabitEditorAction.OnDayToggle(it)) }
        )
        EditorButtons(isNewHabit = state.isNewHabit, isEnabled = !state.isBusy, onAction = onAction)
    }
}

@Composable
private fun EditorButtons(isNewHabit: Boolean, isEnabled: Boolean, onAction: (HabitEditorAction) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(
            onClick = { onAction(HabitEditorAction.OnSaveClick) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            enabled = isEnabled,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = stringResource(
                    if (isNewHabit) R.string.habit_editor_save_new else R.string.habit_editor_save_edit
                ),
                style = HabitTextStyles.Button
            )
        }
        TextButton(
            onClick = {
                onAction(if (isNewHabit) HabitEditorAction.OnDiscardClick else HabitEditorAction.OnDeleteClick)
            },
            enabled = isEnabled
        ) {
            Text(
                text = stringResource(if (isNewHabit) R.string.habit_editor_discard else R.string.habit_editor_delete),
                color = HabitColors.Destructive,
                style = HabitTextStyles.Body.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
private fun DeleteHabitDialog(onAction: (HabitEditorAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(HabitEditorAction.OnDeleteDismiss) },
        title = { Text(stringResource(R.string.habit_editor_delete_title)) },
        text = { Text(stringResource(R.string.habit_editor_delete_message)) },
        confirmButton = {
            TextButton(onClick = { onAction(HabitEditorAction.OnDeleteConfirm) }) {
                Text(stringResource(R.string.habit_editor_delete_confirm), color = HabitColors.Destructive)
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(HabitEditorAction.OnDeleteDismiss) }) {
                Text(stringResource(R.string.habit_editor_delete_cancel), color = HabitColors.TextSecondary)
            }
        }
    )
}

@Preview
@Composable
private fun NewHabitPreview() {
    HabitTrackerTheme {
        HabitEditorScreen(state = HabitEditorState(name = "Morning Run"), onAction = {})
    }
}

@Preview
@Composable
private fun EditHabitPreview() {
    HabitTrackerTheme {
        HabitEditorScreen(
            state = HabitEditorState(isNewHabit = false, icon = HabitIcon.WATER, name = "Drink Water"),
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun InvalidHabitPreview() {
    HabitTrackerTheme {
        HabitEditorScreen(
            state = HabitEditorState(days = emptySet(), isNameMissing = true, areDaysMissing = true),
            onAction = {}
        )
    }
}
