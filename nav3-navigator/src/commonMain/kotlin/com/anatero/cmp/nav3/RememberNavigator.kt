package com.anatero.cmp.nav3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

/** A [Navigator] over [backStack] that always reads the latest [isLoggedIn]. */
@Composable
public fun <T : NavKey> rememberNavigator(
    backStack: NavBackStack<T>,
    loginKey: T,
    isLoggedIn: () -> Boolean,
): Navigator<T> {
    val currentIsLoggedIn = rememberUpdatedState(isLoggedIn)
    return remember(backStack, loginKey) {
        Navigator(backStack = backStack, loginKey = loginKey, isLoggedIn = { currentIsLoggedIn.value() })
    }
}

/**
 * A back stack starting at [elements]. On Android it survives the process being recreated,
 * so every key must be `@Serializable`.
 * See https://issuetracker.google.com/issues/463382671 for why this overload exists.
 */
@Composable
public expect fun <T : NavKey> rememberNavBackStack(vararg elements: T): NavBackStack<T>
