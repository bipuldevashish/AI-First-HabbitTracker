package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.icon.drawableRes
import com.bipuldevashish.habittracker.core.designsystem.icon.labelRes
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitColors
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTextStyles
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek
import java.time.format.TextStyle

private const val ICONS_PER_ROW = 5

@Composable
internal fun SelectedIcon(icon: HabitIcon, isDashed: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(end = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val shape = RoundedCornerShape(20.dp)
        val border = if (isDashed) {
            Modifier.dashedBorder(width = 2.dp, color = HabitColors.Primary, radius = 20.dp)
        } else {
            Modifier.border(width = 2.dp, color = HabitColors.Primary, shape = shape)
        }
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(HabitColors.Surface, shape)
                .then(border),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon.drawableRes),
                contentDescription = stringResource(icon.labelRes),
                modifier = Modifier.size(28.dp),
                tint = HabitColors.Primary
            )
        }
        Text(
            text = stringResource(R.string.habit_editor_change_icon),
            color = HabitColors.Primary,
            style = HabitTextStyles.Caption.copy(letterSpacing = 0.sp)
        )
    }
}

@Composable
internal fun IconPicker(selected: HabitIcon, onSelect: (HabitIcon) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HabitColors.Surface, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionLabel(stringResource(R.string.habit_editor_choose_icon))
        HabitIcon.entries.chunked(ICONS_PER_ROW).forEach { icons ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                icons.forEach { icon ->
                    IconOption(
                        icon = icon,
                        isSelected = icon == selected,
                        onClick = { onSelect(icon) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun IconOption(icon: HabitIcon, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(if (isSelected) HabitColors.Primary else HabitColors.SurfaceElevated)
            .border(2.dp, if (isSelected) HabitColors.PrimaryLight else Color.Transparent, shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon.drawableRes),
            contentDescription = stringResource(icon.labelRes),
            modifier = Modifier.size(22.dp),
            tint = if (isSelected) HabitColors.TextPrimary else HabitColors.Secondary
        )
    }
}

@Composable
internal fun NameField(name: String, isMissing: Boolean, onNameChange: (String) -> Unit) {
    val label = stringResource(R.string.habit_editor_name)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionLabel(label)
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            textStyle = HabitTextStyles.Body.copy(fontSize = 15.sp),
            supportingText = if (isMissing) {
                { Text(stringResource(R.string.habit_editor_name_missing)) }
            } else {
                null
            },
            isError = isMissing,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HabitColors.Surface,
                unfocusedContainerColor = HabitColors.Surface,
                errorContainerColor = HabitColors.Surface
            )
        )
    }
}

@Composable
internal fun DayPicker(selected: Set<DayOfWeek>, isMissing: Boolean, onToggle: (DayOfWeek) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(stringResource(R.string.habit_editor_repeat_on))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DayOfWeek.entries.forEach { day ->
                DayOption(
                    day = day,
                    isSelected = day in selected,
                    onToggle = { onToggle(day) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (isMissing) {
            Text(
                text = stringResource(R.string.habit_editor_days_missing),
                modifier = Modifier.padding(start = 16.dp),
                color = HabitColors.Destructive,
                style = HabitTextStyles.Body
            )
        }
    }
}

@Composable
private fun DayOption(day: DayOfWeek, isSelected: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    val locale = LocalConfiguration.current.locales[0]
    val fullName = day.getDisplayName(TextStyle.FULL, locale)
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(if (isSelected) HabitColors.SurfaceBright else HabitColors.Surface)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) HabitColors.Primary else HabitColors.Border,
                shape = shape
            )
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = fullName },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.getDisplayName(TextStyle.NARROW, locale),
            // Screen readers get the full name instead.
            modifier = Modifier.clearAndSetSemantics { },
            color = if (isSelected) HabitColors.Secondary else HabitColors.TextTertiary,
            style = HabitTextStyles.Body.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text.uppercase(), color = HabitColors.TextTertiary, style = HabitTextStyles.Caption)
}

private fun Modifier.dashedBorder(width: Dp, color: Color, radius: Dp): Modifier = drawBehind {
    val stroke = width.toPx()
    val dash = 6.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx() - stroke / 2),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)))
    )
}
