package com.bipuldevashish.habittracker.feature.stats.presentation

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.component.dashedBorder
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

private val CompletionLevel.color: Color
    get() = when (this) {
        CompletionLevel.NONE -> HabitColors.SurfaceElevated
        CompletionLevel.LOW -> HabitColors.Primary.copy(alpha = 0.3f)
        CompletionLevel.MEDIUM -> HabitColors.Primary.copy(alpha = 0.6f)
        CompletionLevel.HIGH -> HabitColors.Primary.copy(alpha = 0.85f)
        CompletionLevel.FULL -> HabitColors.Primary
    }

@Composable
internal fun ActivityHeatmap(weeks: List<List<HeatmapDayUi>>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HabitColors.Surface, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Column(
            // Cells are 32dp at this width. They shrink on narrow phones but never grow.
            modifier = Modifier.widthIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DayLabels()
            weeks.forEachIndexed { index, days -> WeekRow(number = index + 1, days = days) }
        }
        Legend(modifier = Modifier.align(Alignment.End))
    }
}

@Composable
private fun DayLabels() {
    val locale = LocalConfiguration.current.locales[0]
    // Screen readers get the full date from each cell instead.
    Row(
        modifier = Modifier
            .padding(start = 32.dp)
            .clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DayOfWeek.entries.forEach { day ->
            SmallLabel(text = day.getDisplayName(TextStyle.NARROW, locale), modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WeekRow(number: Int, days: List<HeatmapDayUi>) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        SmallLabel(
            text = stringResource(R.string.stats_week_label, number),
            modifier = Modifier.width(28.dp)
        )
        days.forEach { day -> DayCell(day = day, modifier = Modifier.weight(1f)) }
    }
}

@Composable
private fun DayCell(day: HeatmapDayUi, modifier: Modifier = Modifier) {
    val cell = modifier.aspectRatio(1f)
    val shape = RoundedCornerShape(6.dp)
    if (day.isFuture) {
        Box(modifier = cell.dashedBorder(width = 1.dp, color = HabitColors.Border, radius = 6.dp, dash = 3.dp))
        return
    }
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMMd"), locale)
    }
    val description = stringResource(
        R.string.stats_day_description,
        day.date.format(formatter),
        day.progress.completed,
        day.progress.scheduled
    )
    Box(
        modifier = cell
            .background(day.level.color, shape)
            .then(if (day.isToday) Modifier.border(2.dp, HabitColors.Secondary, shape) else Modifier)
            .semantics { contentDescription = description }
    )
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .padding(top = 10.dp)
            .clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SmallLabel(stringResource(R.string.stats_legend_less))
        CompletionLevel.entries.forEach { level ->
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(level.color, RoundedCornerShape(3.dp))
            )
        }
        SmallLabel(stringResource(R.string.stats_legend_more))
    }
}

@Composable
private fun SmallLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = HabitColors.TextTertiary,
        textAlign = TextAlign.Center,
        style = HabitTextStyles.Body.copy(fontSize = 9.sp)
    )
}
