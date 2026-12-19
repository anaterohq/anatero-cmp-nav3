package com.anatero.cmp.nav3

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/**
 * Moves around a [NavBackStack]. Navigating to a key that [requiresLogin] while signed out shows
 * [loginKey] instead and remembers the target in [redirectToKey] for [onLoginSuccess].
 *
 * @param backStack the stack this navigator changes, usually from [rememberNavBackStack].
 * @param loginKey the sign-in screen.
 * @param isLoggedIn read on every [navigate], so it always sees the current session.
 * @param requiresLogin whether a key needs sign-in. By default, an [AppNavKey] with [AppNavKey.requiresLogin].
 */
@Stable
public class Navigator<T : NavKey>(
    private val backStack: NavBackStack<T>,
    private val loginKey: T,
    private val isLoggedIn: () -> Boolean,
    private val requiresLogin: (T) -> Boolean = { key -> key is AppNavKey && key.requiresLogin },
) {
    /** Where to go after signing in, when a signed-out user asked for a screen behind it. */
    public var redirectToKey: T? = null
        private set

    /** Opens [key], or sign-in first when [key] needs it. */
    public fun navigate(key: T) {
        if (requiresLogin(key) && !isLoggedIn()) {
            redirectToKey = key
            if (backStack.lastOrNull() != loginKey) backStack.add(loginKey)
        } else {
            backStack.add(key)
        }
        if (key == loginKey) redirectToKey = null
    }

    /** Goes back one screen. Never empties the stack. */
    public fun back() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    /** Replaces the whole stack with [keys], for tabs and for flows that finish somewhere else. */
    public fun reset(vararg keys: T): Unit = reset(keys.toList())

    /** Replaces the whole stack with [keys], for tabs and for flows that finish somewhere else. */
    public fun reset(keys: List<T>) {
        backStack.clear()
        backStack.addAll(keys)
    }

    /** Removes the keys above [key]. Does nothing when [key] isn't on the stack. */
    public fun popTo(key: T) {
        val i = backStack.lastIndexOf(key)
        if (i >= 0) while (backStack.size > i + 1) backStack.removeLastOrNull()
    }

    /** After signing in: replace sign-in with [stackFor] the screen that was asked for, or null when none was. */
    public fun onLoginSuccess(stackFor: (T?) -> List<T>) {
        val target = redirectToKey
        redirectToKey = null
        reset(stackFor(target))
    }

    /** After signing out: only sign-in is left. */
    public fun onLogout() {
        redirectToKey = null
        reset(loginKey)
    }

    /** The screen on top, or null when the stack is empty. */
    public fun lastOrNull(): T? = backStack.lastOrNull()

    /** A copy of the stack, bottom first. */
    public fun toList(): List<T> = backStack.toList()

    /** The stack for `NavDisplay`. */
    public fun backStack(): NavBackStack<T> = backStack
}
