package com.bipuldevashish.habittracker.core.designsystem.icon

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import org.junit.jupiter.api.Test

class HabitIconResourcesTest {
    @Test
    fun `stored icon ids match the spec`() {
        assertThat(HabitIcon.entries.map { it.id }).containsExactly(
            "run", "read", "water", "meditate", "sleep",
            "code", "music", "cook", "journal", "gym",
            "yoga", "walk", "cycle", "study", "no_phone",
            "vitamins", "language", "gratitude", "health", "organize"
        )
    }

    @Test
    fun `every icon has its own drawable and label`() {
        assertThat(HabitIcon.entries.map { it.drawableRes }.toSet()).hasSize(HabitIcon.entries.size)
        assertThat(HabitIcon.entries.map { it.labelRes }.toSet()).hasSize(HabitIcon.entries.size)
    }
}
