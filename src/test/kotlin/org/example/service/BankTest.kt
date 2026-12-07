package org.example.service

import org.example.exception.AccountNotFoundException
import org.example.exception.InsufficientFundsException
import org.example.model.*
import java.math.BigDecimal
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class BankTest {

    private lateinit var bank: Bank
    private lateinit var anya: String  // checking
    private lateinit var borya: String // savings, 5%

    @BeforeTest
    fun setUp() {
        bank = Bank()
        anya = bank.openAccount(AccountType.CHECKING, "Anya")
        borya = bank.openAccount(AccountType.SAVINGS, "Borya")
    }

    // --- opening accounts ---

    @Test
    fun `account ids are sequential`() {
        assertEquals("ACC-1", anya)
        assertEquals("ACC-2", borya)
        assertEquals("ACC-3", bank.openAccount(AccountType.CHECKING, "Vika"))
    }

    @Test
    fun `new account has zero balance`() {
        assertEquals(BigDecimal("0.00"), bank.balanceOf(anya))
        assertEquals(BigDecimal("0.00"), bank.balanceOf(borya))
    }

    @Test
    fun `toString lists all accounts`() {
        assertEquals(
            "Bank accounts:\n" +
                "Owner: Anya, ID: ACC-1, Balance: 0.00\n" +
                "Owner: Borya, ID: ACC-2, Balance: 0.00",
            bank.toString()
        )
    }

    @Test
    fun `toString of empty bank`() {
        assertEquals("Currently, there are no open accounts.", Bank().toString())
    }

    // --- unknown account ---

    @Test
    fun `operations on unknown account throw AccountNotFoundException`() {
        val error = assertFailsWith<AccountNotFoundException> { bank.balanceOf("ACC-99") }
        assertEquals("ACC-99", error.accountId)
        assertEquals("Account ACC-99 not found", error.message)

        assertFailsWith<AccountNotFoundException> { bank.deposit("ACC-99", BigDecimal("10")) }
        assertFailsWith<AccountNotFoundException> { bank.withdraw("ACC-99", BigDecimal("10")) }
        assertFailsWith<AccountNotFoundException> { bank.getTransactionHistory("ACC-99") }
    }

    // --- deposit / withdraw ---

    @Test
    fun `deposit and withdraw change balance and are recorded`() {
        bank.deposit(anya, BigDecimal("100"))
        bank.withdraw(anya, BigDecimal("30"))

        assertEquals(BigDecimal("70.00"), bank.balanceOf(anya))
        assertEquals(
            listOf(Deposit(anya, BigDecimal("100")), Withdraw(anya, BigDecimal("30"))),
            bank.getTransactionHistory(anya)
        )
    }

    @Test
    fun `failed withdraw is not recorded`() {
        bank.deposit(anya, BigDecimal("50"))

        assertFailsWith<InsufficientFundsException> { bank.withdraw(anya, BigDecimal("150")) }

        assertEquals(BigDecimal("50.00"), bank.balanceOf(anya))
        assertEquals(listOf<Transaction>(Deposit(anya, BigDecimal("50"))), bank.getTransactionHistory(anya))
    }

    @Test
    fun `invalid deposit is not recorded`() {
        assertFailsWith<IllegalArgumentException> { bank.deposit(anya, BigDecimal("-10")) }

        assertTrue(bank.getTransactionHistory(anya).isEmpty())
    }

    // --- transfer ---

    @Test
    fun `transfer moves money and is recorded for both accounts`() {
        bank.deposit(anya, BigDecimal("100"))

        bank.transfer(anya, borya, BigDecimal("40"))

        assertEquals(BigDecimal("60.00"), bank.balanceOf(anya))
        assertEquals(BigDecimal("40.00"), bank.balanceOf(borya))
        val transfer = Transfer(anya, borya, BigDecimal("40"))
        assertEquals(transfer, bank.getTransactionHistory(anya).last())
        assertEquals(listOf<Transaction>(transfer), bank.getTransactionHistory(borya))
    }

    @Test
    fun `transfer to the same account is rejected`() {
        bank.deposit(anya, BigDecimal("100"))

        assertFailsWith<IllegalArgumentException> { bank.transfer(anya, anya, BigDecimal("10")) }

        assertEquals(BigDecimal("100.00"), bank.balanceOf(anya))
    }

    @Test
    fun `transfer with insufficient funds throws and changes nothing`() {
        bank.deposit(anya, BigDecimal("10"))

        assertFailsWith<InsufficientFundsException> { bank.transfer(anya, borya, BigDecimal("50")) }

        assertEquals(BigDecimal("10.00"), bank.balanceOf(anya))
        assertEquals(BigDecimal("0.00"), bank.balanceOf(borya))
        assertTrue(bank.getTransactionHistory(borya).isEmpty())
    }

    @Test
    fun `transfer with invalid amount throws and changes nothing`() {
        bank.deposit(anya, BigDecimal("100"))

        for (amount in listOf("-10", "0", "1.001")) {
            assertFailsWith<IllegalArgumentException>("amount $amount") {
                bank.transfer(anya, borya, BigDecimal(amount))
            }
        }

        assertEquals(BigDecimal("100.00"), bank.balanceOf(anya))
        assertEquals(BigDecimal("0.00"), bank.balanceOf(borya))
        assertTrue(bank.getTransactionHistory(borya).isEmpty())
    }

    @Test
    fun `transfer to unknown account does not withdraw money`() {
        bank.deposit(anya, BigDecimal("100"))

        assertFailsWith<AccountNotFoundException> { bank.transfer(anya, "ACC-99", BigDecimal("10")) }

        assertEquals(BigDecimal("100.00"), bank.balanceOf(anya))
    }

    // --- history and describe ---

    @Test
    fun `history contains only transactions of the given account`() {
        bank.deposit(anya, BigDecimal("100"))
        bank.deposit(borya, BigDecimal("5"))
        bank.withdraw(anya, BigDecimal("10"))

        assertEquals(
            listOf(Deposit(anya, BigDecimal("100")), Withdraw(anya, BigDecimal("10"))),
            bank.getTransactionHistory(anya)
        )
        assertEquals(listOf<Transaction>(Deposit(borya, BigDecimal("5"))), bank.getTransactionHistory(borya))
    }

    @Test
    fun `describe formats every transaction type with 2 decimals`() {
        assertEquals("Deposit ACC-1: 100.00", bank.describe(Deposit("ACC-1", BigDecimal("100"))))
        assertEquals("Withdraw ACC-1: 0.50", bank.describe(Withdraw("ACC-1", BigDecimal("0.5"))))
        assertEquals(
            "Transfer from ACC-1 to ACC-2: 12.30",
            bank.describe(Transfer("ACC-1", "ACC-2", BigDecimal("12.3")))
        )
    }

    // --- interest ---

    @Test
    fun `applyInterestToAll affects only savings accounts`() {
        bank.deposit(anya, BigDecimal("100"))
        bank.deposit(borya, BigDecimal("100"))

        bank.applyInterestToAll()

        assertEquals(BigDecimal("100.00"), bank.balanceOf(anya))
        assertEquals(BigDecimal("105.00"), bank.balanceOf(borya))
    }
}
