package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.facade.CheckoutResponse

/**
 * State Pattern (State Interface):
 * Defines all lifecycle operations whose behavior depends on the order's current state.
 */
interface OrderState {
    val name: String

    fun updatePriority(context: OrderLifecycle, priority: Boolean)
    fun pay(context: OrderLifecycle): CheckoutResponse
    fun refundPayment(context: OrderLifecycle)
    fun pack(context: OrderLifecycle)
    fun unpack(context: OrderLifecycle)
    fun ship(context: OrderLifecycle, trackingNumber: String)
    fun recallShipment(context: OrderLifecycle)
    fun deliver(context: OrderLifecycle)
    fun cancel(context: OrderLifecycle, reason: String)
    fun reopen(context: OrderLifecycle)
}

/**
 * Base State providing uniform rejection for actions forbidden in a concrete state.
 */
abstract class BaseOrderState : OrderState {

    protected fun reject(context: OrderLifecycle, action: String): Nothing {
        throw IllegalStateException("Cannot $action order #${context.order.id} while in state '$name'.")
    }

    override fun updatePriority(context: OrderLifecycle, priority: Boolean): Unit = reject(context, "update priority for")
    override fun pay(context: OrderLifecycle): CheckoutResponse = reject(context, "pay for")
    override fun refundPayment(context: OrderLifecycle): Unit = reject(context, "refund payment for")
    override fun pack(context: OrderLifecycle): Unit = reject(context, "pack")
    override fun unpack(context: OrderLifecycle): Unit = reject(context, "unpack")
    override fun ship(context: OrderLifecycle, trackingNumber: String): Unit = reject(context, "ship")
    override fun recallShipment(context: OrderLifecycle): Unit = reject(context, "recall shipment for")
    override fun deliver(context: OrderLifecycle): Unit = reject(context, "deliver")
    override fun cancel(context: OrderLifecycle, reason: String): Unit = reject(context, "cancel")
    override fun reopen(context: OrderLifecycle): Unit = reject(context, "reopen")
}
