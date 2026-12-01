package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Dispatches a packed order with a carrier tracking number and recalls shipment on undo.
 */
class ShipOrderCommand(
    private val receiver: OrderLifecycle,
    private val trackingNumber: String
) : OrderCommand {

    private var executed: Boolean = false

    override val description: String
        get() = "Ship Order #${receiver.order.id} (Tracking: $trackingNumber)"

    override val canUndo: Boolean
        get() = executed

    override fun execute() {
        receiver.ship(trackingNumber)
        executed = true
    }

    override fun undo() {
        check(executed) { "Cannot undo ShipOrderCommand before execution." }
        receiver.recallShipment()
        executed = false
    }
}
