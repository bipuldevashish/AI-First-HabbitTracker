package com.bipuldevashish.habittracker.feature.today.presentation.di

import com.bipuldevashish.habittracker.feature.today.presentation.TodayViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val todayPresentationModule = module {
    viewModelOf(::TodayViewModel)
}
