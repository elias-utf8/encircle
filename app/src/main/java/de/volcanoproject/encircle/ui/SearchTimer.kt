// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 The Encircle contributors

package de.volcanoproject.encircle.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Runs [search] once the selection has been left alone for [delayMs]. */
class SearchTimer(private val scope: CoroutineScope, private val delayMs: Long, private val search: () -> Unit) {
    private var job: Job? = null

    /** A search is due for the current selection, whether the time is running or on hold. */
    var pending = false; private set

    fun restart() {
        job?.cancel()
        pending = true
        job = scope.launch {
            delay(delayMs)
            pending = false
            search()
        }
    }

    /** Stops the time while a finger is still working on the selection or the zoom. */
    fun hold() {
        job?.cancel()
    }

    /** Starts the full time again after [hold], unless the search was cancelled or done already. */
    fun resume() {
        if (pending) restart()
    }

    fun cancel() {
        job?.cancel()
        pending = false
    }
}
