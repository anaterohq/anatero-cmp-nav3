# anatero-cmp-nav3

[![Maven Central](https://img.shields.io/maven-central/v/com.anatero.cmp/nav3-navigator?label=Maven%20Central)](https://central.sonatype.com/artifact/com.anatero.cmp/nav3-navigator)
[![CI](https://github.com/anaterohq/anatero-cmp-nav3/actions/workflows/ci.yml/badge.svg)](https://github.com/anaterohq/anatero-cmp-nav3/actions/workflows/ci.yml)
[![Kotlin](https://img.shields.io/badge/dynamic/toml?url=https://raw.githubusercontent.com/anaterohq/anatero-gradle-plugins/main/gradle/libs.versions.toml&query=%24.versions.kotlin&label=Kotlin&logo=kotlin&color=7F52FF)](https://kotlinlang.org)
[![Platforms](https://img.shields.io/badge/platforms-android%2024%2B%20%7C%20iOS%20%7C%20JVM%20%7C%20wasm-lightgrey)](#install)
[![API reference](https://javadoc.io/badge2/com.anatero.cmp/nav3-navigator/API%20reference.svg)](https://javadoc.io/doc/com.anatero.cmp/nav3-navigator)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

Navigation 3 with sign-in detours, and the browser's history on web.

Artifacts: `com.anatero.cmp:nav3-navigator`, `com.anatero.cmp:nav3-browser`. Package: `com.anatero.cmp.nav3`.

## Why it exists

Navigation 3 gives you a back stack you own, but nothing for "this screen needs sign-in", and nothing that keeps the browser's address bar and Back button in step on web. Every app then writes its own redirect-after-login and its own history sync, and an agent has to read and match that code on every task. Here a key says `requiresLogin = true`, `Navigator.navigate` detours through sign-in and comes back, and `BrowserNavigation` keeps the address, Back and Forward right, including links and reloads. An agent adds a screen by adding a key, nothing else.

Don't use `nav3-browser` if your web app needs real paths instead of `#` addresses, or if you want the browser's Back to mean "up" rather than "what was on screen before".

## Install

```kotlin
kotlin.sourceSets.commonMain.dependencies {
    implementation("com.anatero.cmp:nav3-navigator:1.0.0")
    implementation("com.anatero.cmp:nav3-browser:1.0.0") // only if you ship to the web
    // or, once the Anatero catalog lists 1.0.0: anatero.nav3.navigator and anatero.nav3.browser
}
```

Targets: `android · iosArm64 · iosSimulatorArm64 · jvm · wasmJs`. `nav3-browser` builds on every target, and `WindowHistory`, the real browser, exists on `wasmJs` only.

## Use

```kotlin
@Serializable
sealed interface Route : AppNavKey {
    @Serializable data object Home : Route
    @Serializable data object SignIn : Route
    @Serializable data object Account : Route {
        override val requiresLogin = true
    }
}

@Composable
fun App(session: Session?) {
    val backStack = rememberNavBackStack<Route>(Route.Home)
    val navigator = rememberNavigator(backStack, loginKey = Route.SignIn, isLoggedIn = { session != null })

    NavDisplay(backStack = navigator.backStack(), onBack = navigator::back) { key -> /* entries */ }
}
```

`navigator.navigate(Route.Account)` while signed out opens `SignIn` and remembers `Account`. After sign-in, call `navigator.onLoginSuccess { target -> listOfNotNull(Route.Home, target) }`. After sign-out, `navigator.onLogout()`.

On web, bind the stack to the browser's history:

```kotlin
BrowserNavigation(
    history = WindowHistory(), // wasmJs
    stack = navigator.toList(),
    ready = !checkingSession,
    saveKey = { key -> pathOf(key) },
    restoreKey = { path -> keyFor(path) },
    addressOf = { stack -> pathOf(stack.last()) },
    stackFor = { address -> stackWithParents(address) },
    onRestore = { wanted -> if (session == null) navigator.navigate(wanted.last()) else navigator.reset(wanted) },
)
```

Route `onRestore` through the navigator, so a shared link to a screen behind sign-in still goes through sign-in first.

## Contribute

```bash
./gradlew check
```

See [CONTRIBUTING.md](CONTRIBUTING.md).
