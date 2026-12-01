package com.tmps.lab3.patterns.state

import com.tmps.lab3.patterns.facade.CheckoutResponse
import com.tmps.lab3.patterns.observer.OrderEvent

/**
 * Concrete State 1: Initial state for a newly built order awaiting payment.
 * Allows priority adjustment, payment via [StoreCheckoutFacade], or cancellation.
 */
class PendingPaymentState : BaseOrderState() {
    override val name: String = "PENDING_PAYMENT"

    override fun updatePriority(context: OrderLifecycle, priority: Boolean) {
        val oldPriority = context.order.isPriority
        context.order = context.order.copy(isPriority = priority)
        context.emitEvent(
            OrderEvent.PriorityUpdated(
                orderId = context.order.id,
                stateName = name,
                previousPriority = oldPriority,
                newPriority = priority
            )
        )
    }

    override fun pay(context: OrderLifecycle): CheckoutResponse {
        val response = context.checkoutFacade.checkoutOrder(
            order = context.order,
            isWholesale = context.isWholesale,
            targetCurrency = context.targetCurrency
        )

        when (response) {
            is CheckoutResponse.Success -> {
                context.lastCheckoutResult = response
                val nextState = PaidState()
                context.transitionTo(
                    nextState,
                    OrderEvent.PaymentSucceeded(
                        orderId = context.order.id,
                        stateName = nextState.name,
                        originalAmount = response.originalTotal,
                        originalCurrency = response.originalCurrency,
                        chargedAmount = response.chargedAmount,
                        chargedCurrency = response.chargedCurrency,
                        transactionId = response.paymentResult.transactionId
                    )
                )
            }
            is CheckoutResponse.Failed -> {
                context.emitEvent(
                    OrderEvent.PaymentFailed(
                        orderId = context.order.id,
                        stateName = name,
                        errorCode = response.paymentResult.errorCode,
                        reason = response.paymentResult.reason
                    )
                )
            }
        }

        return response
    }

    override fun cancel(context: OrderLifecycle, reason: String) {
        require(reason.isNotBlank()) { "Cancellation reason must not be blank." }
        val nextState = CancelledState(reason = reason, previousState = this)
        context.transitionTo(
            nextState,
            OrderEvent.OrderCancelled(
                orderId = context.order.id,
                stateName = nextState.name,
                reason = reason,
                previousStateName = name
            )
        )
    }
}
