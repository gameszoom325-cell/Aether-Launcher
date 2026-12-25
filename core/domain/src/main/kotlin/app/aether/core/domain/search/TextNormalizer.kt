package app.aether.core.domain.search

import java.text.Normalizer

/**
 * Unicode NFD normalizer used to pre-compute searchable labels off the UI thread.
 * Inspired by KISS Launcher's zero-DB-per-keystroke search indexing strategy.
 */
object TextNormalizer {
    private val combiningMarks = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val nonAlnumWhitespace = Regex("[^\\p{L}\\p{Nd}]+")

    /**
     * Produces a lowercase, diacritic-free searchable string preserving word separators.
     */
    fun normalize(input: String): String {
        if (input.isEmpty()) return ""
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarks.replace(decomposed, "").lowercase().trim()
    }

    /**
     * Splits a label into normalized searchable tokens (handles camelCase, spaces, symbols).
     * Example: "ProtonMail" -> ["proton", "mail"], "Firefox Focus" -> ["firefox", "focus"].
     */
    fun tokenize(input: String): List<String> {
        if (input.isEmpty()) return emptyList()
        val withCamelSplit = buildString(input.length + 4) {
            for (i in input.indices) {
                val c = input[i]
                if (i > 0 && c.isUpperCase() && input[i - 1].isLowerCase()) {
                    append(' ')
                }
                append(c)
            }
        }
        val normalized = normalize(withCamelSplit)
        return nonAlnumWhitespace.split(normalized).filter { it.isNotEmpty() }
    }
}
