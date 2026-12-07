package org.example

import java.math.BigDecimal

fun main() {
    val bank = Bank()
    println(bank.openAccount(AccountType.CHECKING, "Anya"))  // ACC-1
    println(bank.openAccount(AccountType.SAVINGS, "Borya"))  // ACC-2
    println(bank)

    println(bank.balanceOf("ACC-1")) // 0
    bank.deposit("ACC-1", BigDecimal("100"))
    println(bank.balanceOf("ACC-1")) // Balance 100
    bank.withdraw("ACC-1", BigDecimal("50"))
    println(bank.balanceOf("ACC-1")) // Balance 50

    try {
        bank.withdraw("ACC-1", BigDecimal("150"))
    } catch (e: InsufficientFundsException) {
        println(e.message)
    }

    println("------------------------------")
    bank.getTransactionHistory("ACC-1").forEach { println(bank.describe(it)) }
    println("------------------------------")

    bank.transfer("ACC-1", "ACC-2", BigDecimal("50"))
    try {
        bank.transfer("ACC-1", "ACC-2", BigDecimal("50"))
    } catch (e: InsufficientFundsException) {
        println(e.message)

    }
    bank.deposit("ACC-1", BigDecimal("50"))
    bank.withdraw("ACC-1", BigDecimal("20"))

    println("------------------------------")
    bank.getTransactionHistory("ACC-1").forEach { println(bank.describe(it)) }
    println("------------------------------")

    bank.applyInterestToAll()
    println(bank.balanceOf("ACC-1"))
    println(bank.balanceOf("ACC-2"))
}
