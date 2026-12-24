package com.bipuldevashish.habittracker.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ColorScheme = darkColorScheme(
    primary = HabitColors.Primary,
    onPrimary = HabitColors.TextPrimary,
    secondary = HabitColors.Secondary,
    onSecondary = HabitColors.TextPrimary,
    tertiary = HabitColors.Accent,
    error = HabitColors.Destructive,
    background = HabitColors.Background,
    onBackground = HabitColors.TextPrimary,
    surface = HabitColors.Surface,
    onSurface = HabitColors.TextPrimary,
    surfaceVariant = HabitColors.SurfaceElevated,
    onSurfaceVariant = HabitColors.TextSecondary,
    surfaceBright = HabitColors.SurfaceBright,
    surfaceContainer = HabitColors.Surface,
    surfaceContainerHigh = HabitColors.SurfaceElevated,
    surfaceContainerHighest = HabitColors.SurfaceBright,
    outline = HabitColors.Border,
    outlineVariant = HabitColors.Border
)

@Composable
fun HabitTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, typography = HabitTypography, content = content)
}
