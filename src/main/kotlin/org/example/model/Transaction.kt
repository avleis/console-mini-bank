package org.example.model

import java.math.BigDecimal
import java.time.Instant

sealed class Transaction {
    abstract val amount: BigDecimal
    val timestamp: Instant = Instant.now()
}

data class Deposit(val accountId: String, override val amount: BigDecimal) : Transaction()
data class Withdraw(val accountId: String, override val amount: BigDecimal) : Transaction()
data class Transfer(val fromId: String, val toId: String, override val amount: BigDecimal) : Transaction()