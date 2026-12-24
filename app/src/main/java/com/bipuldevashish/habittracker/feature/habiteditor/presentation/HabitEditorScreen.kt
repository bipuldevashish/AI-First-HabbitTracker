package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.BackTopBar
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme

/** Placeholder: the form comes with the habit editor feature. */
@Composable
fun HabitEditorScreen(isNewHabit: Boolean, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    val title = if (isNewHabit) R.string.habit_editor_title_new else R.string.habit_editor_title_edit
    Scaffold(
        modifier = modifier,
        topBar = { BackTopBar(title = stringResource(title), onBackClick = onBackClick) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding))
    }
}

@Preview
@Composable
private fun HabitEditorScreenPreview() {
    HabitTrackerTheme {
        HabitEditorScreen(isNewHabit = true, onBackClick = {})
    }
}
