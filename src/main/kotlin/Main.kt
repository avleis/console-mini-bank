package org.example

import java.math.BigDecimal

fun main() {
    val bank = Bank()
    println(bank.openAccount(AccountType.CHECKING, "Anya"))  // ACC-1
    println(bank.openAccount(AccountType.SAVINGS, "Borya"))  // ACC-2
    println(bank)

    println(bank.balanceOf("ACC-1"))
    bank.depositOf("ACC-1", BigDecimal("100"))
    println(bank.balanceOf("ACC-1"))
    bank.withdrawOf("ACC-1", BigDecimal("50"))
    println(bank.balanceOf("ACC-1"))

    try {
        bank.withdrawOf("ACC-1", BigDecimal("150"))
    } catch (e: InsufficientFundsException) {
        println(e.message)
    }

    println(bank.allTransactions())
}
