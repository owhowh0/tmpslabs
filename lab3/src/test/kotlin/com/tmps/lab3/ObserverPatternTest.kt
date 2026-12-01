package com.tmps.lab3

import com.tmps.lab3.patterns.observer.AnalyticsMetricsObserver
import com.tmps.lab3.patterns.observer.CustomerNotificationObserver
import com.tmps.lab3.patterns.observer.DefaultOrderEventSubject
import com.tmps.lab3.patterns.observer.OrderEvent
import com.tmps.lab3.patterns.observer.OrderObserver
import com.tmps.lab3.patterns.observer.WarehouseDispatchObserver

class ObserverPatternTest {

    fun testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot() {
        val subject = DefaultOrderEventSubject()
        val receivedA = mutableListOf<OrderEvent>()
        val receivedB = mutableListOf<OrderEvent>()

        val observerA = OrderObserver { receivedA.add(it) }
        val observerB = OrderObserver { receivedB.add(it) }

        subject.subscribe(observerA)
        subject.subscribe(observerB)
        check(subject.subscriberCount() == 2)

        val packedEvent = OrderEvent.OrderPacked(orderId = 101L, stateName = "PACKED", totalItems = 3)
        subject.notifyObservers(packedEvent)

        check(receivedA.size == 1 && receivedB.size == 1) { "Both subscribed observers must receive first event" }

        // Unsubscribe B at runtime
        subject.unsubscribe(observerB)
        check(subject.subscriberCount() == 1)

        val shippedEvent = OrderEvent.OrderShipped(orderId = 101L, stateName = "SHIPPED", trackingNumber = "TRK-101", shippingAddress = "Chisinau")
        subject.notifyObservers(shippedEvent)

        check(receivedA.size == 2) { "Observer A must still receive events after B unsubscribed" }
        check(receivedB.size == 1) { "Unsubscribed Observer B must NOT receive subsequent events" }
    }

    fun testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops() {
        val subject = DefaultOrderEventSubject(maxDispatchDepth = 3)
        var triggerCount = 0

        lateinit var reentrantObserver: OrderObserver
        reentrantObserver = OrderObserver { event ->
            triggerCount++
            // Simulate buggy observer re-emitting event back to subject
            subject.notifyObservers(event)
        }

        // Duplicate subscribe of same instance must be ignored
        subject.subscribe(reentrantObserver)
        subject.subscribe(reentrantObserver)
        check(subject.subscriberCount() == 1) { "Duplicate observer subscription must be idempotent" }

        subject.notifyObservers(OrderEvent.OrderDelivered(orderId = 202L, stateName = "DELIVERED"))

        // Depth guard caps recursion safely instead of throwing StackOverflowError
        check(triggerCount == 3) { "Expected re-entrant depth cap at 3, got $triggerCount" }
    }

    fun testConcreteObserversUpdateStateAndMetricsProperly() {
        val subject = DefaultOrderEventSubject()
        val customerLog = mutableListOf<String>()
        val warehouseLog = mutableListOf<String>()

        val customerObserver = CustomerNotificationObserver { customerLog.add(it) }
        val warehouseObserver = WarehouseDispatchObserver { warehouseLog.add(it) }
        val analyticsObserver = AnalyticsMetricsObserver()

        subject.subscribe(customerObserver)
        subject.subscribe(warehouseObserver)
        subject.subscribe(analyticsObserver)

        subject.notifyObservers(
            OrderEvent.PaymentSucceeded(
                orderId = 303L,
                stateName = "PAID",
                originalAmount = 1200.0,
                originalCurrency = "MDL",
                chargedAmount = 60.0,
                chargedCurrency = "EUR",
                transactionId = "TX-303"
            )
        )
        subject.notifyObservers(OrderEvent.OrderPacked(303L, "PACKED", 4))
        subject.notifyObservers(OrderEvent.OrderShipped(303L, "SHIPPED", "TRK-303", "Balti"))
        subject.notifyObservers(OrderEvent.OrderDelivered(303L, "DELIVERED"))

        check(customerObserver.sentMessages.size == 4) { "Expected 4 customer messages" }
        check(warehouseObserver.shippedTracking[303L] == "TRK-303") { "Expected tracking TRK-303 recorded" }
        check(warehouseObserver.pendingPickQueue.isEmpty() && warehouseObserver.packedReadyQueue.isEmpty())
        check(analyticsObserver.paidOrdersCount == 1)
        check(analyticsObserver.deliveredOrdersCount == 1)
        check(analyticsObserver.totalBaseRevenueMdl == 1200.0)
        check(analyticsObserver.totalEventsObserved == 4)
    }
}
