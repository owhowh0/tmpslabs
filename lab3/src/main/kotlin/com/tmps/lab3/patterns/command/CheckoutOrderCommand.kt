package com.tmps.lab3.patterns.command

import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.state.OrderLifecycle

/**
 * Concrete Command:
 * Delegates payment checkout to [OrderLifecycle] (which invokes Lab 2's [StoreCheckoutFacade])
 * and voids/refunds payment on undo if checkout succeeded.
 */
class CheckoutOrderCommand(
    private val receiver: OrderLifecycle
) : OrderCommand {

    var lastResponse: CheckoutResponse? = null
        private set

    override val description: String
        get() = "Checkout & Pay Order #${receiver.order.id} (${receiver.targetCurrency})"

    override val canUndo: Boolean
        get() = lastResponse is CheckoutResponse.Success

    override fun execute() {
        lastResponse = receiver.pay()
    }

    override fun undo() {
        check(canUndo) { "Cannot undo payment for Order #${receiver.order.id}: no completed payment to refund." }
        receiver.refundPayment()
        lastResponse = null
    }
}
