package app.aether.core.domain.cache

/**
 * Pure Kotlin byte-bounded LRU cache backing Aether's in-memory icon layer.
 * Thread-safe, deterministic, and directly unit-testable on the JVM without Robolectric.
 */
class ByteBoundedLruCache<K, V>(
    private val maxBytes: Int,
    private val sizeOf: (V) -> Int,
    private val onEvicted: ((K, V) -> Unit)? = null,
) {
    init {
        require(maxBytes > 0) { "maxBytes must be positive" }
    }

    private val map = LinkedHashMap<K, V>(16, 0.75f, true)
    private var currentBytes = 0

    @Synchronized
    fun get(key: K): V? = map[key]

    @Synchronized
    fun put(key: K, value: V): V? {
        val valueSize = sizeOf(value).coerceAtLeast(1)
        val previous = map.put(key, value)
        currentBytes += valueSize
        if (previous != null) {
            currentBytes -= sizeOf(previous).coerceAtLeast(1)
        }
        trimToSize(maxBytes)
        return previous
    }

    @Synchronized
    fun remove(key: K): V? {
        val removed = map.remove(key) ?: return null
        currentBytes -= sizeOf(removed).coerceAtLeast(1)
        return removed
    }

    @Synchronized
    fun trimToSize(targetMaxBytes: Int) {
        val iterator = map.entries.iterator()
        while (currentBytes > targetMaxBytes && iterator.hasNext()) {
            val entry = iterator.next()
            val evictedKey = entry.key
            val evictedVal = entry.value
            iterator.remove()
            currentBytes -= sizeOf(evictedVal).coerceAtLeast(1)
            onEvicted?.invoke(evictedKey, evictedVal)
        }
    }

    @Synchronized
    fun evictAll() {
        trimToSize(0)
    }

    @Synchronized
    fun byteSize(): Int = currentBytes

    @Synchronized
    fun count(): Int = map.size
}
