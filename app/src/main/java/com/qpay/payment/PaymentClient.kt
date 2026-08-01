package com.qpay.payment

sealed interface PaymentResult {
    data class Success(val transactionId: String) : PaymentResult
    data class Declined(val code: String) : PaymentResult
    data class NetworkError(val cause: Throwable) : PaymentResult
}

interface PaymentClient {
    suspend fun charge(
        amountMinor: Long,
        currency: String,
        paymentToken: String,
    ): PaymentResult
}
