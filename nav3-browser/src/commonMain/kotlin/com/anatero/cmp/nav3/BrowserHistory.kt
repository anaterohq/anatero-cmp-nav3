package com.anatero.cmp.nav3

/**
 * The browser's history and address bar. Only the web client has one ([WindowHistory] on wasmJs);
 * tests use a fake.
 */
public interface BrowserHistory {
    /** The part of the address after the `#`, like `/projects/42`. Empty when there is none. */
    public val address: String

    /** The state stored on the current entry, or null when the entry was typed or opened from a link. */
    public val state: String?

    /** Adds an entry after the current one, with [state], at `#` + [address]. */
    public fun push(state: String, address: String)

    /** Rewrites the current entry. */
    public fun replace(state: String, address: String)

    /** Goes back one entry, like the browser's Back button. */
    public fun back()

    /**
     * Calls [listener] with the entry's state and address after Back, Forward or a typed address.
     * Returns a function that stops listening.
     */
    public fun onPop(listener: (state: String?, address: String) -> Unit): () -> Unit
}

/**
 * What one history entry stores: its position in the app's own history, and the whole stack, one key per line.
 * Keys must not contain line breaks.
 *
 * @property index how many entries the app pushed before this one.
 * @property keys the stack, bottom first, each key saved as one line.
 */
public data class HistoryState(val index: Int, val keys: List<String>) {
    /** The string stored on the browser's history entry. */
    public fun encode(): String = (listOf("$PREFIX$index") + keys).joinToString("\n")

    /** Reads what [encode] wrote. */
    public companion object {
        private const val PREFIX = "nav3:"

        /** Null for a state this library did not write, such as a typed address. */
        public fun decode(state: String?): HistoryState? {
            val lines = state?.split("\n") ?: return null
            val head = lines.first()
            if (!head.startsWith(PREFIX)) return null
            val index = head.removePrefix(PREFIX).toIntOrNull() ?: return null
            return HistoryState(index, lines.drop(1))
        }
    }
}
