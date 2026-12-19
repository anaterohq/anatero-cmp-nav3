package com.anatero.cmp.nav3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * Binds the app's back stack to the browser, chronologically: Back and Forward restore what was on screen,
 * and the address follows the screen. See [HistorySync] for the rules.
 *
 * @param history the browser's history, [WindowHistory] on web.
 * @param stack the current back stack; pass a fresh list each time it changes.
 * @param ready false while the app can't show the stack yet (for example, while the session is checked):
 *   the address keeps what was asked for until then.
 * @param saveKey one line that identifies a key, restored by [restoreKey].
 * @param restoreKey the key a saved line stands for, or null when it is no longer known.
 * @param addressOf the address shown for a stack, after the `#`.
 * @param stackFor the stack an address opens, parents included, for addresses the app did not write.
 * @param onRestore shows a stack the browser asked for. Route it through your navigator, so sign-in still applies.
 */
@Composable
public fun <T> BrowserNavigation(
    history: BrowserHistory,
    stack: List<T>,
    ready: Boolean,
    saveKey: (T) -> String,
    restoreKey: (String) -> T?,
    addressOf: (List<T>) -> String,
    stackFor: (String) -> List<T>,
    onRestore: (List<T>) -> Unit,
) {
    val restore by rememberUpdatedState(onRestore)
    val sync = remember(history) { HistorySync(history, saveKey, restoreKey, addressOf, stackFor) }
    DisposableEffect(sync) {
        val stop = history.onPop { state, address -> sync.onPop(state, address)?.let(restore) }
        onDispose { stop() }
    }
    LaunchedEffect(sync, stack, ready) {
        if (ready) sync.onStack(stack)
    }
}
