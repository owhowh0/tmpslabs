package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Instructs the receiver to pack a paid order and unpacks it on undo.
 */
class PackOrderCommand(
    private val receiver: OrderLifecycle
) : OrderCommand {

    private var executed: Boolean = false

    override val description: String
        get() = "Pack Order #${receiver.order.id}"

    override val canUndo: Boolean
        get() = executed

    override fun execute() {
        receiver.pack()
        executed = true
    }

    override fun undo() {
        check(executed) { "Cannot undo PackOrderCommand before execution." }
        receiver.unpack()
        executed = false
    }
}
