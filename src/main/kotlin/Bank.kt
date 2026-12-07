package org.example

import java.math.BigDecimal
import java.util.UUID

class Bank {
    private val accounts: MutableMap<String, Account> = mutableMapOf()
    private var nextId = 0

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
}