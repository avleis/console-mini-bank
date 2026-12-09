package org.example.model

import org.example.exception.InsufficientFundsException
import java.math.BigDecimal
import java.math.RoundingMode

enum class AccountType { CHECKING, SAVINGS, CREDIT }

abstract class Account(val id: String, val owner: String, val type: AccountType) {
    var balance: BigDecimal = BigDecimal.ZERO.toMoney()
        protected set

    protected fun validateAmount(amount: BigDecimal) {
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

    open fun checkBalance(): String {
        return "$balance"
    }

    open fun deposit(amount: BigDecimal) {
        validateAmount(amount)
        balance = (balance + amount).toMoney()
    }

    open fun withdraw(amount: BigDecimal) {
        validateAmount(amount)

        if (amount > balance) {
            throw InsufficientFundsException(
                accountId = id,
                requested = amount,
                available = balance
            )
        }

        balance = (balance - amount).toMoney()
    }

    protected fun BigDecimal.toMoney(): BigDecimal =
        this.setScale(2, RoundingMode.HALF_EVEN)

    override fun toString() = "Owner: $owner, Type: $type, ID: $id, Balance: $balance"
}

class CheckingAccount(id: String, owner: String, type: AccountType = AccountType.CHECKING) : Account(id, owner, type)

class SavingsAccount(id: String, owner: String, val interestRate: BigDecimal, type: AccountType = AccountType.SAVINGS) :
    Account(id, owner, type) {
    init {
        require(interestRate >= BigDecimal.ZERO) { "Interest rate must be non-negative, got $interestRate" }
    }

    fun applyInterest() {
        balance = (balance + balance * interestRate).toMoney()
    }
}

class CreditAccount(
    id: String,
    owner: String,
    type: AccountType = AccountType.CREDIT,
    creditLimit: BigDecimal = BigDecimal("1500")
) : Account(id, owner, type) {
    val creditLimit = creditLimit.toMoney()

    var spendingLimit: BigDecimal = creditLimit
        private set

    override fun checkBalance(): String {
        return "$balance and Spending limit: ${spendingLimit.toMoney()}"
    }

    override fun deposit(amount: BigDecimal) {
        validateAmount(amount)

        val debt = creditLimit - spendingLimit
        val repayment = amount.min(debt)

        spendingLimit = (spendingLimit + repayment).toMoney()
        balance = (balance + amount - repayment).toMoney()
    }

    override fun withdraw(amount: BigDecimal) {
        validateAmount(amount)

        val totalAvailable = (balance + spendingLimit).toMoney()

        if (amount > totalAvailable) {
            throw InsufficientFundsException(
                accountId = id,
                requested = amount,
                available = balance + spendingLimit
            )
        }

        if (balance >= amount) {
            balance = (balance - amount).toMoney()
        } else {
            val remainingAmount = amount - balance
            balance = BigDecimal.ZERO.toMoney()
            spendingLimit = (spendingLimit - remainingAmount).toMoney()
        }
    }
}
