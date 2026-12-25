package com.bipuldevashish.habittracker.core.data.di

import androidx.room.Room
import com.bipuldevashish.habittracker.core.data.BroadcastCurrentDateSource
import com.bipuldevashish.habittracker.core.data.RoomHabitDataSource
import com.bipuldevashish.habittracker.core.data.database.HabitDatabase
import com.bipuldevashish.habittracker.core.domain.CurrentDateSource
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    single { Room.databaseBuilder(androidContext(), HabitDatabase::class.java, "habits.db").build() }
    single { get<HabitDatabase>().habitDao() }
    singleOf(::RoomHabitDataSource) { bind<HabitLocalDataSource>() }
    single<CurrentDateSource> { BroadcastCurrentDateSource(androidContext()) }
}
