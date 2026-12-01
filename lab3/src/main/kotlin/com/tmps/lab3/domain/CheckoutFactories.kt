package com.tmps.lab3.domain

/**
 * Concrete Factory for standard consumer retail transactions.
 */
class RetailCheckoutFactory(
    private val receiptSink: (String) -> Unit = { kotlin.io.print(it) }
) : CheckoutFactory {
    override fun createPricingStrategy(): PricingStrategy = StandardPricingStrategy()
    override fun createReceiptPrinter(): ReceiptPrinter = StandardReceiptPrinter(outputSink = receiptSink)
}

/**
 * Concrete Factory for B2B wholesale transactions with bulk volume incentives.
 */
class WholesaleCheckoutFactory(
    private val receiptSink: (String) -> Unit = { kotlin.io.print(it) }
) : CheckoutFactory {
    override fun createPricingStrategy(): PricingStrategy = BulkDiscountPricingStrategy()
    override fun createReceiptPrinter(): ReceiptPrinter = WholesaleReceiptPrinter(outputSink = receiptSink)
}
