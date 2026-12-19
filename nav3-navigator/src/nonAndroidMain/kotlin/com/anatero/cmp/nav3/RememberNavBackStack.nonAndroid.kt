package com.anatero.cmp.nav3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

@Composable
public actual fun <T : NavKey> rememberNavBackStack(vararg elements: T): NavBackStack<T> =
    remember { NavBackStack(*elements) }
