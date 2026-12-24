package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Edits the habit with [habitId], or creates a new one when it is null. */
@Serializable
data class HabitEditorRoute(val habitId: Long? = null) : NavKey
