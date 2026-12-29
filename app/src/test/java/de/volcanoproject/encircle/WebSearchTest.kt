// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 The Encircle contributors

package de.volcanoproject.encircle

import de.volcanoproject.encircle.actions.WebSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebSearchTest {
    @Test
    fun query_isOneShortLine() {
        assertEquals("two lines of text", WebSearch.query("  two lines\n of\ttext "))
        val long = WebSearch.query("word ".repeat(300))
        assertTrue(long.length <= 500 && long.endsWith("word"))
        assertEquals(500, WebSearch.query("x".repeat(900)).length)
    }

    @Test
    fun url_escapesTheText() {
        assertEquals("https://duckduckgo.com/?q=caf%C3%A9+%26+th%C3%A9+%23+50%25", WebSearch.url("café & thé # 50%"))
    }

    @Test
    fun automatic_leavesOutLoneEntities() {
        listOf(
            "https://example.org/path", "(example.org)", "hello@example.org", "+49 30 1234567", "DE89 3704 0044 0532 0130 00", "…", "",
        ).forEach { assertFalse(it, WebSearch.isAutomatic(it)) }
    }

    @Test
    fun automatic_searchesTextEvenAroundEntities() {
        listOf("Poitiers", "42", "write to hello@example.org for details").forEach { assertTrue(it, WebSearch.isAutomatic(it)) }
    }
}
