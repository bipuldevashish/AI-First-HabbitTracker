package com.bipuldevashish.habittracker.feature.habiteditor.presentation.di

import com.bipuldevashish.habittracker.feature.habiteditor.presentation.HabitEditorViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val habitEditorPresentationModule = module {
    // The route comes from the screen; the date function keeps its default.
    viewModel { parameters -> HabitEditorViewModel(parameters.get(), get(), get()) }
}
