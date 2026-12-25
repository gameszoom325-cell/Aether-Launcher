package app.aether.core.domain.cache

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ByteBoundedLruCacheTest {
    @Test
    fun evictsLeastRecentlyUsedWhenByteBudgetExceeded() {
        val evicted = mutableListOf<String>()
        val cache = ByteBoundedLruCache<String, ByteArray>(
            maxBytes = 100,
            sizeOf = { it.size },
            onEvicted = { key, _ -> evicted.add(key) },
        )

        cache.put("a", ByteArray(40))
        cache.put("b", ByteArray(40))
        // Touch "a" so "b" becomes least recently used
        cache.get("a")
        cache.put("c", ByteArray(40))

        assertNull(cache.get("b"))
        assertEquals(listOf("b"), evicted)
        assertEquals(80, cache.byteSize())
        assertEquals(2, cache.count())

        cache.trimToSize(40)
        assertEquals(40, cache.byteSize())
        assertEquals(1, cache.count())

        cache.evictAll()
        assertEquals(0, cache.byteSize())
        assertEquals(0, cache.count())
    }
}
