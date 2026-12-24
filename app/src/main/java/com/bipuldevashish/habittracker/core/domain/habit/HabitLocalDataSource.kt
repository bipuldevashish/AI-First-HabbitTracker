package com.bipuldevashish.habittracker.core.domain.habit

import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.EmptyResult
import com.bipuldevashish.habittracker.core.domain.Result
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface HabitLocalDataSource {
    /** All habits, oldest first. Emits again after every change. */
    fun observeHabits(): Flow<List<HabitHistory>>

    suspend fun getHabit(id: Long): Result<Habit, DataError.Local>

    /** Returns the id of the new habit. */
    suspend fun insertHabit(habit: Habit): Result<Long, DataError.Local>

    suspend fun updateHabit(habit: Habit): EmptyResult<DataError.Local>

    /** Deletes the habit and all its completions. */
    suspend fun deleteHabit(id: Long): EmptyResult<DataError.Local>

    suspend fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean): EmptyResult<DataError.Local>
}
