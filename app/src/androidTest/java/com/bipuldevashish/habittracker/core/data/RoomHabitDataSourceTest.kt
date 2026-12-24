package com.bipuldevashish.habittracker.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bipuldevashish.habittracker.core.data.database.HabitDatabase
import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class RoomHabitDataSourceTest {
    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext<Context>(),
        HabitDatabase::class.java
    ).build()
    private val dataSource = RoomHabitDataSource(database.habitDao())
    private val today = LocalDate.of(2026, 4, 10)
    private val habit = Habit(name = "Read", icon = HabitIcon.READ, days = setOf(DayOfWeek.FRIDAY), createdOn = today)

    @After
    fun closeDatabase() = database.close()

    @Test
    fun savedHabitCanBeReadAndUpdated() = runBlocking {
        val saved = habit.copy(id = insert(habit))
        assertEquals(Result.Success(saved), dataSource.getHabit(saved.id))

        val renamed = saved.copy(name = "Read 30min")
        assertEquals(Result.Success(Unit), dataSource.updateHabit(renamed))
        assertEquals(Result.Success(renamed), dataSource.getHabit(saved.id))
    }

    @Test
    fun completingTwiceKeepsOneRecordAndUncompletingRemovesIt() = runBlocking {
        val id = insert(habit)
        repeat(2) { assertEquals(Result.Success(Unit), dataSource.setCompleted(id, today, completed = true)) }
        assertEquals(listOf(HabitHistory(habit.copy(id = id), setOf(today))), dataSource.observeHabits().first())

        dataSource.setCompleted(id, today, completed = false)
        assertEquals(listOf(HabitHistory(habit.copy(id = id), emptySet())), dataSource.observeHabits().first())
    }

    @Test
    fun updatingAHabitKeepsItsCompletions() = runBlocking {
        val id = insert(habit)
        dataSource.setCompleted(id, today, completed = true)
        dataSource.updateHabit(habit.copy(id = id, name = "Renamed"))
        assertEquals(setOf(today), dataSource.observeHabits().first().single().completedDates)
    }

    @Test
    fun deletingAHabitDeletesOnlyItsCompletions() = runBlocking {
        val deleted = insert(habit)
        val kept = insert(habit)
        listOf(deleted, kept).forEach { dataSource.setCompleted(it, today, completed = true) }

        assertEquals(Result.Success(Unit), dataSource.deleteHabit(deleted))

        assertEquals(listOf(HabitHistory(habit.copy(id = kept), setOf(today))), dataSource.observeHabits().first())
        database.query("SELECT COUNT(*) FROM completions", null).use {
            it.moveToFirst()
            assertEquals(1, it.getInt(0))
        }
    }

    @Test
    fun missingHabitGivesTypedErrors() = runBlocking {
        val notFound = Result.Error(DataError.Local.NOT_FOUND)
        assertEquals(notFound, dataSource.getHabit(99))
        assertEquals(notFound, dataSource.updateHabit(habit.copy(id = 99)))
        assertEquals(Result.Error(DataError.Local.UNKNOWN), dataSource.setCompleted(99, today, completed = true))
    }

    @Test
    fun koinProvidesTheDataSource() {
        assertTrue(GlobalContext.get().get<HabitLocalDataSource>() is RoomHabitDataSource)
    }

    private suspend fun insert(habit: Habit): Long = (dataSource.insertHabit(habit) as Result.Success).data
}
