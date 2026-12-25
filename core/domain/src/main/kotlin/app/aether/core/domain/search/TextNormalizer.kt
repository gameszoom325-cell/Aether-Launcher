package app.aether.core.domain.search

import java.text.Normalizer

/**
 * Unicode NFD normalizer used to pre-compute searchable app labels off the UI thread.
 * Inspired by KISS Launcher's zero-DB-per-keystroke search indexing strategy.
 */
object TextNormalizer {
    private val combiningMarks = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarks.replace(decomposed, "").lowercase().trim()
    }
}
