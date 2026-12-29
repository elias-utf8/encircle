// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 The Encircle contributors

package de.volcanoproject.encircle.actions

import de.volcanoproject.encircle.analysis.EntityFinder
import java.net.URLEncoder

/** What is searched for and where. The browser sends the request; Encircle itself has no network access. */
object WebSearch {
    private const val SEARCH_URL = "https://duckduckgo.com/?q="
    private const val MAX_QUERY = 500

    /** One line, cut at a word: search engines reject or ignore very long queries. */
    fun query(text: String): String {
        val line = text.trim().replace(Regex("\\s+"), " ")
        if (line.length <= MAX_QUERY) return line
        val cut = line.take(MAX_QUERY + 1).substringBeforeLast(' ')
        return if (cut.length <= MAX_QUERY) cut else line.take(MAX_QUERY)
    }

    fun url(text: String): String = SEARCH_URL + URLEncoder.encode(query(text), "UTF-8")

    /** Whether [text] may be searched without a tap: not a lone link, address, number or IBAN, and not just punctuation. */
    fun isAutomatic(text: String): Boolean = text.any { it.isLetterOrDigit() } && EntityFinder.only(text) == null
}
