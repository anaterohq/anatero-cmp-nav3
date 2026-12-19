package com.anatero.cmp.nav3

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A browser history with entries, Back, Forward and typed addresses. Pops fire right away. */
private class FakeHistory : BrowserHistory {
    data class Entry(val state: String?, val address: String)

    val entries = mutableListOf(Entry(null, "/"))
    var index = 0
    private val listeners = mutableListOf<(String?, String) -> Unit>()

    override val address get() = entries[index].address
    override val state get() = entries[index].state

    override fun push(state: String, address: String) {
        while (entries.size > index + 1) entries.removeAt(entries.lastIndex)
        entries += Entry(state, address)
        index++
    }

    override fun replace(state: String, address: String) {
        entries[index] = Entry(state, address)
    }

    override fun back() = go(-1)
    fun forward() = go(1)

    /** The user types an address: a new entry with no state. */
    fun type(address: String) {
        while (entries.size > index + 1) entries.removeAt(entries.lastIndex)
        entries += Entry(null, address)
        index++
        listeners.toList().forEach { it(null, address) }
    }

    private fun go(delta: Int) {
        val target = index + delta
        if (target !in entries.indices) return
        index = target
        listeners.toList().forEach { it(entries[index].state, entries[index].address) }
    }

    override fun onPop(listener: (String?, String) -> Unit): () -> Unit {
        listeners += listener
        return { listeners -= listener }
    }
}

/** An app whose screens are plain strings; an address is the stack joined with slashes. */
private class FakeApp(val history: FakeHistory = FakeHistory()) {
    var stack = listOf("home")
        private set
    val sync = HistorySync(
        history = history,
        saveKey = { it },
        restoreKey = { it.takeIf { key -> key.isNotEmpty() } },
        addressOf = { "/" + it.joinToString("/") },
        stackFor = { address -> address.trim('/').split('/').filter { it.isNotEmpty() }.ifEmpty { listOf("home") } },
    )

    init {
        history.onPop { state, address -> sync.onPop(state, address)?.let { show(it) } }
        show(stack)
    }

    fun show(next: List<String>) {
        stack = next
        sync.onStack(next)
    }

    fun open(screen: String) = show(stack + screen)
    fun appBack() = show(stack.dropLast(1))
}

class HistorySyncTest {
    @Test
    fun `opening a deeper screen adds an entry and Back and Forward restore each stack`() {
        val app = FakeApp()
        app.open("projects")
        app.open("project-42")

        assertEquals(3, app.history.entries.size)
        assertEquals("/home/projects/project-42", app.history.address)

        app.history.back()
        assertEquals(listOf("home", "projects"), app.stack)
        app.history.forward()
        assertEquals(listOf("home", "projects", "project-42"), app.stack)
    }

    @Test
    fun `the app's own Back goes back in history so Forward still works`() {
        val app = FakeApp()
        app.open("projects")
        app.appBack()

        assertEquals(listOf("home"), app.stack)
        assertEquals(0, app.history.index)
        app.history.forward()
        assertEquals(listOf("home", "projects"), app.stack)
    }

    @Test
    fun `switching tabs rewrites the current entry instead of adding one`() {
        val app = FakeApp()
        app.open("projects")
        app.show(listOf("account"))

        assertEquals(2, app.history.entries.size)
        assertEquals("/account", app.history.address)
    }

    @Test
    fun `a typed address opens with its parents and the entry then stores the stack`() {
        val app = FakeApp()
        app.history.type("/projects/project-42/task-7")

        assertEquals(listOf("projects", "project-42", "task-7"), app.stack)
        assertEquals(listOf("projects", "project-42", "task-7"), HistoryState.decode(app.history.state)?.keys)
    }

    @Test
    fun `an entry the app can't restore falls back to its address`() {
        val app = FakeApp()
        app.open("projects")
        app.open("project-42")
        app.history.entries[1] = FakeHistory.Entry(HistoryState(1, listOf("")).encode(), "/home/projects")
        app.history.back()

        assertEquals(listOf("home", "projects"), app.stack)
    }

    @Test
    fun `history state round-trips and ignores states it did not write`() {
        val state = HistoryState(3, listOf("/projects", "/projects/42"))
        assertEquals(state, HistoryState.decode(state.encode()))
        assertNull(HistoryState.decode("{\"i\":2}"))
        assertNull(HistoryState.decode(null))
    }
}
