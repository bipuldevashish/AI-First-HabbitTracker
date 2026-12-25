package com.bipuldevashish.habittracker.core.domain

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

fun interface CurrentDateSource {
    /** The phone's local date: now, and again whenever it changes. */
    fun observeToday(): Flow<LocalDate>
}
