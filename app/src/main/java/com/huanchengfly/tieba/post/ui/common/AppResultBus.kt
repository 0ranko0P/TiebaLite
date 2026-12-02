package com.huanchengfly.tieba.post.ui.common

/**
 * App-level navigation result bus.
 *
 * The miuix-nav guide states that v1 core has no navigateForResult / setResult channel and
 * recommends keeping results in an app-level bus next to the back stack. This is that bus.
 *
 * Semantics match the SavedStateHandle bridge it replaces: a result is retained until the
 * receiving screen consumes it, so a value published right before a pop cannot be lost while the
 * receiver is still composing. Unlike SavedStateHandle it is not persisted across process death;
 * results are one-shot UI hand-offs consumed in the receiver's first composition.
 */
object AppResultBus {

    /** Bounded so a screen that never returns cannot grow the map without limit. */
    private const val MaxEntries = 32

    private val values = LinkedHashMap<String, Any?>()

    fun <T> set(key: String, value: T) {
        synchronized(values) {
            values.remove(key)
            values[key] = value
            while (values.size > MaxEntries) {
                val oldest = values.keys.first()
                values.remove(oldest)
            }
        }
    }

    fun consume(key: String): Any? = synchronized(values) { values.remove(key) }

    /** Test/QA hook: drop everything queued. */
    fun clear() = synchronized(values) { values.clear() }
}
