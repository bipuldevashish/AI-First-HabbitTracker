package com.bipuldevashish.habittracker.feature.stats.presentation

import androidx.compose.runtime.Stable
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import java.time.LocalDate

/**
 * @property isLoaded False until the habits have been read.
 * @property weeks The last four weeks, oldest first, each from Monday to Sunday.
 */
@Stable
data class StatsState(
    val isLoaded: Boolean = false,
    val weekPercent: Int = 0,
    val bestStreak: Int = 0,
    val weeks: List<List<HeatmapDayUi>> = emptyList(),
    val habits: List<HabitStreakUi> = emptyList()
)

data class HeatmapDayUi(
    val date: LocalDate,
    val progress: Progress,
    val level: CompletionLevel,
    val isToday: Boolean,
    val isFuture: Boolean
)

/** How much of a day was completed, for the heatmap colors. */
enum class CompletionLevel { NONE, LOW, MEDIUM, HIGH, FULL }

data class HabitStreakUi(
    val id: Long,
    val name: String,
    val icon: HabitIcon,
    val currentStreak: Int,
    val bestStreak: Int
)
