package com.tmps.lab3.patterns.state

/**
 * Concrete State 5: Terminal state once customer confirms receipt.
 * Rejects all further modifications or transitions.
 */
class DeliveredState : BaseOrderState() {
    override val name: String = "DELIVERED"
}
