package com.bipuldevashish.habittracker.core.data

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bipuldevashish.habittracker.core.data.database.CompletionEntity
import com.bipuldevashish.habittracker.core.data.database.HabitWithCompletions
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.jupiter.api.Test

class HabitMappersTest {
    private val createdOn = LocalDate.of(2026, 4, 6)
    private val habit = Habit(7, "Run", HabitIcon.RUN, setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), createdOn)

    @Test
    fun `stored format stays the same`() {
        val entity = habit.toHabitEntity()
        assertThat(entity.days).isEqualTo(0b1000001)
        assertThat(entity.iconId).isEqualTo("run")
        assertThat(entity.createdOn).isEqualTo(20_549L)
    }

    @Test
    fun `habit and completions survive a round trip`() {
        val stored = HabitWithCompletions(habit.toHabitEntity(), listOf(CompletionEntity(7, createdOn.toEpochDay())))
        assertThat(stored.toHabitHistory()).isEqualTo(HabitHistory(habit, setOf(createdOn)))
    }

    @Test
    fun `an unknown icon falls back to the first one`() {
        assertThat(habit.toHabitEntity().copy(iconId = "future").toHabit().icon).isEqualTo(HabitIcon.RUN)
    }
}
