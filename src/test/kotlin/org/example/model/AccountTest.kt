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

    // --- credit ---

    private fun credit(balance: String? = null) = CreditAccount("ACC-1", "Anya").apply {
        if (balance != null) deposit(BigDecimal(balance))
    }

    private fun CreditAccount.assertState(balance: String, limit: String) {
        assertEquals(BigDecimal(balance), this.balance, "balance")
        assertEquals(BigDecimal(limit), spendingLimit, "spending limit")
    }

    // --- credit: creation ---

    @Test
    fun `new credit account starts with 0_00 balance and 1500_00 limit`() {
        credit().assertState("0.00", "1500.00")
    }

    @Test
    fun `checkBalance shows balance and spending limit`() {
        assertEquals("10.00 and Spending limit: 1500.00", credit("10").checkBalance())
    }

    // --- credit: invalid amounts ---

    @Test
    fun `withdraw of zero, negative or thousandths is rejected and changes nothing`() {
        val account = credit("10")

        for (amount in listOf("0", "0.00", "-1", "1.005")) {
            assertFailsWith<IllegalArgumentException>("amount $amount") {
                account.withdraw(BigDecimal(amount))
            }
        }
        account.assertState("10.00", "1500.00")
    }

    @Test
    fun `withdraw above 1,000,000,000 is rejected with IllegalArgumentException`() {
        val account = credit()

        assertFailsWith<IllegalArgumentException> {
            account.withdraw(BigDecimal("1000000000.01"))
        }
        account.assertState("0.00", "1500.00")
    }

    // --- credit: insufficient funds ---

    @Test
    fun `withdraw of exactly balance plus limit is allowed`() {
        val account = credit("100")

        account.withdraw(BigDecimal("1600"))

        account.assertState("0.00", "0.00")
    }

    @Test
    fun `withdraw one cent above balance plus limit throws and changes nothing`() {
        val account = credit("100")

        assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("1600.01"))
        }
        account.assertState("100.00", "1500.00")
    }

    @Test
    fun `withdraw after limit is exhausted throws and changes nothing`() {
        val account = credit()
        account.withdraw(BigDecimal("1500"))

        assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("0.01"))
        }
        account.assertState("0.00", "0.00")
    }

    @Test
    fun `InsufficientFundsException reports requested amount as is`() {
        val account = credit("50")

        val error = assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("2000"))
        }

        assertEquals("ACC-1", error.accountId)
        assertEquals(BigDecimal("2000"), error.requested)
    }

    @Test
    fun `InsufficientFundsException reports balance plus limit as available`() {
        val account = credit("50")

        val error = assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("2000"))
        }

        assertEquals(BigDecimal("1550.00"), error.available)
    }

    @Test
    fun `InsufficientFundsException message uses requested amount and total available`() {
        val account = credit("50")

        val error = assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("2000"))
        }

        assertEquals(
            "Insufficient funds on account ACC-1: requested 2000, available 1550.00",
            error.message
        )
    }

    @Test
    fun `InsufficientFundsException after partial use of limit reports remaining limit`() {
        val account = credit()
        account.withdraw(BigDecimal("1000")) // limit left: 500.00

        val error = assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("600"))
        }

        assertEquals(BigDecimal("600"), error.requested)
        assertEquals(BigDecimal("500.00"), error.available)
    }

    // --- credit: repaying used credit ---

    @Test
    fun `deposit after using credit restores the spending limit first`() {
        val account = credit()
        account.withdraw(BigDecimal("100")) // limit: 1400.00

        account.deposit(BigDecimal("100"))

        account.assertState("0.00", "1500.00")
    }

    @Test
    fun `deposit larger than debt restores limit and puts the rest on balance`() {
        val account = credit()
        account.withdraw(BigDecimal("100")) // limit: 1400.00

        account.deposit(BigDecimal("150"))

        account.assertState("50.00", "1500.00")
    }

    @Test
    fun `money cannot exceed initial limit after repay and withdraw cycle`() {
        val account = credit()
        account.withdraw(BigDecimal("1500")) // limit: 0.00
        account.deposit(BigDecimal("1500"))  // debt repaid

        // after repaying the debt the client again has exactly 1500 available, not more
        account.withdraw(BigDecimal("1500"))

        assertFailsWith<InsufficientFundsException> {
            account.withdraw(BigDecimal("0.01"))
        }
    }
}
