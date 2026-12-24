package com.bipuldevashish.habittracker.feature.today.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.HabitIconButton
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme

/** Placeholder: only the navigation works. The date, progress and habit list come with the Today feature. */
@Composable
fun TodayScreen(onStatsClick: () -> Unit, onAddHabitClick: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { TodayTopBar(onStatsClick = onStatsClick) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHabitClick,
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
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding))
    }
}

@Composable
private fun TodayTopBar(onStatsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, top = 20.dp, end = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.today_title),
            modifier = Modifier.semantics { heading() },
            color = HabitColors.TextPrimary,
            style = HabitTextStyles.Display
        )
        HabitIconButton(
            icon = R.drawable.ic_stats,
            contentDescription = stringResource(R.string.today_open_stats),
            onClick = onStatsClick,
            size = 44.dp,
            tint = HabitColors.Secondary
        )
    }
}

@Preview
@Composable
private fun TodayScreenPreview() {
    HabitTrackerTheme {
        TodayScreen(onStatsClick = {}, onAddHabitClick = {})
    }
}
