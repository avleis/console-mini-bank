package org.example

import org.example.exception.AccountNotFoundException
import org.example.exception.InsufficientFundsException
import org.example.model.AccountType
import org.example.service.Bank
import org.example.ui.ConsoleMenu
import org.example.ui.readAmount
import org.example.ui.readText
import org.example.ui.readTypeAccount

val menuOption = listOf(
    "Open account",
    "Deposit",
    "Withdraw",
    "Transfer",
    "Balance",
    "Transaction history",
    "Apply interest",
    "List accounts"
)

fun main() {
    val bank = Bank()
    val mainMenu = ConsoleMenu("───── Console Bank ─────", menuOption)

    while (true) {
        val input = mainMenu.choose()
        if (input == mainMenu.exitOption) {
            println("Goodbye!")
            return
        }

        try {
            when (input) {
                "Open account" -> {
                    val type = readTypeAccount()
                    val owner = readText("Enter your owner name: ")
                    val id = bank.openAccount(type, owner)
                    println("Opened $type account $id for $owner")
                }

                "Deposit" -> {
                    val id = readText("Account ID: ")
                    bank.deposit(id, readAmount())
                    println("Done. Balance of $id: ${bank.balanceOf(id)}")
                }

                "Withdraw" -> {
                    val id = readText("Account ID: ")
                    bank.withdraw(id, readAmount())
                    println("Done. Balance of $id: ${bank.balanceOf(id)}")
                }

                "Transfer" -> {
                    val fromId = readText("From account ID: ")
                    val toId = readText("To account ID: ")
                    val amount = readAmount()
                    bank.transfer(fromId, toId, amount)
                    println("Done. From: $fromId. Amount: $amount -> $toId: ${bank.balanceOf(toId)}")
                }

                "Balance" -> {
                    val id = readText("Account ID: ")
                    println("Balance of $id: ${bank.balanceOf(id)}")
                }

                "Transaction history" -> {
                    val id = readText("Account ID: ")
                    val history = bank.getTransactionHistory(id)
                    if (history.isEmpty()) println("No transactions for $id")
                    else history.forEach { println(bank.describe(it)) }
                }

                "Apply interest" -> {
                    bank.applyInterestToAll()
                    println("Interest applied to all savings accounts.")
                }

                "List accounts" -> println(bank)
            }
        } catch (e: InsufficientFundsException) {
            println(e.message)
        } catch (e: AccountNotFoundException) {
            println(e.message)
        } catch (e: IllegalArgumentException) {
            println("Error: ${e.message}")
        }

        mainMenu.pause()
    }
}
