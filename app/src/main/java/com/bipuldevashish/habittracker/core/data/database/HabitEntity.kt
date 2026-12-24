package com.bipuldevashish.habittracker.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * @property days Bit 0 is Monday, bit 6 is Sunday.
 * @property createdOn Days since 1970-01-01.
 */
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val name: String,
    val iconId: String,
    val days: Int,
    val createdOn: Long
)
