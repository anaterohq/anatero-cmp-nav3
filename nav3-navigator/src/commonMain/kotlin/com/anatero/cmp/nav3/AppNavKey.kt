package com.anatero.cmp.nav3

import androidx.navigation3.runtime.NavKey

/**
 * A place in the app. [Navigator] sends people who aren't signed in to the sign-in key
 * instead of a key with [requiresLogin], and back to it once they are.
 *
 * Based on the nav3-recipes conditional navigation pattern:
 * https://github.com/android/nav3-recipes/tree/main/app/src/main/java/com/example/nav3recipes/conditional
 */
public interface AppNavKey : NavKey {
    /** True when this place needs a signed-in user. False by default. */
    public val requiresLogin: Boolean get() = false
}
