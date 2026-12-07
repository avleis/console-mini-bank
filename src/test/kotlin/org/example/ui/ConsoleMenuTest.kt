package org.example.ui

import org.example.withConsole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConsoleMenuTest {

    private val menu = ConsoleMenu("Test Menu", listOf("First", "Second"), exitOption = "Quit")

    // --- showMenu ---

    @Test
    fun `showMenu prints title, numbered options and exit option`() {
        val output = withConsole { menu.showMenu() }.output
        val line = "─".repeat(25)
        assertEquals(
            "Test Menu\n$line\n1 - First\n2 - Second\n0 - Quit\n$line\n",
            output.replace("\r\n", "\n")
        )
    }

    @Test
    fun `showMenu skips empty title`() {
        val output = withConsole { ConsoleMenu("", listOf("Only")).showMenu() }.output
        assertTrue(output.lines().first().startsWith("─"))
    }

    @Test
    fun `separator is at least as long as title`() {
        val title = "A very long menu title that exceeds 25"
        val output = withConsole { ConsoleMenu(title, listOf("x")).showMenu() }.output
        assertTrue(output.contains("─".repeat(title.length)))
    }

    // --- choose ---

    @Test
    fun `choose returns option by number`() {
        assertEquals("First", withConsole("1") { menu.choose() }.result)
        assertEquals("Second", withConsole("2") { menu.choose() }.result)
    }

    @Test
    fun `choose returns exit option for zero`() {
        assertEquals("Quit", withConsole("0") { menu.choose() }.result)
    }

    @Test
    fun `choose trims input`() {
        assertEquals("Second", withConsole("  2  ") { menu.choose() }.result)
    }

    @Test
    fun `choose reprompts on out of range number`() {
        val run = withConsole("3", "-1", "1") { menu.choose() }
        assertEquals("First", run.result)
        assertEquals(2, Regex("Invalid option\\.").findAll(run.output).count())
    }

    @Test
    fun `choose reprompts on non-numeric input`() {
        val run = withConsole("abc", "", "2") { menu.choose() }
        assertEquals("Second", run.result)
        assertEquals(3, Regex("Choose option: ").findAll(run.output).count())
    }

    @Test
    fun `choose uses custom prompt`() {
        val output = withConsole("1") { menu.choose("Pick: ") }.output
        assertTrue(output.contains("Pick: "))
    }
}
