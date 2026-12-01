package com.tmps.lab3.patterns.decorator

/**
 * Concrete Decorator:
 * Enforces transaction ceilings and AML identity screening before delegating.
 */
class FraudDetectionPaymentDecorator(
    wrapped: PaymentProcessor,
    private val maxTransactionLimit: Double = 50_000.0,
    private val blacklistedKeywords: Set<String> = setOf("FRAUD", "BLOCKED", "SUSPICIOUS")
) : PaymentDecorator(wrapped) {

    override fun processPayment(
        orderId: Long,
        customerName: String,
        amount: Double,
        currency: String
    ): PaymentResult {
        if (amount > maxTransactionLimit) {
            return PaymentResult.Failure(
                errorCode = "FRAUD_LIMIT_EXCEEDED",
                reason = "Transaction amount ${"%.2f".format(amount)} $currency exceeds safety ceiling of ${"%.2f".format(maxTransactionLimit)} $currency"
            )
        }

        if (blacklistedKeywords.any { customerName.contains(it, ignoreCase = true) }) {
            return PaymentResult.Failure(
                errorCode = "FRAUD_SUSPICIOUS_IDENTITY",
                reason = "Risk alert: customer name '$customerName' triggered AML security screening"
            )
        }

        return super.processPayment(orderId, customerName, amount, currency)
    }
}
