package com.tmps.lab3.patterns.observer

/**
 * Concrete Observer 1:
 * Sends customer-facing order status updates when subscribed.
 */
class CustomerNotificationObserver(
    private val sink: (String) -> Unit = { println(it) }
) : OrderObserver {

    val sentMessages: MutableList<String> = mutableListOf()

    override fun onOrderEvent(event: OrderEvent) {
        val message = when (event) {
            is OrderEvent.PriorityUpdated ->
                "Customer Alert [Order #${event.orderId}]: Priority set to ${if (event.newPriority) "HIGH" else "STANDARD"}."
            is OrderEvent.PaymentSucceeded ->
                "Customer Alert [Order #${event.orderId}]: Payment confirmed (${"%.2f".format(event.chargedAmount)} ${event.chargedCurrency}, Tx ${event.transactionId})."
            is OrderEvent.PaymentFailed ->
                "Customer Alert [Order #${event.orderId}]: Payment declined (${event.errorCode} - ${event.reason})."
            is OrderEvent.OrderPacked ->
                "Customer Alert [Order #${event.orderId}]: Your ${event.totalItems} item(s) are packed and ready for dispatch."
            is OrderEvent.OrderShipped ->
                "Customer Alert [Order #${event.orderId}]: Order shipped via courier. Tracking: ${event.trackingNumber}."
            is OrderEvent.OrderDelivered ->
                "Customer Alert [Order #${event.orderId}]: Order delivered. Thank you for shopping with us."
            is OrderEvent.OrderCancelled ->
                "Customer Alert [Order #${event.orderId}]: Order cancelled (${event.reason})."
            is OrderEvent.StateReverted ->
                "Customer Alert [Order #${event.orderId}]: Status updated from ${event.fromStateName} back to ${event.stateName} (${event.actionDescription})."
        }
        sentMessages.add(message)
        sink("  $message")
    }
}
