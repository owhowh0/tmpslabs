package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.observer.OrderEvent

/**
 * Concrete State 2: Payment cleared; order awaits warehouse packing.
 * Allows packing, payment refund (undo back to PENDING_PAYMENT), or cancellation.
 */
class PaidState : BaseOrderState() {
    override val name: String = "PAID"

    override fun pack(context: OrderLifecycle) {
        val nextState = PackedState()
        context.transitionTo(
            nextState,
            OrderEvent.OrderPacked(
                orderId = context.order.id,
                stateName = nextState.name,
                totalItems = context.order.totalQuantity
            )
        )
    }

    override fun refundPayment(context: OrderLifecycle) {
        context.lastCheckoutResult = null
        val nextState = PendingPaymentState()
        context.transitionTo(
            nextState,
            OrderEvent.StateReverted(
                orderId = context.order.id,
                stateName = nextState.name,
                fromStateName = name,
                actionDescription = "Payment refunded/voided"
            )
        )
    }

    override fun cancel(context: OrderLifecycle, reason: String) {
        require(reason.isNotBlank()) { "Cancellation reason must not be blank." }
        val nextState = CancelledState(reason = reason, previousState = this)
        context.transitionTo(
            nextState,
            OrderEvent.OrderCancelled(
                orderId = context.order.id,
                stateName = nextState.name,
                reason = "$reason (refund initiated)",
                previousStateName = name
            )
        )
    }
}
