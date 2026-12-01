package com.tmps.lab3.patterns.facade

import com.tmps.lab3.domain.Order

/**
 * Facade Pattern Interface (Reused & extended from Lab 2):
 * Hides multi-subsystem checkout mechanics (Builder, Factory, Currency Adapter,
 * Decorated PaymentProcessor, ReceiptPrinter) behind a unified contract.
 */
interface CheckoutFacade {
    fun checkout(request: CheckoutRequest): CheckoutResponse
    fun checkoutOrder(
        order: Order,
        isWholesale: Boolean = false,
        targetCurrency: String = "MDL"
    ): CheckoutResponse
}
