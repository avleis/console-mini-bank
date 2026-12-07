package org.example

import java.math.BigDecimal
import java.math.RoundingMode

abstract class Account (val id: String, val owner: String){
    var balance: BigDecimal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN)
        private set

    override fun toString() = "$owner id: $id balance: $balance:"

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
                requested = amount.toString(),
                available = balance
            )
        }

        balance = (balance - amount).setScale(2, RoundingMode.HALF_EVEN)
    }
}
