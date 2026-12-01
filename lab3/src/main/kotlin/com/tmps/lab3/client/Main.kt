package com.tmps.lab3.client

import com.tmps.lab3.domain.OrderBuilder
import com.tmps.lab3.patterns.adapter.CurrencyConverter
import com.tmps.lab3.patterns.adapter.HttpCurrencyExchangeAdapter
import com.tmps.lab3.patterns.command.CancelOrderCommand
import com.tmps.lab3.patterns.command.CheckoutOrderCommand
import com.tmps.lab3.patterns.command.DeliverOrderCommand
import com.tmps.lab3.patterns.command.OrderCommandInvoker
import com.tmps.lab3.patterns.command.PackOrderCommand
import com.tmps.lab3.patterns.command.ShipOrderCommand
import com.tmps.lab3.patterns.command.UpdatePriorityCommand
import com.tmps.lab3.patterns.decorator.AuditLoggingPaymentDecorator
import com.tmps.lab3.patterns.decorator.FraudDetectionPaymentDecorator
import com.tmps.lab3.patterns.decorator.PaymentProcessor
import com.tmps.lab3.patterns.decorator.StandardPaymentProcessor
import com.tmps.lab3.patterns.facade.CheckoutFacade
import com.tmps.lab3.patterns.facade.StoreCheckoutFacade
import com.tmps.lab3.patterns.observer.AnalyticsMetricsObserver
import com.tmps.lab3.patterns.observer.CustomerNotificationObserver
import com.tmps.lab3.patterns.observer.WarehouseDispatchObserver
import com.tmps.lab3.patterns.state.OrderLifecycle

fun main(args: Array<String>) {
    val currencyAdapter: CurrencyConverter = HttpCurrencyExchangeAdapter()
    val paymentPipeline: PaymentProcessor = FraudDetectionPaymentDecorator(
        wrapped = AuditLoggingPaymentDecorator(
            wrapped = StandardPaymentProcessor(),
            logSink = { line -> println("  $line") }
        ),
        maxTransactionLimit = 5_000.0
    )
    val checkoutFacade: CheckoutFacade = StoreCheckoutFacade(
        paymentProcessor = paymentPipeline,
        currencyConverter = currencyAdapter
    )

    if (args.contains("--interactive")) {
        runInteractiveConsole(checkoutFacade)
    } else {
        runAutomatedDemo(checkoutFacade)
    }
}

private fun runAutomatedDemo(checkoutFacade: CheckoutFacade) {
    println("TMPS Lab 3: Behavioral Design Patterns Demonstration (Kotlin)")
    println("Behavioral Patterns: State, Observer, Command (building on Lab 0, Lab 1, and Lab 2)")
    println()

    val customerObserver = CustomerNotificationObserver()
    val warehouseObserver = WarehouseDispatchObserver()
    val analyticsObserver = AnalyticsMetricsObserver()
    val invoker = OrderCommandInvoker()

    println("Scenario 1: Queued Commands, Full Checkout Pipeline (EUR), State Flow, and Runtime Unsubscribe")
    val retailOrder = OrderBuilder()
        .withCustomer("Ion Creanga")
        .addItem("Ergonomic Keyboard", quantity = 1, unitPrice = 1200.0)
        .addItem("Wireless Gaming Mouse", quantity = 1, unitPrice = 650.0)
        .withShippingAddress("Str. Stefan cel Mare 168, Chisinau")
        .asPriority(false)
        .build()

    val retailLifecycle = OrderLifecycle(
        initialOrder = retailOrder,
        isWholesale = false,
        targetCurrency = "EUR",
        checkoutFacade = checkoutFacade
    )
    retailLifecycle.subscribe(customerObserver)
    retailLifecycle.subscribe(warehouseObserver)
    retailLifecycle.subscribe(analyticsObserver)
    println("Initial State for Order #${retailOrder.id}: ${retailLifecycle.currentStateName} (Subscribers: ${retailLifecycle.subscriberCount()})")

    invoker.enqueue(UpdatePriorityCommand(retailLifecycle, true))
    invoker.enqueue(CheckoutOrderCommand(retailLifecycle))
    invoker.enqueue(PackOrderCommand(retailLifecycle))
    invoker.enqueue(ShipOrderCommand(retailLifecycle, "MD-TRACK-3001"))

    println("Processing ${invoker.getQueuedCount()} queued commands...")
    invoker.processQueue()
    println("Current State after queue: ${retailLifecycle.currentStateName}")

    println("Unsubscribing WarehouseDispatchObserver at runtime before delivery confirmation...")
    retailLifecycle.unsubscribe(warehouseObserver)
    println("Active subscribers: ${retailLifecycle.subscriberCount()}")
    invoker.executeNow(DeliverOrderCommand(retailLifecycle))
    println("Final State for Order #${retailOrder.id}: ${retailLifecycle.currentStateName}")
    println()

    println("Scenario 2: Wholesale Order (USD), Forbidden Transition Protection, and Command Undo")
    val wholesaleOrder = OrderBuilder()
        .withCustomer("Moldova AgroTech SRL")
        .addItem("Industrial Sensor Node", quantity = 15, unitPrice = 450.0)
        .addItem("Mounting Brackets Pack", quantity = 15, unitPrice = 50.0)
        .withShippingAddress("Parcul Industrial Tracom, Chisinau")
        .build()

    val wholesaleLifecycle = OrderLifecycle(
        initialOrder = wholesaleOrder,
        isWholesale = true,
        targetCurrency = "USD",
        checkoutFacade = checkoutFacade
    )
    wholesaleLifecycle.subscribe(customerObserver)
    wholesaleLifecycle.subscribe(warehouseObserver)
    wholesaleLifecycle.subscribe(analyticsObserver)

    invoker.executeNow(CheckoutOrderCommand(wholesaleLifecycle))
    invoker.executeNow(PackOrderCommand(wholesaleLifecycle))
    invoker.executeNow(ShipOrderCommand(wholesaleLifecycle, "MD-B2B-9002"))
    println("State before attempted cancel: ${wholesaleLifecycle.currentStateName}")

    try {
        invoker.executeNow(CancelOrderCommand(wholesaleLifecycle, "Late cancellation request"))
    } catch (e: IllegalStateException) {
        println("State guard rejected invalid transition: ${e.message}")
    }

    println("Undoing ShipOrderCommand and PackOrderCommand via CommandInvoker...")
    invoker.undoLast()
    println("State after 1st undo: ${wholesaleLifecycle.currentStateName}")
    invoker.undoLast()
    println("State after 2nd undo: ${wholesaleLifecycle.currentStateName}")

    println("Cancelling paid order and then undoing cancellation...")
    invoker.executeNow(CancelOrderCommand(wholesaleLifecycle, "Customer adjusted order quantity"))
    println("State after cancel: ${wholesaleLifecycle.currentStateName}")
    invoker.undoLast()
    println("State after undoing cancel: ${wholesaleLifecycle.currentStateName}")
    println()

    println("Scenario 3: Fraud Rejection Keeps State Safe and Notifies Observers")
    val highRiskOrder = OrderBuilder()
        .withCustomer("Enterprise Server Buyer")
        .addItem("High-End Server Rack", quantity = 5, unitPrice = 30_000.0)
        .build()

    val riskyLifecycle = OrderLifecycle(
        initialOrder = highRiskOrder,
        isWholesale = true,
        targetCurrency = "USD",
        checkoutFacade = checkoutFacade
    )
    riskyLifecycle.subscribe(customerObserver)
    riskyLifecycle.subscribe(analyticsObserver)

    invoker.executeNow(CheckoutOrderCommand(riskyLifecycle))
    println("State after fraud block: ${riskyLifecycle.currentStateName}")
    println()

    println("Analytics Metrics Summary:")
    println("  Total events observed: ${analyticsObserver.totalEventsObserved}")
    println("  Paid orders:           ${analyticsObserver.paidOrdersCount}")
    println("  Failed payments:       ${analyticsObserver.failedPaymentsCount}")
    println("  Delivered orders:      ${analyticsObserver.deliveredOrdersCount}")
    println("  Cancelled orders:      ${analyticsObserver.cancelledOrdersCount}")
    println("  Base revenue (MDL):    ${"%.2f".format(analyticsObserver.totalBaseRevenueMdl)}")
    println()

    println("Command Invoker Audit History (${invoker.getHistory().size} entries):")
    for (entry in invoker.getHistory()) {
        println("  $entry")
    }
    println()
    println("Demonstration finished successfully.")
}

private fun runInteractiveConsole(checkoutFacade: CheckoutFacade) {
    println("TMPS Lab 3: Interactive Order Lifecycle Console")
    print("Customer name (default 'Elena Popescu'): ")
    val customer = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() } ?: "Elena Popescu"
    print("Item name (default 'Mechanical Keyboard'): ")
    val itemName = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() } ?: "Mechanical Keyboard"
    print("Quantity (default 2): ")
    val qty = readlnOrNull()?.trim()?.toIntOrNull()?.takeIf { it > 0 } ?: 2
    print("Unit price MDL (default 1100.0): ")
    val price = readlnOrNull()?.trim()?.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: 1100.0
    print("Target currency [MDL/EUR/USD] (default EUR): ")
    val currency = readlnOrNull()?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: "EUR"

    val order = OrderBuilder()
        .withCustomer(customer)
        .addItem(itemName, qty, price)
        .withShippingAddress("Chisinau Center")
        .build()

    val lifecycle = OrderLifecycle(
        initialOrder = order,
        isWholesale = qty >= 10,
        targetCurrency = currency,
        checkoutFacade = checkoutFacade
    )
    val customerObserver = CustomerNotificationObserver()
    val warehouseObserver = WarehouseDispatchObserver()
    val analyticsObserver = AnalyticsMetricsObserver()
    var customerSubscribed = true
    var warehouseSubscribed = true
    lifecycle.subscribe(customerObserver)
    lifecycle.subscribe(warehouseObserver)
    lifecycle.subscribe(analyticsObserver)

    val invoker = OrderCommandInvoker()

    while (true) {
        println()
        println("Order #${lifecycle.order.id} | State: ${lifecycle.currentStateName} | Priority: ${lifecycle.order.isPriority} | Queued: ${invoker.getQueuedCount()} | Undoable: ${invoker.getUndoStackSize()}")
        println("1. Toggle Priority   2. Pay/Checkout   3. Pack   4. Ship   5. Deliver   6. Cancel")
        println("7. Undo Last Command 8. Toggle Customer Observer (${if (customerSubscribed) "ON" else "OFF"})")
        println("9. Toggle Warehouse Observer (${if (warehouseSubscribed) "ON" else "OFF"})   0. Exit")
        print("Choose action: ")

        val choice = readlnOrNull()?.trim() ?: break
        try {
            when (choice) {
                "1" -> invoker.executeNow(UpdatePriorityCommand(lifecycle, !lifecycle.order.isPriority))
                "2" -> invoker.executeNow(CheckoutOrderCommand(lifecycle))
                "3" -> invoker.executeNow(PackOrderCommand(lifecycle))
                "4" -> invoker.executeNow(ShipOrderCommand(lifecycle, "TRK-${lifecycle.order.id}"))
                "5" -> invoker.executeNow(DeliverOrderCommand(lifecycle))
                "6" -> invoker.executeNow(CancelOrderCommand(lifecycle, "Operator cancelled"))
                "7" -> {
                    val undone = invoker.undoLast()
                    if (undone == null) println("Nothing to undo.")
                }
                "8" -> {
                    customerSubscribed = !customerSubscribed
                    if (customerSubscribed) lifecycle.subscribe(customerObserver) else lifecycle.unsubscribe(customerObserver)
                    println("Customer observer is now ${if (customerSubscribed) "subscribed" else "unsubscribed"}.")
                }
                "9" -> {
                    warehouseSubscribed = !warehouseSubscribed
                    if (warehouseSubscribed) lifecycle.subscribe(warehouseObserver) else lifecycle.unsubscribe(warehouseObserver)
                    println("Warehouse observer is now ${if (warehouseSubscribed) "subscribed" else "unsubscribed"}.")
                }
                "0" -> break
                else -> println("Unknown option.")
            }
        } catch (e: Exception) {
            println("Rejected: ${e.message}")
        }
    }
}
