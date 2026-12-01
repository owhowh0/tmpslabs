package com.tmps.lab3.patterns.observer

/**
 * Concrete Observer 3:
 * Collects real-time operational and revenue telemetry across all observed order events.
 */
class AnalyticsMetricsObserver : OrderObserver {

    var totalEventsObserved: Int = 0
        private set
    var paidOrdersCount: Int = 0
        private set
    var failedPaymentsCount: Int = 0
        private set
    var deliveredOrdersCount: Int = 0
        private set
    var cancelledOrdersCount: Int = 0
        private set
    var totalBaseRevenueMdl: Double = 0.0
        private set

    override fun onOrderEvent(event: OrderEvent) {
        totalEventsObserved++
        when (event) {
            is OrderEvent.PaymentSucceeded -> {
                paidOrdersCount++
                totalBaseRevenueMdl += event.originalAmount
            }
            is OrderEvent.PaymentFailed -> failedPaymentsCount++
            is OrderEvent.OrderDelivered -> deliveredOrdersCount++
            is OrderEvent.OrderCancelled -> cancelledOrdersCount++
            is OrderEvent.StateReverted -> {
                if (event.fromStateName == "CANCELLED") {
                    cancelledOrdersCount = (cancelledOrdersCount - 1).coerceAtLeast(0)
                }
            }
            is OrderEvent.PriorityUpdated,
            is OrderEvent.OrderPacked,
            is OrderEvent.OrderShipped -> Unit
        }
    }
}
