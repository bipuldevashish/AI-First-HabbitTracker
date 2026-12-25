package com.bipuldevashish.habittracker.feature.today.presentation

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.HabitIconButton
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import com.bipuldevashish.habittracker.core.presentation.ObserveAsEvents
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun TodayRoot(
    onNavigateToStats: () -> Unit,
    onNavigateToEditor: (habitId: Long?) -> Unit,
    viewModel: TodayViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            TodayEvent.NavigateToStats -> onNavigateToStats()

            is TodayEvent.NavigateToEditor -> onNavigateToEditor(event.habitId)

            is TodayEvent.ShowMessage -> scope.launch {
                snackbarHostState.showSnackbar(event.message.asString(resources))
            }
        }
    }
    TodayScreen(state = state, onAction = viewModel::onAction, snackbarHostState = snackbarHostState)
}

@Composable
fun TodayScreen(
    state: TodayState,
    onAction: (TodayAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        modifier = modifier,
        topBar = { TodayTopBar(date = state.date, onStatsClick = { onAction(TodayAction.OnStatsClick) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { AddHabitButton(onClick = { onAction(TodayAction.OnAddHabitClick) }) }
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
        when {
            state.date == null -> Unit

            state.habits.isNotEmpty() -> Column(modifier = contentModifier) {
                DailyProgress(progress = state.progress)
                HabitList(habits = state.habits, onAction = onAction)
            }

            state.hasAnyHabits -> EmptyMessage(
                title = stringResource(R.string.today_nothing_scheduled_title),
                message = stringResource(R.string.today_nothing_scheduled_message),
                modifier = contentModifier
            )

            else -> EmptyMessage(
                title = stringResource(R.string.today_no_habits_title),
                message = stringResource(R.string.today_no_habits_message),
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun TodayTopBar(date: LocalDate?, onStatsClick: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEMMMMd"), locale)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, top = 20.dp, end = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = date?.format(formatter).orEmpty(),
                color = HabitColors.TextTertiary,
                style = HabitTextStyles.Body.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)
            )
            Text(
                text = stringResource(R.string.today_title),
                modifier = Modifier.semantics { heading() },
                color = HabitColors.TextPrimary,
                style = HabitTextStyles.Display
            )
        }
        HabitIconButton(
            icon = R.drawable.ic_stats,
            contentDescription = stringResource(R.string.today_open_stats),
            onClick = onStatsClick,
            size = 44.dp,
            tint = HabitColors.Secondary
        )
    }
}

@Composable
private fun AddHabitButton(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        containerColor = HabitColors.Primary,
        contentColor = HabitColors.TextPrimary
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_add),
            contentDescription = stringResource(R.string.today_add_habit)
        )
    }
}

@Composable
private fun DailyProgress(progress: Progress) {
    Column(
        modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val style = HabitTextStyles.Body.copy(fontSize = 12.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = stringResource(R.string.today_progress),
                color = HabitColors.TextTertiary,
                style = style
            )
            Text(
                text = stringResource(R.string.today_progress_fraction, progress.completed, progress.scheduled),
                color = HabitColors.Secondary,
                style = style.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        LinearProgressIndicator(
            progress = { progress.ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = HabitColors.Primary,
            trackColor = HabitColors.Surface,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun HabitList(habits: List<TodayHabitUi>, onAction: (TodayAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // The bottom space lets the last card scroll clear of the add button.
        contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = habits, key = { it.id }) { habit ->
            HabitCard(
                habit = habit,
                onClick = { onAction(TodayAction.OnHabitClick(habit.id)) },
                onCompletedChange = { onAction(TodayAction.OnCompletedChange(habit.id, it)) }
            )
        }
    }
}

@Composable
private fun EmptyMessage(title: String, message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = title,
            color = HabitColors.TextSecondary,
            textAlign = TextAlign.Center,
            style = HabitTextStyles.Title
        )
        Text(
            text = message,
            color = HabitColors.TextTertiary,
            textAlign = TextAlign.Center,
            style = HabitTextStyles.Body.copy(fontSize = 13.sp)
        )
    }
}

@Preview
@Composable
private fun TodayScreenPreview() {
    HabitTrackerTheme {
        TodayScreen(
            state = TodayState(
                date = LocalDate.parse("2026-04-06"),
                habits = listOf(
                    TodayHabitUi(id = 1, name = "Morning Run", icon = HabitIcon.RUN, streak = 12, isCompleted = true),
                    TodayHabitUi(id = 2, name = "Drink Water", icon = HabitIcon.WATER, streak = 3, isCompleted = false),
                    TodayHabitUi(id = 3, name = "Meditate", icon = HabitIcon.MEDITATE, streak = 0, isCompleted = false)
                ),
                progress = Progress(completed = 1, scheduled = 3),
                hasAnyHabits = true
            ),
            onAction = {}
        )
    }
}

@Preview
@Composable
private fun NoHabitsPreview() {
    HabitTrackerTheme {
        TodayScreen(state = TodayState(date = LocalDate.parse("2026-04-06")), onAction = {})
    }
}
