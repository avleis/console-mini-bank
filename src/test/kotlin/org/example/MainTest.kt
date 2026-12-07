package org.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** End-to-end scenarios: drive main() through the console menu. */
class MainTest {

    // Menu numbers, matching menuOption order
    private val OPEN = "1"
    private val DEPOSIT = "2"
    private val WITHDRAW = "3"
    private val TRANSFER = "4"
    private val BALANCE = "5"
    private val HISTORY = "6"
    private val INTEREST = "7"
    private val LIST = "8"
    private val EXIT = "0"

    private val CHECKING = "1"
    private val SAVINGS = "2"

    private fun run(vararg lines: String): String = withConsole(*lines, EXIT) { main() }.output

    private fun assertContains(output: String, expected: String) =
        assertTrue(output.contains(expected), "Expected output to contain \"$expected\", got:\n$output")

    @Test
    fun `exit prints goodbye`() {
        val output = run()
        assertContains(output, "Console Bank")
        assertTrue(output.trimEnd().endsWith("Goodbye!"))
    }

    @Test
    fun `menu has no duplicate exit option`() {
        val output = run()
        assertEquals(1, Regex("Exit").findAll(output).count())
    }

    @Test
    fun `open account`() {
        val output = run(OPEN, CHECKING, "Anya", OPEN, SAVINGS, "Borya")
        assertContains(output, "Opened CHECKING account ACC-1 for Anya")
        assertContains(output, "Opened SAVINGS account ACC-2 for Borya")
    }

    @Test
    fun `open account with unknown type shows error`() {
        val output = run(OPEN, "9")
        assertContains(output, "Error: Unknown account type")
    }

    @Test
    fun `deposit and balance`() {
        val output = run(OPEN, CHECKING, "Anya", DEPOSIT, "ACC-1", "100", BALANCE, "ACC-1")
        assertContains(output, "Done. Balance of ACC-1: 100.00")
        assertContains(output, "Balance of ACC-1: 100.00")
    }

    @Test
    fun `withdraw`() {
        val output = run(OPEN, CHECKING, "Anya", DEPOSIT, "ACC-1", "100", WITHDRAW, "ACC-1", "30,50")
        assertContains(output, "Done. Balance of ACC-1: 69.50")
    }

    @Test
    fun `withdraw more than balance shows insufficient funds`() {
        val output = run(OPEN, CHECKING, "Anya", WITHDRAW, "ACC-1", "10")
        assertContains(output, "Insufficient funds on account ACC-1")
    }

    @Test
    fun `invalid amount shows error and menu keeps working`() {
        val output = run(OPEN, CHECKING, "Anya", DEPOSIT, "ACC-1", "abc", DEPOSIT, "ACC-1", "-5", BALANCE, "ACC-1")
        assertContains(output, "Error: Amount must be a number")
        assertContains(output, "Error: Amount must be positive")
        assertContains(output, "Balance of ACC-1: 0.00")
    }

    @Test
    fun `unknown account shows not found`() {
        val output = run(BALANCE, "ACC-42")
        assertContains(output, "Account ACC-42 not found")
    }

    @Test
    fun `transfer between accounts`() {
        val output = run(
            OPEN, CHECKING, "Anya", OPEN, SAVINGS, "Borya",
            DEPOSIT, "ACC-1", "100",
            TRANSFER, "ACC-1", "ACC-2", "40",
            BALANCE, "ACC-1"
        )
        assertContains(output, "Done. From: ACC-1. Amount: 40 -> ACC-2: 40.00")
        assertContains(output, "Balance of ACC-1: 60.00")
    }

    @Test
    fun `transfer to same account shows error`() {
        val output = run(OPEN, CHECKING, "Anya", TRANSFER, "ACC-1", "ACC-1", "10")
        assertContains(output, "Error: Cannot transfer to the same account ACC-1")
    }

    @Test
    fun `transaction history`() {
        val output = run(
            OPEN, CHECKING, "Anya", OPEN, CHECKING, "Borya",
            HISTORY, "ACC-1",
            DEPOSIT, "ACC-1", "100",
            TRANSFER, "ACC-1", "ACC-2", "40",
            HISTORY, "ACC-1"
        )
        assertContains(output, "No transactions for ACC-1")
        assertContains(output, "Deposit ACC-1: 100.00")
        assertContains(output, "Transfer from ACC-1 to ACC-2: 40.00")
    }

    @Test
    fun `transaction history of unknown account shows not found`() {
        val output = run(HISTORY, "ACC-7")
        assertContains(output, "Account ACC-7 not found")
    }

    @Test
    fun `apply interest affects only savings`() {
        val output = run(
            OPEN, CHECKING, "Anya", OPEN, SAVINGS, "Borya",
            DEPOSIT, "ACC-1", "100", DEPOSIT, "ACC-2", "100",
            INTEREST,
            BALANCE, "ACC-1", BALANCE, "ACC-2"
        )
        assertContains(output, "Interest applied to all savings accounts.")
        assertContains(output, "Balance of ACC-1: 100.00")
        assertContains(output, "Balance of ACC-2: 105.00")
    }

    @Test
    fun `list accounts`() {
        assertContains(run(LIST), "Currently, there are no open accounts.")

        val output = run(OPEN, CHECKING, "Anya", LIST)
        assertContains(output, "Bank accounts:")
        assertContains(output, "Owner: Anya, ID: ACC-1, Balance: 0.00")
    }
}
