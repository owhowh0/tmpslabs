package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Cancels an eligible order with a reason and reopens its previous state on undo.
 */
class CancelOrderCommand(
    private val receiver: OrderLifecycle,
    private val reason: String
) : OrderCommand {

    private var executed: Boolean = false

    override val description: String
        get() = "Cancel Order #${receiver.order.id} ($reason)"

    override val canUndo: Boolean
        get() = executed

    override fun execute() {
        receiver.cancel(reason)
        executed = true
    }

    override fun undo() {
        check(executed) { "Cannot undo CancelOrderCommand before execution." }
        receiver.reopenCancelled()
        executed = false
    }
}
