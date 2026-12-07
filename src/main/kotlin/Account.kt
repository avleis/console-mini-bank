package org.example

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

abstract class Account (val id: String, val owner: String) {
    // val id: String = UUID.randomUUID().toString().replace("-", "").take(8)

    var balance: BigDecimal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN)
        protected set

    override fun toString() = "Owner: $owner\nID: $id\nBalance: $balance"

    private fun validateAmount(amount: BigDecimal) {
        if (amount <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Amount must be positive, got $amount")
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw IllegalArgumentException("Amount must have at most 2 decimal places, got $amount")
        }
    }

    fun deposit(amount: BigDecimal) {
        validateAmount(amount)
        balance = (balance + amount).setScale(2, RoundingMode.HALF_EVEN)
    }

    fun withdraw(amount: BigDecimal) {
        validateAmount(amount)

        if (amount > balance) {
            throw InsufficientFundsException(
                accountId = id,
                requested = amount,
                available = balance
            )
        }

        balance = (balance - amount).setScale(2, RoundingMode.HALF_EVEN)
    }
}

class CheckingAccount(id: String, owner: String) : Account(id, owner)

class SavingsAccount(id: String, owner: String, val interestRate: BigDecimal) : Account(id, owner) {
    init { require(interestRate >= BigDecimal.ZERO) }
    fun applyInterest() {
        balance = (balance + balance * interestRate).setScale(2, RoundingMode.HALF_EVEN)
    }
}
