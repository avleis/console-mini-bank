package org.example.model

import org.example.exception.InsufficientFundsException
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AccountTest {

    private fun checking(balance: String? = null) = CheckingAccount("ACC-1", "Anya").apply {
        if (balance != null) deposit(BigDecimal(balance))
    }

    // --- creation ---

    @Test
    fun `new account keeps id, owner and starts with 0_00`() {
        val account = checking()

        assertEquals("ACC-1", account.id)
        assertEquals("Anya", account.owner)
        assertEquals(BigDecimal("0.00"), account.balance)
    }

    @Test
    fun `toString shows owner, id and balance`() {
        assertEquals("Owner: Anya, ID: ACC-1, Balance: 10.00", checking("10").toString())
    }

    // --- deposit ---

    @Test
    fun `deposits are summed and kept with scale 2`() {
        val account = checking()

        account.deposit(BigDecimal("10.50"))
        account.deposit(BigDecimal("0.25"))
        account.deposit(BigDecimal("89.25"))

        assertEquals(BigDecimal("100.00"), account.balance)
    }

    @Test
    fun `deposit of one cent is accepted`() {
        assertEquals(BigDecimal("0.01"), checking("0.01").balance)
    }

    @Test
    fun `trailing zeros beyond hundredths are allowed`() {
        assertEquals(BigDecimal("1.50"), checking("1.500").balance)
    }

    @Test
    fun `deposit of zero or negative amount is rejected`() {
        val account = checking("10")

        for (amount in listOf("0", "0.00", "-5")) {
            assertFailsWith<IllegalArgumentException>("amount $amount") {
                account.deposit(BigDecimal(amount))
            }
        }
        assertEquals(BigDecimal("10.00"), account.balance)
    }

    @Test
    fun `deposit with thousandths is rejected`() {
        val account = checking("10")

        for (amount in listOf("1.001", "0.001", "1.125")) {
            assertFailsWith<IllegalArgumentException>("amount $amount") {
                account.deposit(BigDecimal(amount))
            }
        }
        assertEquals(BigDecimal("10.00"), account.balance)
    }

    // --- withdraw ---

    @Test
    fun `withdraw decreases balance`() {
        val account = checking("100")

        account.withdraw(BigDecimal("30.55"))

        assertEquals(BigDecimal("69.45"), account.balance)
    }

    @Test
    fun `withdraw of the whole balance leaves 0_00`() {
        val account = checking("50")

        account.withdraw(BigDecimal("50"))

        assertEquals(BigDecimal("0.00"), account.balance)
    }

    @Test
    fun `withdraw more than balance throws InsufficientFundsException with details`() {
        val account = checking("50")

        val error = assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("150"))
        }

        assertEquals("ACC-1", error.accountId)
        assertEquals(BigDecimal("150"), error.requested)
        assertEquals(BigDecimal("50.00"), error.available)
        assertEquals("Insufficient funds on account ACC-1: requested 150, available 50.00", error.message)
        assertEquals(BigDecimal("50.00"), account.balance)
    }

    @Test
    fun `withdraw of zero, negative or thousandths is rejected`() {
        val account = checking("10")

        for (amount in listOf("0", "-1", "1.005")) {
            assertFailsWith<IllegalArgumentException>("amount $amount") {
                account.withdraw(BigDecimal(amount))
            }
        }
        assertEquals(BigDecimal("10.00"), account.balance)
    }

    // --- savings ---

    @Test
    fun `applyInterest adds interest to balance`() {
        val account = SavingsAccount("ACC-2", "Borya", BigDecimal("0.05"))
        account.deposit(BigDecimal("100"))

        account.applyInterest()

        assertEquals(BigDecimal("105.00"), account.balance)
    }

    @Test
    fun `applyInterest rounds half-even to cents`() {
        val account = SavingsAccount("ACC-2", "Borya", BigDecimal("0.05"))
        account.deposit(BigDecimal("10.01"))

        account.applyInterest() // 10.01 + 0.5005 = 10.5105

        assertEquals(BigDecimal("10.51"), account.balance)
    }

    @Test
    fun `applyInterest on empty account keeps 0_00`() {
        val account = SavingsAccount("ACC-2", "Borya", BigDecimal("0.05"))

        account.applyInterest()

        assertEquals(BigDecimal("0.00"), account.balance)
    }

    @Test
    fun `zero interest rate is allowed`() {
        val account = SavingsAccount("ACC-2", "Borya", BigDecimal.ZERO)
        account.deposit(BigDecimal("100"))

        account.applyInterest()

        assertEquals(BigDecimal("100.00"), account.balance)
    }

    @Test
    fun `negative interest rate is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            SavingsAccount("ACC-2", "Borya", BigDecimal("-0.01"))
        }
    }
}
