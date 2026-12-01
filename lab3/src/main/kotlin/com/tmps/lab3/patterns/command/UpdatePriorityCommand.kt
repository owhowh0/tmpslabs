package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Updates priority flag on a draft order and supports restoring the prior priority value on undo.
 */
class UpdatePriorityCommand(
    private val receiver: OrderLifecycle,
    private val newPriority: Boolean
) : OrderCommand {

    private var previousPriority: Boolean? = null

    override val description: String
        get() = "Set priority=${newPriority} for Order #${receiver.order.id}"

    override val canUndo: Boolean
        get() = previousPriority != null

    override fun execute() {
        val old = receiver.order.isPriority
        receiver.updatePriority(newPriority)
        previousPriority = old
    }

    override fun undo() {
        val prior = previousPriority
            ?: throw IllegalStateException("Cannot undo priority update before command execution.")
        receiver.updatePriority(prior)
        previousPriority = null
    }
}
