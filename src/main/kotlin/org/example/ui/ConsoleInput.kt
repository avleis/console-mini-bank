package org.example.ui

import java.math.BigDecimal

public fun readText(prompt: String): String {
    while (true) {
        print(prompt)
        val text = readln().trim()
        if (text.isNotEmpty()) return text
        println("Value must not be empty.")
    }
}

public fun readAmount(): BigDecimal =
    readText("Amount: ").replace(',', '.').toBigDecimalOrNull()
        ?: throw IllegalArgumentException("Amount must be a number")