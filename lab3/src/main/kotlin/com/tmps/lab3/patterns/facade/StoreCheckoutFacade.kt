package com.tmps.lab3.patterns.facade

import com.tmps.lab3.domain.CheckoutConfig
import com.tmps.lab3.domain.CheckoutFactory
import com.tmps.lab3.domain.Order
import com.tmps.lab3.domain.OrderBuilder
import com.tmps.lab3.domain.RetailCheckoutFactory
import com.tmps.lab3.domain.WholesaleCheckoutFactory
import com.tmps.lab3.patterns.adapter.CurrencyConverter
import com.tmps.lab3.patterns.decorator.PaymentProcessor
import com.tmps.lab3.patterns.decorator.PaymentResult

/**
 * Facade Pattern Implementation (Reused & extended from Lab 2):
 * Coordinates OrderBuilder, CheckoutFactory, CurrencyConverter (Adapter),
 * and PaymentProcessor (Decorator pipeline) without embedding business rules.
 */
class StoreCheckoutFacade(
    private val paymentProcessor: PaymentProcessor,
    private val currencyConverter: CurrencyConverter,
    private val retailFactory: CheckoutFactory = RetailCheckoutFactory(),
    private val wholesaleFactory: CheckoutFactory = WholesaleCheckoutFactory()
) : CheckoutFacade {

    override fun checkout(request: CheckoutRequest): CheckoutResponse {
        val builder = OrderBuilder()
            .withCustomer(request.customerName)
            .withShippingAddress(request.shippingAddress)
            .asPriority(request.isPriority)

        for (item in request.items) {
            builder.addItem(item.name, item.quantity, item.unitPrice)
        }
        val order = builder.build()
        return checkoutOrder(order, request.isWholesale, request.targetCurrency)
    }

    override fun checkoutOrder(
        order: Order,
        isWholesale: Boolean,
        targetCurrency: String
    ): CheckoutResponse {
        val factory = if (isWholesale) wholesaleFactory else retailFactory
        val pricingStrategy = factory.createPricingStrategy()
        val baseTotal = pricingStrategy.calculateTotal(order)
        val baseCurrency = CheckoutConfig.defaultCurrency
        val resolvedTarget = targetCurrency.uppercase().trim()

        val exchangeRate = if (resolvedTarget == baseCurrency) 1.0 else currencyConverter.getExchangeRate(baseCurrency, resolvedTarget)
        val finalAmountToCharge = if (resolvedTarget == baseCurrency) baseTotal else currencyConverter.convert(baseTotal, baseCurrency, resolvedTarget)

        val paymentResult = paymentProcessor.processPayment(
            orderId = order.id,
            customerName = order.customerName,
            amount = finalAmountToCharge,
            currency = resolvedTarget
        )

        return when (paymentResult) {
            is PaymentResult.Success -> {
                val printer = factory.createReceiptPrinter()
                val receipt = printer.print(order, baseTotal)
                CheckoutResponse.Success(
                    order = order,
                    originalTotal = baseTotal,
                    originalCurrency = baseCurrency,
                    chargedAmount = finalAmountToCharge,
                    chargedCurrency = resolvedTarget,
                    exchangeRate = exchangeRate,
                    paymentResult = paymentResult,
                    receipt = receipt
                )
            }
            is PaymentResult.Failure -> {
                CheckoutResponse.Failed(
                    order = order,
                    totalAmount = finalAmountToCharge,
                    currency = resolvedTarget,
                    paymentResult = paymentResult
                )
            }
        }
    }
}
