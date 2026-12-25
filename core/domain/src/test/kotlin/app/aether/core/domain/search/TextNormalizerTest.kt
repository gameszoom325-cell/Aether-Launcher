package app.aether.core.domain.search

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    @Test
    fun stripsDiacriticsAndLowercases() {
        assertEquals("cafe resume", TextNormalizer.normalize("  Café Résumé  "))
        assertEquals("signal", TextNormalizer.normalize("Signal"))
        assertEquals("", TextNormalizer.normalize(""))
    }

    @Test
    fun tokenizesCamelCaseAndSymbols() {
        assertEquals(listOf("proton", "mail"), TextNormalizer.tokenize("ProtonMail"))
        assertEquals(listOf("firefox", "focus"), TextNormalizer.tokenize("Firefox Focus"))
        assertEquals(listOf("aether", "settings"), TextNormalizer.tokenize("Aether-Settings"))
    }
}
