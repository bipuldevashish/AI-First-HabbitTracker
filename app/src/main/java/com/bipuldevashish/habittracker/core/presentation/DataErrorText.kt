package com.bipuldevashish.habittracker.core.presentation

import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.DataError

fun DataError.toUiText(): UiText = UiText.StringResource(
    when (this) {
        DataError.Local.DISK_FULL -> R.string.error_disk_full
        DataError.Local.NOT_FOUND -> R.string.error_habit_not_found
        DataError.Local.UNKNOWN -> R.string.error_unknown
    }
)
