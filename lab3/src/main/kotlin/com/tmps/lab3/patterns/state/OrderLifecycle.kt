package com.tmps.lab3.patterns.state

import com.tmps.lab3.domain.Order
import com.tmps.lab3.patterns.facade.CheckoutFacade
import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.observer.DefaultOrderEventSubject
import com.tmps.lab3.patterns.observer.OrderEvent
import com.tmps.lab3.patterns.observer.OrderEventSubject

/**
 * State Pattern (Context) + Observer Pattern (Subject via delegation):
 * Holds the active [OrderState] and delegates all lifecycle requests to it without
 * any conditional state branching. State transitions automatically broadcast
 * [OrderEvent] notifications to subscribed observers.
 */
class OrderLifecycle(
    initialOrder: Order,
    val isWholesale: Boolean = false,
    val targetCurrency: String = "MDL",
    internal val checkoutFacade: CheckoutFacade,
    private val eventSubject: OrderEventSubject = DefaultOrderEventSubject()
) : OrderEventSubject by eventSubject {

    var order: Order = initialOrder
        internal set

    private var state: OrderState = PendingPaymentState()

    var lastCheckoutResult: CheckoutResponse.Success? = null
        internal set

    val currentStateName: String
        get() = state.name

    fun updatePriority(priority: Boolean) = state.updatePriority(this, priority)
    fun pay(): CheckoutResponse = state.pay(this)
    fun refundPayment() = state.refundPayment(this)
    fun pack() = state.pack(this)
    fun unpack() = state.unpack(this)
    fun ship(trackingNumber: String) = state.ship(this, trackingNumber)
    fun recallShipment() = state.recallShipment(this)
    fun deliver() = state.deliver(this)
    fun cancel(reason: String) = state.cancel(this, reason)
    fun reopenCancelled() = state.reopen(this)

    internal fun transitionTo(newState: OrderState, event: OrderEvent) {
        state = newState
        notifyObservers(event)
    }

    internal fun emitEvent(event: OrderEvent) {
        notifyObservers(event)
    }
}
