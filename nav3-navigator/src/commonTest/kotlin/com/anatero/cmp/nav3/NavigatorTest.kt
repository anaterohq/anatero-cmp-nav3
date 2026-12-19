package com.anatero.cmp.nav3

import androidx.navigation3.runtime.NavBackStack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private sealed interface Place : AppNavKey {
    data object Home : Place
    data object Login : Place
    data object Account : Place {
        override val requiresLogin = true
    }
}

class NavigatorTest {
    private var loggedIn = false
    private val navigator = Navigator<Place>(NavBackStack(Place.Home), Place.Login, isLoggedIn = { loggedIn })

    @Test
    fun `a screen behind sign-in shows sign-in first and remembers the target`() {
        navigator.navigate(Place.Account)

        assertEquals(listOf(Place.Home, Place.Login), navigator.toList())
        assertEquals(Place.Account, navigator.redirectToKey)
    }

    @Test
    fun `signing in replaces sign-in with the stack for the target`() {
        navigator.navigate(Place.Account)
        loggedIn = true
        navigator.onLoginSuccess { target -> listOfNotNull(Place.Home, target) }

        assertEquals(listOf(Place.Home, Place.Account), navigator.toList())
        assertNull(navigator.redirectToKey)
    }

    @Test
    fun `asking twice for a screen behind sign-in opens sign-in once`() {
        navigator.navigate(Place.Account)
        navigator.navigate(Place.Account)

        assertEquals(listOf(Place.Home, Place.Login), navigator.toList())
    }

    @Test
    fun `signed in a screen behind sign-in opens directly`() {
        loggedIn = true
        navigator.navigate(Place.Account)

        assertEquals(Place.Account, navigator.lastOrNull())
    }

    @Test
    fun `back never empties the stack`() {
        navigator.back()

        assertEquals(listOf(Place.Home), navigator.toList())
    }

    @Test
    fun `popTo removes the screens above a key and ignores a key not on the stack`() {
        loggedIn = true
        navigator.navigate(Place.Account)
        navigator.navigate(Place.Login)
        navigator.popTo(Place.Account)
        assertEquals(listOf(Place.Home, Place.Account), navigator.toList())

        navigator.popTo(Place.Login)
        assertEquals(listOf(Place.Home, Place.Account), navigator.toList())
    }

    @Test
    fun `signing out leaves only sign-in and forgets the target`() {
        navigator.navigate(Place.Account)
        navigator.onLogout()

        assertEquals(listOf(Place.Login), navigator.toList())
        assertNull(navigator.redirectToKey)
    }
}
