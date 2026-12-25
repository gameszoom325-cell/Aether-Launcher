package app.aether.core.domain.search

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    @Test
    fun stripsDiacriticsAndLowercases() {
        assertEquals("cafe resume", TextNormalizer.normalize("  Café Résumé  "))
        assertEquals("signal", TextNormalizer.normalize("Signal"))
    }
}
