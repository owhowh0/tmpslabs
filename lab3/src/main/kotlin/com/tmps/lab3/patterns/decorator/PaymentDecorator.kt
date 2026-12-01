package com.tmps.lab3.patterns.decorator

/**
 * Base Decorator wrapping a [PaymentProcessor].
 */
abstract class PaymentDecorator(
    protected val wrapped: PaymentProcessor
) : PaymentProcessor {

    override fun processPayment(
        orderId: Long,
        customerName: String,
        amount: Double,
        currency: String
    ): PaymentResult {
        return wrapped.processPayment(orderId, customerName, amount, currency)
    }
}
