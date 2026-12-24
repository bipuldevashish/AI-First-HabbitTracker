package com.bipuldevashish.habittracker.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bipuldevashish.habittracker.R

private val Inter = variableFontFamily(
    R.font.inter_variable,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold
)

private val Manrope = variableFontFamily(R.font.manrope_variable, FontWeight.ExtraBold)

@OptIn(ExperimentalTextApi::class)
private fun variableFontFamily(resId: Int, vararg weights: FontWeight) = FontFamily(
    weights.map { weight ->
        Font(
            resId = resId,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }
)

/** The design system's text styles. Color is left out because it depends on where a style is used. */
object HabitTextStyles {
    val Display = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
    val StatNumber = Display
    val Heading = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
    val Title = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    val Body = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 14.sp)

    /** Section labels. Callers uppercase the text. */
    val Caption = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.sp
    )
    val Button = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp)
}

/** Gives Material components the design system's fonts. */
internal val HabitTypography = Typography(
    headlineLarge = HabitTextStyles.Display,
    headlineMedium = HabitTextStyles.Heading,
    headlineSmall = HabitTextStyles.Heading,
    titleLarge = HabitTextStyles.Heading,
    titleMedium = HabitTextStyles.Title,
    bodyLarge = HabitTextStyles.Body,
    bodyMedium = HabitTextStyles.Body,
    bodySmall = HabitTextStyles.Body.copy(fontSize = 12.sp),
    labelLarge = HabitTextStyles.Button,
    labelSmall = HabitTextStyles.Caption
)
