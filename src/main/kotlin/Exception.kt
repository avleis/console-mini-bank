package org.example

import java.math.BigDecimal

class InsufficientFundsException(
    val accountId: String,
    val requested: BigDecimal,
    val available: BigDecimal
) : Exception("Insufficient funds in the account $accountId: requested $requested, available $available")