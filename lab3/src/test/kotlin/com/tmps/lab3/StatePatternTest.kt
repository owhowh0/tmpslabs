package com.tmps.lab3

import com.tmps.lab3.domain.Order
import com.tmps.lab3.domain.OrderBuilder
import com.tmps.lab3.patterns.adapter.CurrencyConverter
import com.tmps.lab3.patterns.decorator.PaymentProcessor
import com.tmps.lab3.patterns.decorator.PaymentResult
import com.tmps.lab3.patterns.facade.CheckoutFacade
import com.tmps.lab3.patterns.facade.CheckoutRequest
import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.state.OrderLifecycle

class StatePatternTest {

    private class StubCheckoutFacade(
        private val shouldSucceed: Boolean = true
    ) : CheckoutFacade {
        override fun checkout(request: CheckoutRequest): CheckoutResponse {
            error("Not expected in State unit tests")
        }

        override fun checkoutOrder(order: Order, isWholesale: Boolean, targetCurrency: String): CheckoutResponse {
            val total = order.rawSubtotal * 1.20
            return if (shouldSucceed) {
                CheckoutResponse.Success(
                    order = order,
                    originalTotal = total,
                    originalCurrency = "MDL",
                    chargedAmount = total,
                    chargedCurrency = targetCurrency,
                    exchangeRate = 1.0,
                    paymentResult = PaymentResult.Success("STUB-TX-${order.id}", total, targetCurrency),
                    receipt = "Stub receipt"
                )
            } else {
                CheckoutResponse.Failed(
                    order = order,
                    totalAmount = total,
                    currency = targetCurrency,
                    paymentResult = PaymentResult.Failure("STUB_DECLINED", "Insufficient balance")
                )
            }
        }
    }

    private fun buildTestOrder(): Order {
        return OrderBuilder()
            .withId(9001L)
            .withCustomer("Test Client")
            .addItem("USB-C Hub", 2, 250.0)
            .withShippingAddress("Chisinau")
            .build()
    }

    fun testStateAllowsValidTransitionsFromPendingToDelivered() {
        val lifecycle = OrderLifecycle(
            initialOrder = buildTestOrder(),
            checkoutFacade = StubCheckoutFacade(shouldSucceed = true)
        )

        check(lifecycle.currentStateName == "PENDING_PAYMENT") { "Expected PENDING_PAYMENT, got ${lifecycle.currentStateName}" }

        lifecycle.pay()
        check(lifecycle.currentStateName == "PAID") { "Expected PAID after payment, got ${lifecycle.currentStateName}" }

        lifecycle.pack()
        check(lifecycle.currentStateName == "PACKED") { "Expected PACKED after pack, got ${lifecycle.currentStateName}" }

        lifecycle.ship("TRK-9001")
        check(lifecycle.currentStateName == "SHIPPED") { "Expected SHIPPED after ship, got ${lifecycle.currentStateName}" }

        lifecycle.deliver()
        check(lifecycle.currentStateName == "DELIVERED") { "Expected DELIVERED after deliver, got ${lifecycle.currentStateName}" }
    }

    fun testStateRejectsForbiddenTransitionsAcrossLifecycle() {
        val lifecycle = OrderLifecycle(
            initialOrder = buildTestOrder(),
            checkoutFacade = StubCheckoutFacade(shouldSucceed = true)
        )

        fun assertRejected(actionName: String, block: () -> Unit) {
            var threw = false
            try {
                block()
            } catch (_: IllegalStateException) {
                threw = true
            }
            check(threw) { "Expected IllegalStateException for forbidden action: $actionName in ${lifecycle.currentStateName}" }
        }

        // In PENDING_PAYMENT: cannot pack, ship, or deliver
        assertRejected("pack while PENDING_PAYMENT") { lifecycle.pack() }
        assertRejected("ship while PENDING_PAYMENT") { lifecycle.ship("TRK-1") }
        assertRejected("deliver while PENDING_PAYMENT") { lifecycle.deliver() }

        // Move to PAID: cannot ship directly or pay again
        lifecycle.pay()
        assertRejected("ship before pack") { lifecycle.ship("TRK-1") }
        assertRejected("pay twice") { lifecycle.pay() }

        // Move to PACKED -> SHIPPED: cannot cancel in transit
        lifecycle.pack()
        lifecycle.ship("TRK-9001")
        assertRejected("cancel while SHIPPED") { lifecycle.cancel("Too late") }

        // Move to DELIVERED: terminal state rejects everything
        lifecycle.deliver()
        assertRejected("cancel while DELIVERED") { lifecycle.cancel("Too late") }
        assertRejected("pack while DELIVERED") { lifecycle.pack() }
    }

    fun testStateReopenFromCancelledRestoresExactPriorState() {
        val lifecycle = OrderLifecycle(
            initialOrder = buildTestOrder(),
            checkoutFacade = StubCheckoutFacade(shouldSucceed = true)
        )

        lifecycle.pay()
        check(lifecycle.currentStateName == "PAID")

        lifecycle.cancel("Customer requested pause")
        check(lifecycle.currentStateName == "CANCELLED") { "Expected CANCELLED state" }

        lifecycle.reopenCancelled()
        check(lifecycle.currentStateName == "PAID") { "Expected reopen to restore PAID, got ${lifecycle.currentStateName}" }
    }
}
