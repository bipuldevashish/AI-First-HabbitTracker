package com.bipuldevashish.habittracker.core.data

import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import android.util.Log
import com.bipuldevashish.habittracker.core.data.database.CompletionEntity
import com.bipuldevashish.habittracker.core.data.database.HabitDao
import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.EmptyResult
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomHabitDataSource(private val dao: HabitDao) : HabitLocalDataSource {
    override fun observeHabits(): Flow<List<HabitHistory>> =
        dao.observeHabits().map { habits -> habits.map { it.toHabitHistory() } }

    override suspend fun getHabit(id: Long): Result<Habit, DataError.Local> = databaseCall {
        dao.getHabit(id)?.let { Result.Success(it.toHabit()) } ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun insertHabit(habit: Habit): Result<Long, DataError.Local> = databaseCall {
        Result.Success(dao.insertHabit(habit.toHabitEntity()))
    }

    override suspend fun updateHabit(habit: Habit): EmptyResult<DataError.Local> = databaseCall {
        val updated = dao.updateHabit(habit.toHabitEntity())
        if (updated == 0) Result.Error(DataError.Local.NOT_FOUND) else Result.Success(Unit)
    }

    override suspend fun deleteHabit(id: Long): EmptyResult<DataError.Local> = databaseCall {
        Result.Success(dao.deleteHabit(id))
    }

    override suspend fun setCompleted(
        habitId: Long,
        date: LocalDate,
        completed: Boolean
    ): EmptyResult<DataError.Local> = databaseCall {
        if (completed) {
            dao.insertCompletion(CompletionEntity(habitId, date.toEpochDay()))
        } else {
            dao.deleteCompletion(habitId, date.toEpochDay())
        }
        Result.Success(Unit)
    }

    private inline fun <T> databaseCall(call: () -> Result<T, DataError.Local>): Result<T, DataError.Local> = try {
        call()
    } catch (e: SQLiteException) {
        Log.e("RoomHabitDataSource", "Database call failed", e)
        Result.Error(if (e is SQLiteFullException) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN)
    }
}
