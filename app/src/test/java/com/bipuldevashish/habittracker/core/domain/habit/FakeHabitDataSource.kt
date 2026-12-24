package com.bipuldevashish.habittracker.core.domain.habit

import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.EmptyResult
import com.bipuldevashish.habittracker.core.domain.Result
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Keeps habits in memory. Every call fails with [error] while it is set. */
class FakeHabitDataSource(vararg habits: Habit) : HabitLocalDataSource {
    private val histories = MutableStateFlow(habits.map { HabitHistory(it, emptySet()) })
    var error: DataError.Local? = null

    val habits: List<Habit> get() = histories.value.map { it.habit }

    override fun observeHabits(): Flow<List<HabitHistory>> = histories

    override suspend fun getHabit(id: Long): Result<Habit, DataError.Local> = unlessFailing {
        habits.find { it.id == id }?.let { Result.Success(it) } ?: Result.Error(DataError.Local.NOT_FOUND)
    }

    override suspend fun insertHabit(habit: Habit): Result<Long, DataError.Local> = unlessFailing {
        val id = (habits.maxOfOrNull { it.id } ?: 0) + 1
        histories.update { it + HabitHistory(habit.copy(id = id), emptySet()) }
        Result.Success(id)
    }

    override suspend fun updateHabit(habit: Habit): EmptyResult<DataError.Local> = unlessFailing {
        change(habit.id) { it.copy(habit = habit) }
    }

    override suspend fun deleteHabit(id: Long): EmptyResult<DataError.Local> = unlessFailing {
        histories.update { list -> list.filterNot { it.habit.id == id } }
        Result.Success(Unit)
    }

    override suspend fun setCompleted(
        habitId: Long,
        date: LocalDate,
        completed: Boolean
    ): EmptyResult<DataError.Local> = unlessFailing {
        change(habitId) {
            it.copy(completedDates = if (completed) it.completedDates + date else it.completedDates - date)
        }
    }

    private fun change(id: Long, change: (HabitHistory) -> HabitHistory): EmptyResult<DataError.Local> {
        if (habits.none { it.id == id }) return Result.Error(DataError.Local.NOT_FOUND)
        histories.update { list -> list.map { if (it.habit.id == id) change(it) else it } }
        return Result.Success(Unit)
    }

    private inline fun <T> unlessFailing(call: () -> Result<T, DataError.Local>): Result<T, DataError.Local> =
        error?.let { Result.Error(it) } ?: call()
}
