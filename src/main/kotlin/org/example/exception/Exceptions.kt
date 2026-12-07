package org.example.exception

import java.math.BigDecimal

class InsufficientFundsException(
    val accountId: String,
    val requested: BigDecimal,
    val available: BigDecimal
) : Exception("Insufficient funds on account $accountId: requested $requested, available $available")

class AccountNotFoundException(val accountId: String) : Exception("Account $accountId not found")