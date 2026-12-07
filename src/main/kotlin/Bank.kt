package org.example

import java.math.BigDecimal
import java.time.temporal.TemporalAmount
import java.util.UUID

class Bank {
    private val accounts: MutableMap<String, Account> = mutableMapOf()
    private var nextId = 1

    fun openAccount(type: AccountType, owner: String): String {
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

    fun balanceOf(id: String) : BigDecimal = findAccount(id).balance

    fun depositOf(id: String, amount: BigDecimal) = findAccount(id).deposit(amount)

    fun withdrawOf(id: String, amount: BigDecimal) = findAccount(id).withdraw(amount)
}