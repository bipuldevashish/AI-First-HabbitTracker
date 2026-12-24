package com.bipuldevashish.habittracker.core.presentation

import android.content.res.Resources
import androidx.annotation.StringRes

/** Text chosen by a ViewModel and turned into a string by the UI. */
sealed interface UiText {
    data class StringResource(@param:StringRes val id: Int) : UiText

    fun asString(resources: Resources): String = when (this) {
        is StringResource -> resources.getString(id)
    }
}
