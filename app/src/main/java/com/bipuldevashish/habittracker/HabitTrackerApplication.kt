package com.bipuldevashish.habittracker

import android.app.Application
import com.bipuldevashish.habittracker.core.data.di.coreDataModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class HabitTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@HabitTrackerApplication)
            modules(coreDataModule)
        }
    }
}
