package com.bipuldevashish.habittracker

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class HabitTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@HabitTrackerApplication)
            // Each feature layer adds its Koin module here once it has something to provide.
        }
    }
}
