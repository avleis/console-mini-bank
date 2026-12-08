package org.example.model

import org.example.exception.InsufficientFundsException
import java.math.BigDecimal
import java.math.RoundingMode

enum class AccountType { CHECKING, SAVINGS }

abstract class Account(val id: String, val owner: String) {
    var balance: BigDecimal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN)
        protected set

    private fun validateAmount(amount: BigDecimal) {
        if (amount <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Amount must be positive, got $amount")
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw IllegalArgumentException("Amount must have at most 2 decimal places, got $amount")
        }

        if (amount > BigDecimal("1000000000")) {
            throw IllegalArgumentException("Amount must be at most 1,000,000,000, got $amount")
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

    override fun toString() = "Owner: $owner, ID: $id, Balance: $balance"
}

class CheckingAccount(id: String, owner: String) : Account(id, owner)

class SavingsAccount(id: String, owner: String, val interestRate: BigDecimal) : Account(id, owner) {
    init {
        require(interestRate >= BigDecimal.ZERO) { "Interest rate must be non-negative, got $interestRate" }
    }

    fun applyInterest() {
        balance = (balance + balance * interestRate).setScale(2, RoundingMode.HALF_EVEN)
    }
}
