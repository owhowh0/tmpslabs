package com.tmps.lab3

import com.tmps.lab3.domain.OrderBuilder
import com.tmps.lab3.domain.RetailCheckoutFactory
import com.tmps.lab3.domain.WholesaleCheckoutFactory
import com.tmps.lab3.patterns.adapter.CurrencyConverter
import com.tmps.lab3.patterns.command.CheckoutOrderCommand
import com.tmps.lab3.patterns.command.OrderCommandInvoker
import com.tmps.lab3.patterns.command.PackOrderCommand
import com.tmps.lab3.patterns.command.ShipOrderCommand
import com.tmps.lab3.patterns.decorator.AuditLoggingPaymentDecorator
import com.tmps.lab3.patterns.decorator.FraudDetectionPaymentDecorator
import com.tmps.lab3.patterns.decorator.StandardPaymentProcessor
import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.facade.StoreCheckoutFacade
import com.tmps.lab3.patterns.observer.AnalyticsMetricsObserver
import com.tmps.lab3.patterns.observer.CustomerNotificationObserver
import com.tmps.lab3.patterns.observer.WarehouseDispatchObserver
import com.tmps.lab3.patterns.state.OrderLifecycle

class IntegrationFlowTest {

    private class DeterministicEurConverter : CurrencyConverter {
        override fun getExchangeRate(fromCurrency: String, toCurrency: String): Double =
            if (fromCurrency == toCurrency) 1.0 else 0.05

        override fun convert(amount: Double, fromCurrency: String, toCurrency: String): Double =
            if (fromCurrency == toCurrency) amount else amount * 0.05
    }

    private fun buildFacade(maxLimit: Double = 5_000.0, auditLog: MutableList<String>): StoreCheckoutFacade {
        val processor = FraudDetectionPaymentDecorator(
            wrapped = AuditLoggingPaymentDecorator(
                wrapped = StandardPaymentProcessor(),
                logSink = { auditLog.add(it) }
            ),
            maxTransactionLimit = maxLimit
        )
        return StoreCheckoutFacade(
            paymentProcessor = processor,
            currencyConverter = DeterministicEurConverter(),
            retailFactory = RetailCheckoutFactory(receiptSink = { /* suppress test stdout */ }),
            wholesaleFactory = WholesaleCheckoutFactory(receiptSink = { /* suppress test stdout */ })
        )
    }

    fun testFullCrossLabInteractionCommandFacadeAdapterDecoratorStateObserver() {
        val auditLogs = mutableListOf<String>()
        val facade = buildFacade(auditLog = auditLogs)

        // Creational Builder
        val order = OrderBuilder()
            .withId(9501L)
            .withCustomer("Integration Tester")
            .addItem("SSD 1TB", 2, 1000.0) // 2000 MDL -> +20% VAT = 2400 MDL -> 120 EUR
            .withShippingAddress("Chisinau")
            .build()

        // Behavioral State + Subject
        val lifecycle = OrderLifecycle(
            initialOrder = order,
            isWholesale = false,
            targetCurrency = "EUR",
            checkoutFacade = facade
        )

        val customerMessages = mutableListOf<String>()
        val warehouseMessages = mutableListOf<String>()
        val customerObserver = CustomerNotificationObserver { customerMessages.add(it) }
        val warehouseObserver = WarehouseDispatchObserver { warehouseMessages.add(it) }
        val analytics = AnalyticsMetricsObserver()

        lifecycle.subscribe(customerObserver)
        lifecycle.subscribe(warehouseObserver)
        lifecycle.subscribe(analytics)

        // Behavioral Command pipeline
        val invoker = OrderCommandInvoker()
        val checkoutCmd = CheckoutOrderCommand(lifecycle)
        invoker.enqueue(checkoutCmd)
        invoker.enqueue(PackOrderCommand(lifecycle))
        invoker.enqueue(ShipOrderCommand(lifecycle, "TRK-INT-9501"))
        invoker.processQueue()

        // Verify Lab 2 Structural response
        val response = checkoutCmd.lastResponse
        check(response is CheckoutResponse.Success) { "Expected checkout success" }
        check(kotlin.math.abs(response.chargedAmount - 120.0) < 0.001) { "Expected 120.0 EUR charged" }
        check(auditLogs.size == 2) { "Expected AuditLoggingPaymentDecorator to record 2 logs" }

        // Verify Lab 3 State + Observer outcomes
        check(lifecycle.currentStateName == "SHIPPED") { "Expected final state SHIPPED" }
        check(customerObserver.sentMessages.size == 3) { "Expected 3 customer alerts (Paid, Packed, Shipped)" }
        check(warehouseObserver.shippedTracking[9501L] == "TRK-INT-9501")
        check(analytics.paidOrdersCount == 1 && kotlin.math.abs(analytics.totalBaseRevenueMdl - 2400.0) < 0.001)
    }

    fun testFraudRejectionKeepsPendingStateAndNotifiesObservers() {
        val auditLogs = mutableListOf<String>()
        val facade = buildFacade(maxLimit = 100.0, auditLog = auditLogs) // Ceiling 100 EUR

        val order = OrderBuilder()
            .withId(9502L)
            .withCustomer("High Value Buyer")
            .addItem("Workstation GPU", 1, 5000.0) // 6000 MDL -> 300 EUR > 100 EUR ceiling
            .build()

        val lifecycle = OrderLifecycle(
            initialOrder = order,
            isWholesale = false,
            targetCurrency = "EUR",
            checkoutFacade = facade
        )
        val analytics = AnalyticsMetricsObserver()
        val customerMessages = mutableListOf<String>()
        lifecycle.subscribe(analytics)
        lifecycle.subscribe(CustomerNotificationObserver { customerMessages.add(it) })

        val invoker = OrderCommandInvoker()
        val checkoutCmd = CheckoutOrderCommand(lifecycle)
        invoker.executeNow(checkoutCmd)

        check(checkoutCmd.lastResponse is CheckoutResponse.Failed) { "Expected fraud ceiling rejection" }
        check(!checkoutCmd.canUndo) { "Failed checkout command must not be undoable" }
        check(invoker.getUndoStackSize() == 0) { "Failed checkout must not enter undo stack" }
        check(lifecycle.currentStateName == "PENDING_PAYMENT") { "State must stay PENDING_PAYMENT" }
        check(analytics.failedPaymentsCount == 1 && analytics.paidOrdersCount == 0)
        check(customerMessages.any { it.contains("FRAUD_LIMIT_EXCEEDED") })
    }
}
