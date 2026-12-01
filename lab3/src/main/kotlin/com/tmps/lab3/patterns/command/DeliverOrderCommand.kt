package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Marks a shipped order as delivered. Delivery confirmation is final and irreversible.
 */
class DeliverOrderCommand(
    private val receiver: OrderLifecycle
) : OrderCommand {

    override val description: String
        get() = "Deliver Order #${receiver.order.id}"

    override val canUndo: Boolean = false

    override fun execute() {
        receiver.deliver()
    }

    override fun undo() {
        throw IllegalStateException("Delivery confirmation for Order #${receiver.order.id} is final and cannot be undone.")
    }
}
