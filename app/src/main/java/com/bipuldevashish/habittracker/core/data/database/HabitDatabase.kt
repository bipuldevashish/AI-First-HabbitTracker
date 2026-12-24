package com.bipuldevashish.habittracker.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [HabitEntity::class, CompletionEntity::class], version = 1)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
}
