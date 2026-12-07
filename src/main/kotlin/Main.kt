package org.example

import java.math.BigDecimal

class CheckingAccount(id: String, owner: String) : Account(id, owner)

fun main() {
    val account = CheckingAccount("Account ID", owner = "Account ID")
    println(account)

    account.deposit(BigDecimal("50"))
    account.deposit(BigDecimal("50"))
    println("Balance: ${account.balance}")

    try {
        account.deposit(BigDecimal("-10"))
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
    println("Balance after -5: ${account.balance}")

    account.withdraw(BigDecimal("50"))
    println("Balance: ${account.balance}")

    try {
        account.withdraw(BigDecimal("150"))
    } catch (e: InsufficientFundsException) {
        println(e.message)
    }
    println("Balance: ${account.balance}")
}