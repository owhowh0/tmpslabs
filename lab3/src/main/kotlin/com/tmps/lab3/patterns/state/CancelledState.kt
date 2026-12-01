package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.observer.OrderEvent

/**
 * Concrete State 6: Order cancelled.
 * Retains [previousState] so an undo/reopen command can cleanly restore the prior state.
 */
class CancelledState(
    val reason: String,
    private val previousState: OrderState
) : BaseOrderState() {
    override val name: String = "CANCELLED"

    override fun reopen(context: OrderLifecycle) {
        context.transitionTo(
            previousState,
            OrderEvent.StateReverted(
                orderId = context.order.id,
                stateName = previousState.name,
                fromStateName = name,
                actionDescription = "Cancellation '$reason' undone"
            )
        )
    }
}
