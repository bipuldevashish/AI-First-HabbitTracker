package com.bipuldevashish.habittracker.feature.stats.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.BackTopBar
import com.bipuldevashish.habittracker.core.designsystem.icon.drawableRes
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import com.bipuldevashish.habittracker.core.presentation.ObserveAsEvents
import java.time.LocalDate
import org.koin.androidx.compose.koinViewModel

@Composable
fun StatsRoot(
    onNavigateBack: () -> Unit,
    onNavigateToEditor: (habitId: Long) -> Unit,
    viewModel: StatsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            StatsEvent.NavigateBack -> onNavigateBack()
            is StatsEvent.NavigateToEditor -> onNavigateToEditor(event.habitId)
        }
    }
    StatsScreen(state = state, onAction = viewModel::onAction)
}

@Composable
fun StatsScreen(state: StatsState, onAction: (StatsAction) -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                title = stringResource(R.string.stats_title),
                onBackClick = { onAction(StatsAction.OnBackClick) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (state.isLoaded) {
                StatsContent(state = state, onHabitClick = { onAction(StatsAction.OnHabitClick(it)) })
            }
        }
    }
}

@Composable
private fun StatsContent(state: StatsState, onHabitClick: (Long) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { SummaryCards(state) }
        item { SectionTitle(stringResource(R.string.stats_activity)) }
        item { ActivityHeatmap(weeks = state.weeks) }
        if (state.habits.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.stats_streaks)) }
        }
        items(items = state.habits, key = { it.id }) { habit ->
            HabitStreakRow(habit = habit, onClick = { onHabitClick(habit.id) })
        }
    }
}

@Composable
private fun SummaryCards(state: StatsState) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SummaryCard(
            label = stringResource(R.string.stats_this_week),
            value = stringResource(R.string.stats_percent, state.weekPercent),
            valueColor = HabitColors.Secondary,
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            label = stringResource(R.string.stats_best_streak),
            value = state.bestStreak.toString(),
            valueColor = HabitColors.Success,
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            label = stringResource(R.string.stats_active),
            value = state.habits.size.toString(),
            valueColor = HabitColors.Accent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(HabitColors.Surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 16.dp)
            // Read out together, as "Best streak, 12".
            .semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = HabitColors.TextTertiary,
            maxLines = 1,
            style = HabitTextStyles.Body.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium)
        )
        Text(text = value, color = valueColor, maxLines = 1, style = HabitTextStyles.StatNumber)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .padding(top = 12.dp)
            .semantics { heading() },
        color = HabitColors.TextPrimary,
        style = HabitTextStyles.Title.copy(fontSize = 14.sp)
    )
}

@Composable
private fun HabitStreakRow(habit: HabitStreakUi, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(HabitColors.Surface)
            .clickable(onClickLabel = stringResource(R.string.habit_editor_title_edit), onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(HabitColors.SurfaceElevated, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(habit.icon.drawableRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = HabitColors.Secondary
            )
        }
        Text(
            text = habit.name,
            modifier = Modifier.weight(1f),
            color = HabitColors.TextPrimary,
            style = HabitTextStyles.Title.copy(fontSize = 13.sp)
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = habit.currentStreak.toString(),
                color = HabitColors.Success,
                style = HabitTextStyles.Title.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = stringResource(R.string.stats_best, habit.bestStreak),
                color = HabitColors.TextTertiary,
                style = HabitTextStyles.Body.copy(fontSize = 10.sp)
            )
        }
    }
}

@Preview
@Composable
private fun StatsScreenPreview() {
    val firstDay = LocalDate.parse("2026-03-16")
    val today = LocalDate.parse("2026-04-10")
    val days = List(size = 28) { index ->
        val date = firstDay.plusDays(index.toLong())
        HeatmapDayUi(
            date = date,
            progress = Progress(completed = index % 5, scheduled = 4),
            level = CompletionLevel.entries[index % 5],
            isToday = date == today,
            isFuture = date > today
        )
    }
    HabitTrackerTheme {
        StatsScreen(
            state = StatsState(
                isLoaded = true,
                weekPercent = 87,
                bestStreak = 18,
                weeks = days.chunked(size = 7),
                habits = listOf(
                    HabitStreakUi(id = 1, "Morning Run", HabitIcon.RUN, currentStreak = 12, bestStreak = 18),
                    HabitStreakUi(id = 2, "Drink Water", HabitIcon.WATER, currentStreak = 3, bestStreak = 9)
                )
            ),
            onAction = {}
        )
    }
}
