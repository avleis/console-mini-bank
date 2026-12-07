package org.example.ui

import java.math.BigDecimal
import kotlin.system.exitProcess
import org.example.model.AccountType

fun readText(prompt: String): String {
    while (true) {
        print(prompt)
        val text = readLineOrExit().trim()
        if (text.isNotEmpty()) return text
        println("Value must not be empty.")
    }
}

fun readAmount(): BigDecimal =
    readText("Amount: ").replace(',', '.').toBigDecimalOrNull()
        ?: throw IllegalArgumentException("Amount must be a number")


fun readTypeAccount(): AccountType {
    AccountType.entries.forEachIndexed { index, type -> println("${index + 1} - $type") }

    return AccountType.entries.getOrNull((readText("Account type: ").toIntOrNull() ?: 0) - 1)
        ?: throw IllegalArgumentException("Unknown account type")
}

fun readLineOrExit(): String =
    readlnOrNull() ?: run {
        println("\nInput closed. Goodbye!")
        exitProcess(0)
    }