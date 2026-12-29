// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 The Encircle contributors

package de.volcanoproject.encircle

import de.volcanoproject.encircle.ui.SearchTimer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchTimerTest {
    private var searches = 0
    private fun TestScope.timer() = SearchTimer(this, 1200) { searches++ }

    @Test
    fun searchesOnceAfterTheLastChange() = runTest {
        val timer = timer()
        timer.restart()
        advanceTimeBy(1000)
        timer.restart()
        advanceTimeBy(1199)
        assertEquals(0, searches)
        advanceTimeBy(5000)
        assertEquals(1, searches)
    }

    @Test
    fun holdWaitsForResume() = runTest {
        val timer = timer()
        timer.restart()
        advanceTimeBy(1000)
        timer.hold()
        advanceTimeBy(5000)
        assertEquals(0, searches)
        timer.resume()
        advanceTimeBy(1300)
        assertEquals(1, searches)
    }

    @Test
    fun resumeDoesNotReviveACancelledOrFinishedSearch() = runTest {
        val timer = timer()
        timer.restart()
        timer.cancel()
        timer.resume()
        advanceTimeBy(5000)
        assertEquals(0, searches)
        timer.restart()
        advanceTimeBy(1300)
        timer.resume()
        advanceTimeBy(5000)
        assertEquals(1, searches)
    }
}
