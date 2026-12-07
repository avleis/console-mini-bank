package org.example

import java.math.BigDecimal
import java.math.RoundingMode

abstract class Account (val id: String, val owner: String){
    var balance: BigDecimal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN)
        private set

    override fun toString() = "$owner id: $id balance: $balance:"

    fun deposit(amount: BigDecimal) {
        if (amount <= BigDecimal.ZERO) {
            throw IllegalArgumentException("Amount must be positive, got $amount")
        }
        balance = (balance + amount).setScale(2, RoundingMode.HALF_EVEN)
    }
}

class CheckingAccount(id: String, owner: String) : Account(id, owner)

fun main() {
    val account = CheckingAccount("Account ID", owner = "Account ID")
    println(account)

    account.deposit(BigDecimal("0.10"))
    account.deposit(BigDecimal("0.20"))
    println("Balance: ${account.balance}")

    try {
        account.deposit(BigDecimal("-5"))
    } catch (e: IllegalArgumentException) {
        println("Error: ${e.message}")
    }
    println("Balance after -5: ${account.balance}")
}