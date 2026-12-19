package com.anatero.cmp.nav3

/**
 * Chronological browser navigation, without Compose, so it can be tested.
 *
 * - Opening a screen one level deeper adds a history entry.
 * - The app's own Back goes back in the browser's history, so both stay the same.
 * - Any other change (a tab, sign-in, a reset) rewrites the current entry.
 * - The browser's Back and Forward restore the stack the entry stored, exactly.
 * - A typed or shared address has no stored stack, so [stackFor] rebuilds it, parents included.
 * - After Back, Forward or a typed address, the entry is stamped with the stack the app ended up on,
 *   which sign-in may have changed.
 *
 * @param history the browser's history, [WindowHistory] on web.
 * @param saveKey one line that identifies a key, restored by [restoreKey].
 * @param restoreKey the key a saved line stands for, or null when this version of the app no longer knows it.
 * @param addressOf the address shown for a stack, after the `#`.
 * @param stackFor the stack an address opens, for addresses the app did not write.
 */
public class HistorySync<T>(
    private val history: BrowserHistory,
    private val saveKey: (T) -> String,
    private val restoreKey: (String) -> T?,
    private val addressOf: (List<T>) -> String,
    private val stackFor: (String) -> List<T>,
) {
    private var ignorePops = 0
    private var fromBrowser = false
    private var lastKeys: List<String> = emptyList()

    /**
     * The browser moved: returns the stack to show, or null when there is nothing to do.
     * Don't write history from here: browsers misbehave when a pop is answered with a push or replace.
     */
    public fun onPop(state: String?, address: String): List<T>? {
        if (ignorePops > 0) {
            ignorePops--
            return null
        }
        val stored = HistoryState.decode(state)?.keys?.map(restoreKey)
        val wanted = stored?.takeIf { it.isNotEmpty() && it.all { key -> key != null } }?.map { it!! } ?: stackFor(address)
        if (wanted.isEmpty() || wanted.map(saveKey) == lastKeys) return null
        fromBrowser = true
        return wanted
    }

    /** The app's stack changed: writes it to the browser's history. */
    public fun onStack(stack: List<T>) {
        val keys = stack.map(saveKey)
        if (keys.isEmpty()) return
        val address = addressOf(stack)
        val current = HistoryState.decode(history.state)
        lastKeys = keys
        when {
            fromBrowser -> {
                fromBrowser = false
                history.replace(HistoryState(current?.index ?: 0, keys).encode(), address)
            }
            current == null -> history.replace(HistoryState(0, keys).encode(), address)
            current.keys == keys -> if (history.address != address) history.replace(current.encode(), address)
            keys == current.keys.dropLast(1) && current.index > 0 -> {
                ignorePops++
                history.back()
            }
            keys.size == current.keys.size + 1 && keys.dropLast(1) == current.keys ->
                history.push(HistoryState(current.index + 1, keys).encode(), address)
            else -> history.replace(HistoryState(current.index, keys).encode(), address)
        }
    }
}
