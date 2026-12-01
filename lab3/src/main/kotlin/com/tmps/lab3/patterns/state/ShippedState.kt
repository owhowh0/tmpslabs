package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.observer.OrderEvent

/**
 * Concrete State 4: Package in transit with carrier.
 * Allows delivery confirmation or shipment recall (undo back to PACKED); forbids cancellation.
 */
class ShippedState(
    val trackingNumber: String
) : BaseOrderState() {
    override val name: String = "SHIPPED"

    override fun deliver(context: OrderLifecycle) {
        val nextState = DeliveredState()
        context.transitionTo(
            nextState,
            OrderEvent.OrderDelivered(
                orderId = context.order.id,
                stateName = nextState.name
            )
        )
    }

    override fun recallShipment(context: OrderLifecycle) {
        val nextState = PackedState()
        context.transitionTo(
            nextState,
            OrderEvent.StateReverted(
                orderId = context.order.id,
                stateName = nextState.name,
                fromStateName = name,
                actionDescription = "Shipment $trackingNumber recalled before courier departure"
            )
        )
    }
}
