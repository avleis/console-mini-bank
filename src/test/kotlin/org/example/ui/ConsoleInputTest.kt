package org.example.ui

import org.example.model.AccountType
import org.example.withConsole
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ConsoleInputTest {

    // --- readText ---

    @Test
    fun `readText returns trimmed input`() {
        assertEquals("Anya", withConsole("  Anya  ") { readText("Name: ") }.result)
    }

    @Test
    fun `readText reprompts on blank input`() {
        val run = withConsole("", "   ", "Anya") { readText("Name: ") }
        assertEquals("Anya", run.result)
        assertEquals(2, Regex("Value must not be empty\\.").findAll(run.output).count())
        assertEquals(3, Regex("Name: ").findAll(run.output).count())
    }

    // --- readAmount ---

    @Test
    fun `readAmount parses decimal with dot`() {
        assertEquals(BigDecimal("10.50"), withConsole("10.50") { readAmount() }.result)
    }

    @Test
    fun `readAmount accepts comma as decimal separator`() {
        assertEquals(BigDecimal("10.50"), withConsole("10,50") { readAmount() }.result)
    }

    @Test
    fun `readAmount throws on non-number`() {
        val e = assertFailsWith<IllegalArgumentException> { withConsole("ten") { readAmount() } }
        assertEquals("Amount must be a number", e.message)
    }

    // --- readTypeAccount ---

    @Test
    fun `readTypeAccount lists types and returns chosen one`() {
        val run = withConsole("2") { readTypeAccount() }
        assertEquals(AccountType.SAVINGS, run.result)
        assertTrue(run.output.contains("1 - CHECKING"))
        assertTrue(run.output.contains("2 - SAVINGS"))
        assertTrue(run.output.contains("3 - CREDIT"))
    }

    @Test
    fun `readTypeAccount returns credit for 3`() {
        assertEquals(AccountType.CREDIT, withConsole("3") { readTypeAccount() }.result)
    }

    @Test
    fun `readTypeAccount throws on unknown number`() {
        assertFailsWith<IllegalArgumentException> { withConsole("4") { readTypeAccount() } }
        assertFailsWith<IllegalArgumentException> { withConsole("0") { readTypeAccount() } }
    }

    @Test
    fun `readTypeAccount throws on non-numeric input`() {
        val e = assertFailsWith<IllegalArgumentException> { withConsole("savings") { readTypeAccount() } }
        assertEquals("Unknown account type", e.message)
    }
}
