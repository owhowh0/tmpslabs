package com.tmps.lab3.patterns.observer

/**
 * Domain events published by [OrderEventSubject] whenever order state changes.
 */
sealed class OrderEvent {
    abstract val orderId: Long
    abstract val stateName: String
    abstract val timestampMillis: Long

    data class PriorityUpdated(
        override val orderId: Long,
        override val stateName: String,
        val previousPriority: Boolean,
        val newPriority: Boolean,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class PaymentSucceeded(
        override val orderId: Long,
        override val stateName: String,
        val originalAmount: Double,
        val originalCurrency: String,
        val chargedAmount: Double,
        val chargedCurrency: String,
        val transactionId: String,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class PaymentFailed(
        override val orderId: Long,
        override val stateName: String,
        val errorCode: String,
        val reason: String,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class OrderPacked(
        override val orderId: Long,
        override val stateName: String,
        val totalItems: Int,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class OrderShipped(
        override val orderId: Long,
        override val stateName: String,
        val trackingNumber: String,
        val shippingAddress: String?,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class OrderDelivered(
        override val orderId: Long,
        override val stateName: String,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class OrderCancelled(
        override val orderId: Long,
        override val stateName: String,
        val reason: String,
        val previousStateName: String,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()

    data class StateReverted(
        override val orderId: Long,
        override val stateName: String,
        val fromStateName: String,
        val actionDescription: String,
        override val timestampMillis: Long = System.currentTimeMillis()
    ) : OrderEvent()
}
