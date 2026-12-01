package com.tmps.lab3

import com.tmps.lab3.domain.Order
import com.tmps.lab3.domain.OrderBuilder
import com.tmps.lab3.patterns.command.CancelOrderCommand
import com.tmps.lab3.patterns.command.CheckoutOrderCommand
import com.tmps.lab3.patterns.command.DeliverOrderCommand
import com.tmps.lab3.patterns.command.OrderCommandInvoker
import com.tmps.lab3.patterns.command.PackOrderCommand
import com.tmps.lab3.patterns.command.ShipOrderCommand
import com.tmps.lab3.patterns.command.UpdatePriorityCommand
import com.tmps.lab3.patterns.decorator.PaymentResult
import com.tmps.lab3.patterns.facade.CheckoutFacade
import com.tmps.lab3.patterns.facade.CheckoutRequest
import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.state.OrderLifecycle

class CommandPatternTest {

    private class StubFacade : CheckoutFacade {
        override fun checkout(request: CheckoutRequest): CheckoutResponse = error("Unused")
        override fun checkoutOrder(order: Order, isWholesale: Boolean, targetCurrency: String): CheckoutResponse {
            val total = order.rawSubtotal * 1.20
            return CheckoutResponse.Success(
                order = order,
                originalTotal = total,
                originalCurrency = "MDL",
                chargedAmount = total,
                chargedCurrency = targetCurrency,
                exchangeRate = 1.0,
                paymentResult = PaymentResult.Success("CMD-TX-${order.id}", total, targetCurrency),
                receipt = "Stub"
            )
        }
    }

    private fun newLifecycle(priority: Boolean = false): OrderLifecycle {
        val order = OrderBuilder()
            .withId(8001L)
            .withCustomer("Command Test Buyer")
            .addItem("Monitor Stand", 1, 500.0)
            .asPriority(priority)
            .build()
        return OrderLifecycle(initialOrder = order, checkoutFacade = StubFacade())
    }

    fun testExecutingAndUndoingCommandsRestoresOriginalState() {
        val lifecycle = newLifecycle(priority = false)
        val invoker = OrderCommandInvoker()

        // Priority toggle -> undo restores false
        invoker.executeNow(UpdatePriorityCommand(lifecycle, true))
        check(lifecycle.order.isPriority) { "Priority should be true after execute" }
        invoker.undoLast()
        check(!lifecycle.order.isPriority) { "Priority should revert to false after undo" }

        // Checkout -> undo refunds back to PENDING_PAYMENT
        invoker.executeNow(CheckoutOrderCommand(lifecycle))
        check(lifecycle.currentStateName == "PAID")
        invoker.undoLast()
        check(lifecycle.currentStateName == "PENDING_PAYMENT") { "Checkout undo must restore PENDING_PAYMENT" }

        // Cancel -> undo reopens back to PENDING_PAYMENT
        invoker.executeNow(CancelOrderCommand(lifecycle, "Mistake"))
        check(lifecycle.currentStateName == "CANCELLED")
        invoker.undoLast()
        check(lifecycle.currentStateName == "PENDING_PAYMENT") { "Cancel undo must restore PENDING_PAYMENT" }
    }

    fun testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder() {
        val lifecycle = newLifecycle()
        val invoker = OrderCommandInvoker()

        invoker.enqueue(UpdatePriorityCommand(lifecycle, true))
        invoker.enqueue(CheckoutOrderCommand(lifecycle))
        invoker.enqueue(PackOrderCommand(lifecycle))
        invoker.enqueue(ShipOrderCommand(lifecycle, "TRK-8001"))

        check(invoker.getQueuedCount() == 4) { "Expected 4 queued commands" }

        val processedCount = invoker.processQueue()
        check(processedCount == 4) { "Expected 4 processed commands" }
        check(invoker.getQueuedCount() == 0)
        check(lifecycle.currentStateName == "SHIPPED") { "Expected SHIPPED state after processing queue" }
        check(lifecycle.order.isPriority)

        // Rollback in reverse LIFO order: Ship -> Pack -> Checkout -> Priority
        invoker.undoLast()
        check(lifecycle.currentStateName == "PACKED") { "1st undo should restore PACKED" }
        invoker.undoLast()
        check(lifecycle.currentStateName == "PAID") { "2nd undo should restore PAID" }
        invoker.undoLast()
        check(lifecycle.currentStateName == "PENDING_PAYMENT") { "3rd undo should restore PENDING_PAYMENT" }
        invoker.undoLast()
        check(!lifecycle.order.isPriority) { "4th undo should restore priority=false" }
        check(invoker.undoLast() == null) { "Empty undo stack should return null" }
    }

    fun testIrreversibleDeliveryCommandCannotBeUndone() {
        val lifecycle = newLifecycle()
        val invoker = OrderCommandInvoker()

        invoker.executeNow(CheckoutOrderCommand(lifecycle))
        invoker.executeNow(PackOrderCommand(lifecycle))
        invoker.executeNow(ShipOrderCommand(lifecycle, "TRK-FINAL"))
        val deliverCmd = DeliverOrderCommand(lifecycle)
        invoker.executeNow(deliverCmd)

        check(lifecycle.currentStateName == "DELIVERED")
        check(!deliverCmd.canUndo) { "DeliverOrderCommand must report canUndo=false" }

        var undoThrew = false
        try {
            deliverCmd.undo()
        } catch (_: IllegalStateException) {
            undoThrew = true
        }
        check(undoThrew) { "Direct undo on DeliverOrderCommand must throw IllegalStateException" }
    }
}
