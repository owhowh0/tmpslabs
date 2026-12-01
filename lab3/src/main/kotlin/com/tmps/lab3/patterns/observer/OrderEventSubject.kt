package com.tmps.lab3.patterns.observer

/**
 * Observer Pattern (Subject Interface):
 * Manages runtime subscription and unsubscription of [OrderObserver] instances
 * and broadcasts [OrderEvent] notifications.
 */
interface OrderEventSubject {
    fun subscribe(observer: OrderObserver)
    fun unsubscribe(observer: OrderObserver)
    fun notifyObservers(event: OrderEvent)
    fun subscriberCount(): Int
}

/**
 * Reusable Subject implementation with:
 * - Idempotent subscription and runtime unsubscription
 * - Snapshot iteration to avoid ConcurrentModificationException
 * - Re-entrant depth guard to prevent infinite notification update loops
 */
class DefaultOrderEventSubject(
    private val maxDispatchDepth: Int = 4
) : OrderEventSubject {

    private val observers: MutableList<OrderObserver> = mutableListOf()
    private var dispatchDepth: Int = 0

    override fun subscribe(observer: OrderObserver) {
        if (!observers.contains(observer)) {
            observers.add(observer)
        }
    }

    override fun unsubscribe(observer: OrderObserver) {
        observers.remove(observer)
    }

    override fun notifyObservers(event: OrderEvent) {
        if (dispatchDepth >= maxDispatchDepth) {
            return
        }
        dispatchDepth++
        try {
            val snapshot = observers.toList()
            for (observer in snapshot) {
                observer.onOrderEvent(event)
            }
        } finally {
            dispatchDepth--
        }
    }

    override fun subscriberCount(): Int = observers.size
}
