package com.tmps.lab3.patterns.observer

/**
 * Concrete Observer 2:
 * Coordinates physical warehouse fulfillment queues in response to order lifecycle events.
 */
class WarehouseDispatchObserver(
    private val sink: (String) -> Unit = { println(it) }
) : OrderObserver {

    val pendingPickQueue: MutableSet<Long> = linkedSetOf()
    val packedReadyQueue: MutableSet<Long> = linkedSetOf()
    val shippedTracking: MutableMap<Long, String> = linkedMapOf()

    override fun onOrderEvent(event: OrderEvent) {
        when (event) {
            is OrderEvent.PaymentSucceeded -> {
                pendingPickQueue.add(event.orderId)
                sink("  Warehouse [Order #${event.orderId}]: Payment cleared. Added to picking queue.")
            }
            is OrderEvent.OrderPacked -> {
                pendingPickQueue.remove(event.orderId)
                packedReadyQueue.add(event.orderId)
                sink("  Warehouse [Order #${event.orderId}]: Packed (${event.totalItems} units). Staged at loading bay.")
            }
            is OrderEvent.OrderShipped -> {
                packedReadyQueue.remove(event.orderId)
                shippedTracking[event.orderId] = event.trackingNumber
                sink("  Warehouse [Order #${event.orderId}]: Dispatched to ${event.shippingAddress ?: "Self-pickup"} (Tracking: ${event.trackingNumber}).")
            }
            is OrderEvent.OrderCancelled -> {
                pendingPickQueue.remove(event.orderId)
                packedReadyQueue.remove(event.orderId)
                sink("  Warehouse [Order #${event.orderId}]: Order cancelled. Releasing reserved inventory.")
            }
            is OrderEvent.StateReverted -> {
                when (event.stateName) {
                    "PENDING_PAYMENT" -> {
                        pendingPickQueue.remove(event.orderId)
                        packedReadyQueue.remove(event.orderId)
                    }
                    "PAID" -> {
                        packedReadyQueue.remove(event.orderId)
                        pendingPickQueue.add(event.orderId)
                    }
                    "PACKED" -> {
                        shippedTracking.remove(event.orderId)
                        packedReadyQueue.add(event.orderId)
                    }
                }
                sink("  Warehouse [Order #${event.orderId}]: Reverted from ${event.fromStateName} to ${event.stateName} (${event.actionDescription}).")
            }
            is OrderEvent.PriorityUpdated,
            is OrderEvent.PaymentFailed,
            is OrderEvent.OrderDelivered -> Unit
        }
    }
}
