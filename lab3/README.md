# Laboratory Work No. 3: Behavioral Design Patterns

## Overview
This laboratory work extends the e-commerce checkout and order-processing architecture from **Lab 0** (SOLID principles), **Lab 1** (Creational patterns), and **Lab 2** (Structural patterns) by implementing **3 Behavioral Design Patterns** in Kotlin:

1. **State Pattern**: Models the complete order lifecycle (`PendingPaymentState` -> `PaidState` -> `PackedState` -> `ShippedState` -> `DeliveredState` / `CancelledState`) inside `OrderLifecycle`, delegating every operation polymorphically without state enums or conditional branching.
2. **Observer Pattern**: Decouples order lifecycle transitions (`OrderEventSubject`) from dependent subscribers (`CustomerNotificationObserver`, `WarehouseDispatchObserver`, `AnalyticsMetricsObserver`) that subscribe and unsubscribe dynamically at runtime.
3. **Command Pattern**: Encapsulates operator and fulfillment actions (`UpdatePriorityCommand`, `CheckoutOrderCommand`, `PackOrderCommand`, `ShipOrderCommand`, `CancelOrderCommand`, `DeliverOrderCommand`) as standalone objects managed by `OrderCommandInvoker` with FIFO queuing, execution history logging, and LIFO undo rollback.

### Cross-Lab Pattern Interaction
```
Client / Operator -> OrderCommandInvoker (Command)
                  -> OrderCommand.execute()
                  -> OrderLifecycle (State Context & Observer Subject)
                  -> StoreCheckoutFacade (Lab 2 Facade)
                     -> CheckoutFactory / OrderBuilder / CheckoutConfig (Lab 1 Creational)
                     -> HttpCurrencyExchangeAdapter (Lab 2 Adapter)
                     -> FraudDetectionPaymentDecorator -> AuditLoggingPaymentDecorator -> StandardPaymentProcessor (Lab 2 Decorator)
                  -> OrderLifecycle.transitionTo() -> OrderObserver.onOrderEvent() (Observer)
```

---

## Project Structure

```
lab3/
├── build.sh                                         # Automated compilation script
├── run.sh                                           # CLI demo & interactive runner script
├── test.sh                                          # Automated unit test suite runner
├── README.md                                        # Project documentation
├── REPORT.md                                        # Detailed verification report
├── lab3.iml                                         # IntelliJ IDEA module descriptor
└── src/
    ├── main/kotlin/com/tmps/lab3/
    │   ├── client/
    │   │   └── Main.kt                              # Automated demo + --interactive console
    │   ├── domain/                                  # Reused from Lab 0, Lab 1, Lab 2
    │   │   ├── CheckoutConfig.kt                    # Singleton store configuration
    │   │   ├── CheckoutFactories.kt                 # Abstract Factory implementations
    │   │   ├── Contracts.kt                         # Pricing & Printer contracts
    │   │   ├── Models.kt                            # Order and OrderItem entities
    │   │   ├── OrderBuilder.kt                      # Builder pattern for Order
    │   │   ├── PricingStrategies.kt                 # Pricing strategies
    │   │   └── ReceiptPrinters.kt                   # Retail & Wholesale receipt printers
    │   └── patterns/
    │       ├── adapter/                             # Reused from Lab 2
    │       │   ├── CurrencyConverter.kt
    │       │   └── HttpCurrencyExchangeAdapter.kt
    │       ├── decorator/                           # Reused from Lab 2
    │       │   ├── PaymentProcessor.kt
    │       │   ├── StandardPaymentProcessor.kt
    │       │   ├── PaymentDecorator.kt
    │       │   ├── AuditLoggingPaymentDecorator.kt
    │       │   └── FraudDetectionPaymentDecorator.kt
    │       ├── facade/                              # Reused & extended from Lab 2
    │       │   ├── CheckoutFacade.kt
    │       │   ├── CheckoutRequest.kt
    │       │   ├── CheckoutResponse.kt
    │       │   └── StoreCheckoutFacade.kt
    │       ├── state/                               # Behavioral Pattern 1: State
    │       │   ├── OrderState.kt                    # State interface + BaseOrderState
    │       │   ├── OrderLifecycle.kt                # Context (+ Observer Subject delegation)
    │       │   ├── PendingPaymentState.kt
    │       │   ├── PaidState.kt
    │       │   ├── PackedState.kt
    │       │   ├── ShippedState.kt
    │       │   ├── DeliveredState.kt
    │       │   └── CancelledState.kt
    │       ├── observer/                            # Behavioral Pattern 2: Observer
    │       │   ├── OrderEvent.kt                    # Sealed event hierarchy
    │       │   ├── OrderObserver.kt                 # Observer interface
    │       │   ├── OrderEventSubject.kt             # Subject interface + DefaultOrderEventSubject
    │       │   ├── CustomerNotificationObserver.kt
    │       │   ├── WarehouseDispatchObserver.kt
    │       │   └── AnalyticsMetricsObserver.kt
    │       └── command/                             # Behavioral Pattern 3: Command
    │           ├── OrderCommand.kt                  # Command interface
    │           ├── OrderCommandInvoker.kt           # Queue, history log, and undo stack
    │           ├── UpdatePriorityCommand.kt
    │           ├── CheckoutOrderCommand.kt
    │           ├── PackOrderCommand.kt
    │           ├── ShipOrderCommand.kt
    │           ├── CancelOrderCommand.kt
    │           └── DeliverOrderCommand.kt
    └── test/kotlin/com/tmps/lab3/
        ├── StatePatternTest.kt                      # Unit tests for State pattern
        ├── ObserverPatternTest.kt                   # Unit tests for Observer pattern
        ├── CommandPatternTest.kt                    # Unit tests for Command pattern
        ├── IntegrationFlowTest.kt                   # Cross-lab integration tests
        └── TestRunner.kt                            # Single-command automated test runner
```

---

## Prerequisites
- Java Development Kit (JDK 17 or newer)
- Kotlin Compiler (`kotlinc` 1.9+ / 2.0+)

---

## Build and Run Instructions

### 1. Build Project
```bash
./build.sh
```
Compiles all main and test Kotlin sources into `out/production/lab3.jar`.

### 2. Run Automated Demonstration
```bash
./run.sh
```
Executes the scripted demo covering:
- Queued command batching (`OrderCommandInvoker.processQueue`) and full retail checkout in `EUR`.
- Runtime observer unsubscription before delivery confirmation.
- Wholesale bulk checkout in `USD`, invalid state transition protection (`Cancel` blocked in `SHIPPED`), and LIFO `undo()` rollback across `Shipped -> Packed -> Paid -> Cancelled -> Paid`.
- Fraud ceiling interception via Lab 2 Decorator preserving `PENDING_PAYMENT` state and notifying observers.

### 3. Run Interactive Operator Console
```bash
./run.sh --interactive
```
Allows driving order priority, checkout payment, packing, shipping, delivery, cancellation, undo, and live observer subscribe/unsubscribe from user input.

### 4. Run Unit Tests (One-Command)
```bash
./test.sh
```
Executes the automated test suite verifying State, Observer, Command, and cross-lab integration (11 tests total, all passing).
