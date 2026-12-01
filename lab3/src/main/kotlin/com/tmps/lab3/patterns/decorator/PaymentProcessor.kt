package com.tmps.lab3.patterns.decorator

sealed class PaymentResult {
    data class Success(
        val transactionId: String,
        val amount: Double,
        val currency: String,
        val details: String = "Payment processed successfully"
    ) : PaymentResult()

    data class Failure(
        val errorCode: String,
        val reason: String
    ) : PaymentResult()
}

/**
 * Common Component abstraction for the Decorator pattern.
 */
interface PaymentProcessor {
    fun processPayment(
        orderId: Long,
        customerName: String,
        amount: Double,
        currency: String
    ): PaymentResult
}
