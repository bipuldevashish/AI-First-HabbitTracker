package com.bipuldevashish.habittracker.feature.stats.presentation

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

/** Placeholder: the summary, heatmap and streaks come with the Stats feature. */
@Composable
fun StatsScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { BackTopBar(title = stringResource(R.string.stats_title), onBackClick = onBackClick) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding))
    }
}

@Preview
@Composable
private fun StatsScreenPreview() {
    HabitTrackerTheme {
        StatsScreen(onBackClick = {})
    }
}
