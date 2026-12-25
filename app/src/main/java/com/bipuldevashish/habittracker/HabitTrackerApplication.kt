package com.bipuldevashish.habittracker

import android.app.Application
import com.bipuldevashish.habittracker.core.data.di.coreDataModule
import com.bipuldevashish.habittracker.feature.habiteditor.presentation.di.habitEditorPresentationModule
import com.bipuldevashish.habittracker.feature.stats.presentation.di.statsPresentationModule
import com.bipuldevashish.habittracker.feature.today.presentation.di.todayPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class HabitTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@HabitTrackerApplication)
            modules(coreDataModule, habitEditorPresentationModule, todayPresentationModule, statsPresentationModule)
        }
    }
}
