package com.bipuldevashish.habittracker.feature.today.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.icon.drawableRes
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles

@Composable
internal fun HabitCard(
    habit: TodayHabitUi,
    onClick: () -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(HabitColors.Surface)
            .clickable(onClickLabel = stringResource(R.string.habit_editor_title_edit), onClick = onClick)
            // The checkbox's touch area is 9dp wider than its circle on every side.
            .padding(start = 14.dp, top = 11.dp, end = 5.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(HabitColors.SurfaceElevated, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(habit.icon.drawableRes),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = HabitColors.Secondary
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = habit.name,
                color = HabitColors.TextPrimary,
                style = HabitTextStyles.Title.copy(fontSize = 14.sp)
            )
            StreakLabel(streak = habit.streak)
        }
        CompletionCheckbox(
            habitName = habit.name,
            isCompleted = habit.isCompleted,
            onCompletedChange = onCompletedChange
        )
    }
}

@Composable
private fun StreakLabel(streak: Int) {
    val style = HabitTextStyles.Caption.copy(letterSpacing = 0.sp)
    if (streak == 0) {
        Text(text = stringResource(R.string.today_no_streak), color = HabitColors.TextTertiary, style = style)
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = HabitColors.Streak
            )
            Text(
                text = pluralStringResource(R.plurals.today_streak, streak, streak),
                color = HabitColors.Streak,
                style = style
            )
        }
    }
}

@Composable
private fun CompletionCheckbox(habitName: String, isCompleted: Boolean, onCompletedChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .toggleable(value = isCompleted, role = Role.Checkbox, onValueChange = onCompletedChange)
            .semantics { contentDescription = habitName },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .then(
                    if (isCompleted) {
                        Modifier.background(HabitColors.Success, CircleShape)
                    } else {
                        Modifier.border(2.dp, HabitColors.Border, CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isCompleted) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = HabitColors.Background
                )
            }
        }
    }
}
