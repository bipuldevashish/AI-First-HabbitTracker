package com.bipuldevashish.habittracker.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme

/** Top bar of the screens opened from Today: a back button and a title. */
@Composable
fun BackTopBar(title: String, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HabitIconButton(
            icon = R.drawable.ic_back,
            contentDescription = stringResource(R.string.navigate_back),
            onClick = onBackClick
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            color = HabitColors.TextPrimary,
            style = HabitTextStyles.Heading
        )
    }
}

@Preview
@Composable
private fun BackTopBarPreview() {
    HabitTrackerTheme {
        BackTopBar(title = "Statistics", onBackClick = {})
    }
}
