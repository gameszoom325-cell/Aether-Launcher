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
        var isAscii = true
        for (i in input.indices) {
            if (input[i].code > 0x7F) {
                isAscii = false
                break
            }
        }
        if (isAscii) {
            return input.lowercase().trim()
        }
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarks.replace(decomposed, "").lowercase().trim()
    }

    /**
     * Splits a label into normalized searchable tokens (handles camelCase, spaces, symbols).
     * Example: "ProtonMail" -> ["proton", "mail"], "Firefox Focus" -> ["firefox", "focus"].
     */
    fun tokenize(input: String): List<String> {
        if (input.isEmpty()) return emptyList()
        var isAscii = true
        val withCamelSplit = buildString(input.length + 4) {
            for (i in input.indices) {
                val c = input[i]
                if (c.code > 0x7F) isAscii = false
                if (i > 0 && c.isUpperCase() && input[i - 1].isLowerCase()) {
                    append(' ')
                }
                append(c)
            }
        }
        val normalized = normalize(withCamelSplit)
        if (!isAscii) {
            return nonAlnumWhitespace.split(normalized).filter { it.isNotEmpty() }
        }
        val out = ArrayList<String>(4)
        var start = -1
        for (i in normalized.indices) {
            val c = normalized[i]
            val isWordChar = (c in 'a'..'z') || (c in '0'..'9')
            if (isWordChar) {
                if (start < 0) start = i
            } else if (start >= 0) {
                out.add(normalized.substring(start, i))
                start = -1
            }
        }
        if (start >= 0) out.add(normalized.substring(start))
        return out
    }
}
