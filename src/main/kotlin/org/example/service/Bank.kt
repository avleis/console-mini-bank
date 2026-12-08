package org.example.service

import org.example.exception.AccountNotFoundException
import org.example.model.*
import java.math.BigDecimal

class Bank {
    private val accounts: MutableMap<String, Account> = mutableMapOf()
    private val transactions = mutableListOf<Transaction>()
    private var nextId = 1

    fun openAccount(type: AccountType, owner: String): String {
        // val id: String = UUID.randomUUID().toString().replace("-", "").take(8)
        val id = "ACC-${nextId++}"
        val account = when (type) {
            AccountType.CHECKING -> {
                CheckingAccount(id, owner)
            }

            AccountType.SAVINGS -> {
                SavingsAccount(id, owner, BigDecimal("0.05"))
            }

            AccountType.CREDIT -> {
                CreditAccount(id, owner)
            }
        }
        accounts[id] = account
        return id
    }

    private fun findAccount(id: String): Account = accounts[id] ?: throw AccountNotFoundException(id)

    fun balanceOf(id: String): String = findAccount(id).checkBalance()

    fun deposit(id: String, amount: BigDecimal) {
        findAccount(id).deposit(amount)
        transactions.add(Deposit(id, amount))
    }

    fun withdraw(id: String, amount: BigDecimal) {
        findAccount(id).withdraw(amount)
        transactions.add(Withdraw(id, amount))
    }

    fun transfer(fromId: String, toId: String, amount: BigDecimal) {
        if (fromId == toId) throw IllegalArgumentException("Cannot transfer to the same account $fromId")

        val from = findAccount(fromId)
        val to = findAccount(toId)
        from.withdraw(amount)
        to.deposit(amount)
        transactions.add(Transfer(fromId, toId, amount))
    }

    fun describe(transaction: Transaction): String =
        when (transaction) {
            is Deposit -> "Deposit ${transaction.accountId}: ${transaction.amount.setScale(2)}"
            is Withdraw -> "Withdraw ${transaction.accountId}: ${transaction.amount.setScale(2)}"
            is Transfer -> "Transfer from ${transaction.fromId} to ${transaction.toId}: ${transaction.amount.setScale(2)}"
        }

    fun getTransactionHistory(accountId: String): List<Transaction> {
        findAccount(accountId)

        return transactions.filter { transaction ->
            when (transaction) {
                is Deposit -> transaction.accountId == accountId
                is Withdraw -> transaction.accountId == accountId
                is Transfer -> transaction.fromId == accountId || transaction.toId == accountId
            }
        }
    }

    fun applyInterestToAll() {
        accounts.values
            .filterIsInstance<SavingsAccount>()
            .forEach { it.applyInterest() }
    }

    override fun toString(): String {
        if (accounts.isEmpty()) return "Currently, there are no open accounts."

        return accounts.values.joinToString(
            separator = "\n",
            prefix = "Bank accounts:\n"
        )
    }
}
