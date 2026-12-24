package com.bipuldevashish.habittracker.core.data.database

import androidx.room.Entity
import androidx.room.ForeignKey

/**
 * One row per habit and day it was completed on.
 *
 * @property date Days since 1970-01-01.
 */
@Entity(
    tableName = "completions",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CompletionEntity(val habitId: Long, val date: Long)
