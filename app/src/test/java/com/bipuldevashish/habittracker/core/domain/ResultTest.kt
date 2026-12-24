package com.bipuldevashish.habittracker.core.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test

class ResultTest {
    private val success: Result<Int, DataError.Local> = Result.Success(2)
    private val failure: Result<Int, DataError.Local> = Result.Error(DataError.Local.DISK_FULL)

    @Test
    fun `map changes only a success`() {
        assertThat(success.map { it * 2 }).isEqualTo(Result.Success(4))
        assertThat(failure.map { it * 2 }).isEqualTo(failure)
    }

    @Test
    fun `only the matching callback runs`() {
        val calls = mutableListOf<String>()
        success.onSuccess { calls += "success $it" }.onFailure { calls += "unexpected" }
        failure.onSuccess { calls += "unexpected" }.onFailure { calls += "failure $it" }
        assertThat(calls).containsExactly("success 2", "failure DISK_FULL")
    }
}
