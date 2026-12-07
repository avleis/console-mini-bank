package org.example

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
        }
        accounts[id] = account
        return id
    }

    private fun findAccount(id: String): Account = accounts[id] ?: throw AccountNotFoundException(id)

    fun balanceOf(id: String): BigDecimal = findAccount(id).balance

    fun deposit(id: String, amount: BigDecimal) {
        findAccount(id).deposit(amount)
        transactions.add(Deposit(id, amount))
    }

    fun withdraw(id: String, amount: BigDecimal) {
        findAccount(id).withdraw(amount)
        transactions.add(Withdraw(id, amount))
    }

    fun transfer(fromId: String, toId: String, amount: BigDecimal) {
        if (fromId == toId) throw IllegalArgumentException("fromId $fromId does not match toId $toId")

        if (balanceOf(fromId) >= amount) {
            findAccount(fromId).withdraw(amount)
            findAccount(toId).deposit(amount)
            transactions.add(Transfer(fromId, toId, amount))
        }
    }

    fun allTransactions(): List<Transaction> = transactions.toList()

    override fun toString(): String {
        if (accounts.isEmpty()) return "Bank(accounts=empty)"

        return accounts.values.joinToString(
            separator = "\n",
            prefix = "Bank accounts:\n"
        )
    }
}
