package com.tmps.lab3.patterns.observer

/**
 * Observer Pattern (Observer Interface):
 * Dependent subscribers implement this contract to receive order lifecycle updates
 * without coupling the Subject to concrete notification/analytics implementations.
 */
fun interface OrderObserver {
    fun onOrderEvent(event: OrderEvent)
}
