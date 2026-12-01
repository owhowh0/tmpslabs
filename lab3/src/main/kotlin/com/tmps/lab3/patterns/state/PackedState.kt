package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.observer.OrderEvent

/**
 * Concrete State 3: Order packed at warehouse; ready for courier dispatch.
 * Allows shipping with tracking number, unpacking back to PAID, or cancellation.
 */
class PackedState : BaseOrderState() {
    override val name: String = "PACKED"

    override fun ship(context: OrderLifecycle, trackingNumber: String) {
        require(trackingNumber.isNotBlank()) { "Tracking number is required to ship an order." }
        val nextState = ShippedState(trackingNumber = trackingNumber.trim())
        context.transitionTo(
            nextState,
            OrderEvent.OrderShipped(
                orderId = context.order.id,
                stateName = nextState.name,
                trackingNumber = nextState.trackingNumber,
                shippingAddress = context.order.shippingAddress
            )
        )
    }

    override fun unpack(context: OrderLifecycle) {
        val nextState = PaidState()
        context.transitionTo(
            nextState,
            OrderEvent.StateReverted(
                orderId = context.order.id,
                stateName = nextState.name,
                fromStateName = name,
                actionDescription = "Order unpacked back to warehouse queue"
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
                reason = "$reason (items restocked, refund initiated)",
                previousStateName = name
            )
        )
    }
}
