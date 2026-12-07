package org.example

import java.math.BigDecimal

fun main() {
    val account = CheckingAccount("root")
    account.deposit(BigDecimal("100"))
    println(account)

    val negativeBalance = BigDecimal("-10")
    try {
        account.deposit(negativeBalance)
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
    println("Balance after $negativeBalance: ${account.balance}")

    account.withdraw(BigDecimal("50"))
    println("Balance: ${account.balance}")

    try {
        account.withdraw(BigDecimal("150"))
    } catch (e: InsufficientFundsException) {
        println(e.message)
    }
    println("Balance: ${account.balance}")

    val savingsAccount = SavingsAccount("root", BigDecimal("0.05"))
    savingsAccount.deposit(BigDecimal("100"))
    println(savingsAccount)

    savingsAccount.applyInterest()
    println(savingsAccount)
}