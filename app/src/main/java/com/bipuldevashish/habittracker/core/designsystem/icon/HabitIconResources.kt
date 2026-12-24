package com.bipuldevashish.habittracker.core.designsystem.icon

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon

@get:DrawableRes
val HabitIcon.drawableRes: Int
    get() = when (this) {
        HabitIcon.RUN -> R.drawable.ic_habit_run
        HabitIcon.READ -> R.drawable.ic_habit_read
        HabitIcon.WATER -> R.drawable.ic_habit_water
        HabitIcon.MEDITATE -> R.drawable.ic_habit_meditate
        HabitIcon.SLEEP -> R.drawable.ic_habit_sleep
        HabitIcon.CODE -> R.drawable.ic_habit_code
        HabitIcon.MUSIC -> R.drawable.ic_habit_music
        HabitIcon.COOK -> R.drawable.ic_habit_cook
        HabitIcon.JOURNAL -> R.drawable.ic_habit_journal
        HabitIcon.GYM -> R.drawable.ic_habit_gym
        HabitIcon.YOGA -> R.drawable.ic_habit_yoga
        HabitIcon.WALK -> R.drawable.ic_habit_walk
        HabitIcon.CYCLE -> R.drawable.ic_habit_cycle
        HabitIcon.STUDY -> R.drawable.ic_habit_study
        HabitIcon.NO_PHONE -> R.drawable.ic_habit_no_phone
        HabitIcon.VITAMINS -> R.drawable.ic_habit_vitamins
        HabitIcon.LANGUAGE -> R.drawable.ic_habit_language
        HabitIcon.GRATITUDE -> R.drawable.ic_habit_gratitude
        HabitIcon.HEALTH -> R.drawable.ic_habit_health
        HabitIcon.ORGANIZE -> R.drawable.ic_habit_organize
    }

@get:StringRes
val HabitIcon.labelRes: Int
    get() = when (this) {
        HabitIcon.RUN -> R.string.habit_icon_run
        HabitIcon.READ -> R.string.habit_icon_read
        HabitIcon.WATER -> R.string.habit_icon_water
        HabitIcon.MEDITATE -> R.string.habit_icon_meditate
        HabitIcon.SLEEP -> R.string.habit_icon_sleep
        HabitIcon.CODE -> R.string.habit_icon_code
        HabitIcon.MUSIC -> R.string.habit_icon_music
        HabitIcon.COOK -> R.string.habit_icon_cook
        HabitIcon.JOURNAL -> R.string.habit_icon_journal
        HabitIcon.GYM -> R.string.habit_icon_gym
        HabitIcon.YOGA -> R.string.habit_icon_yoga
        HabitIcon.WALK -> R.string.habit_icon_walk
        HabitIcon.CYCLE -> R.string.habit_icon_cycle
        HabitIcon.STUDY -> R.string.habit_icon_study
        HabitIcon.NO_PHONE -> R.string.habit_icon_no_phone
        HabitIcon.VITAMINS -> R.string.habit_icon_vitamins
        HabitIcon.LANGUAGE -> R.string.habit_icon_language
        HabitIcon.GRATITUDE -> R.string.habit_icon_gratitude
        HabitIcon.HEALTH -> R.string.habit_icon_health
        HabitIcon.ORGANIZE -> R.string.habit_icon_organize
    }
