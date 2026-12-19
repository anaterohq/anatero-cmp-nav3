package com.anatero.cmp.nav3

private fun jsHash(): String = js("window.location.hash")
private fun jsState(): String? = js("typeof window.history.state === 'string' ? window.history.state : null")
private fun jsPush(state: String, address: String): Unit = js("window.history.pushState(state, '', '#' + address)")
private fun jsReplace(state: String, address: String): Unit = js("window.history.replaceState(state, '', '#' + address)")
private fun jsBack(): Unit = js("window.history.back()")
private fun jsAddPop(listener: (String?, String) -> Unit): JsAny = js(
    "{ const f = function (e) { listener(typeof e.state === 'string' ? e.state : null, window.location.hash); }; window.addEventListener('popstate', f); return f; }"
)
private fun jsRemovePop(f: JsAny): Unit = js("window.removeEventListener('popstate', f)")

/**
 * The real browser history. Addresses go after the `#`, so the app works wherever it is served,
 * including under a sub-path such as `/b/<id>/`.
 */
public class WindowHistory : BrowserHistory {
    override val address: String get() = jsHash().removePrefix("#").ifEmpty { "/" }
    override val state: String? get() = jsState()

    override fun push(state: String, address: String): Unit = jsPush(state, address)
    override fun replace(state: String, address: String): Unit = jsReplace(state, address)
    override fun back(): Unit = jsBack()

    override fun onPop(listener: (state: String?, address: String) -> Unit): () -> Unit {
        val f = jsAddPop { state, hash -> listener(state, hash.removePrefix("#").ifEmpty { "/" }) }
        return { jsRemovePop(f) }
    }
}
