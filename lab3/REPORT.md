# Behavioral Design Patterns Verification Report

## Executive Summary

This project continues the checkout and order-processing architecture from **Lab 0 (SOLID Principles)**, **Lab 1 (Creational Design Patterns)**, and **Lab 2 (Structural Design Patterns)** by implementing **3 Behavioral Design Patterns** in Kotlin:

- **Patterns implemented**:
  1. **State Pattern** ([`OrderState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderState.kt#L9-L21), [`OrderLifecycle`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L16-L54), [`PendingPaymentState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PendingPaymentState.kt#L10-L78), [`PaidState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PaidState.kt#L9-L51), [`PackedState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PackedState.kt#L9-L52), [`ShippedState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/ShippedState.kt#L9-L36), [`DeliveredState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/DeliveredState.kt#L7-L9), [`CancelledState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/CancelledState.kt#L9-L26))
  2. **Observer Pattern** ([`OrderEventSubject`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L8-L54), [`OrderObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderObserver.kt#L8-L10), [`CustomerNotificationObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/CustomerNotificationObserver.kt#L7-L35), [`WarehouseDispatchObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/WarehouseDispatchObserver.kt#L7-L59), [`AnalyticsMetricsObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/AnalyticsMetricsObserver.kt#L7-L41))
  3. **Command Pattern** ([`OrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommand.kt#L8-L14), [`OrderCommandInvoker`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L8-L53), [`CheckoutOrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/CheckoutOrderCommand.kt#L10-L32), [`PackOrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/PackOrderCommand.kt#L9-L31), [`ShipOrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/ShipOrderCommand.kt#L9-L32), [`CancelOrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/CancelOrderCommand.kt#L9-L32), [`DeliverOrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/DeliverOrderCommand.kt#L9-L26), [`UpdatePriorityCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/UpdatePriorityCommand.kt#L9-L35))

### Mandatory Requirements Verification
- **Full Structure**: Each pattern implements its complete GoF anatomy (State Context + polymorphic ConcreteStates; Observer Subject with dynamic subscribe/unsubscribe + re-entrancy guard + 3 ConcreteObservers; Command Invoker with FIFO queue + history log + LIFO undo stack delegating to Receiver).
- **Pattern Interaction**: One unified execution path crosses all three behavioral patterns alongside Lab 1 & Lab 2 patterns:
  $$\text{Client} \longrightarrow \text{CommandInvoker} \longrightarrow \text{OrderCommand} \longrightarrow \text{OrderLifecycle (State)} \longrightarrow \text{StoreCheckoutFacade (Lab 2)} \longrightarrow \text{OrderEventSubject} \longrightarrow \text{OrderObservers}$$
- **Abstraction Dependency**: Client code depends solely on interfaces (`OrderCommand`, `OrderObserver`, `OrderEventSubject`, `CheckoutFacade`, `CurrencyConverter`, `PaymentProcessor`).
- **Open for Extension (OCP)**: New states implementing `OrderState`, new observers implementing `OrderObserver`, and new commands implementing `OrderCommand` can be added as new classes without modifying existing classes.
- **Build on Lab 2**: Reuses Lab 1 Creational (`CheckoutConfig`, `OrderBuilder`, `CheckoutFactory`) and Lab 2 Structural (`StoreCheckoutFacade`, `HttpCurrencyExchangeAdapter`, `FraudDetectionPaymentDecorator`, `AuditLoggingPaymentDecorator`) components directly inside order payment and lifecycle management.
- **Runtime Behavior Change & Tests**: Supports runtime state transitions, dynamic observer subscription/unsubscription, interactive `--interactive` mode driven by user input, and 11 automated unit/integration tests executing via `./test.sh`.

---

## Domain Description

The application models the end-to-end order checkout and fulfillment workflow for **TechStore Chisinau**. After constructing validated retail or B2B wholesale orders via `OrderBuilder`, operators enqueue or invoke lifecycle commands (`UpdatePriority`, `Checkout`, `Pack`, `Ship`, `Deliver`, `Cancel`) on an `OrderLifecycle` context. Payment execution delegates through Lab 2's `StoreCheckoutFacade` (currency conversion via external HTTP exchange API and fraud/audit decorators), transitions the order safely across strict lifecycle states, supports command undo rollback, and broadcasts every state change to dynamically subscribed customer, warehouse, and analytics observers.

---

## Theoretical Overview: Behavioral Design Patterns

Behavioral design patterns govern algorithms and the assignment of responsibilities and communication between objects. Below are definitions, intents, problems solved, and fit-vs-omission rationale for all **11 behavioral patterns** from the assignment list:

| Pattern | One-Line Intent | Core Problem Solved | Fit vs Omission in This Project |
| :--- | :--- | :--- | :--- |
| **Chain of Responsibility** | Pass a request along a chain of handlers until one of them handles it. | Decouples request sender from multiple potential handlers when the exact handler is determined dynamically at runtime. | **Omitted**: `lab2` already uses sequential [PaymentDecorator](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/decorator/PaymentDecorator.kt#L6) wrappers for fraud/audit pipelines; adding CoR for validation overlaps structurally unless used separately for single-owner refund approval thresholds. |
| **Command** | Turn a request into an object so it can be queued, logged or undone. | Decouples the requester from execution timing, enabling FIFO batching, audit logs, and reversible `undo()` rollbacks. | **Implemented**: Operator/fulfillment actions (`Checkout`, `Pack`, `Ship`, `Cancel`, `UpdatePriority`, `Deliver`) execute through [OrderCommandInvoker](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L8) with queue, audit trail, and undo. |
| **Interpreter** *(good to know)* | Define a grammar and evaluate sentences of a simple language. | Evaluates recurring domain expressions or mini-DSLs by modeling grammar rules as an AST. | **Omitted**: Excluded by assignment rules (*does not count as one of the three*), and store checkout has no custom query/scripting grammar. |
| **Iterator** | Traverse a collection without exposing its internal structure. | Provides a uniform cursor abstraction over custom composite/tree/paginated structures without leaking internal storage. | **Omitted**: [Order.items](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/domain/Models.kt#L15) is a standard Kotlin `List<OrderItem>`; wrapping a built-in list adds pointless boilerplate over Kotlin's native `Iterable`. |
| **Mediator** | Let objects communicate through a central mediator instead of referencing each other. | Prevents chaotic many-to-many coupling among peer UI/domain components by routing peer interactions through one hub. | **Omitted**: [StoreCheckoutFacade](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/facade/StoreCheckoutFacade.kt#L20) already coordinates checkout subsystems; adding a Mediator creates overlapping hubs and God-class risk. **Observer** fits 1-to-many broadcasts cleanly. |
| **Memento** | Capture and restore an object's state without breaking encapsulation. | Saves opaque snapshots of complex mutable originators in a caretaker for point-in-time restoration. | **Omitted**: [Order](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/domain/Models.kt#L12) is an immutable `data class` and lifecycle rollbacks are cleaner via **Command** + **State** transitions without caretaker snapshot proliferation. |
| **Observer** | Notify dependent objects automatically when an object's state changes. | Eliminates hardcoded coupling between a state-changing subject and downstream listeners (alerts, warehouse, analytics). | **Implemented**: [OrderLifecycle](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L16) broadcasts [OrderEvent](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEvent.kt#L6) updates to dynamically subscribed customer, warehouse, and analytics observers. |
| **State** | Change an object's behavior when its internal state changes. | Replaces sprawling `if/switch` state-enum logic with polymorphic state objects that enforce valid transitions. | **Implemented**: Replaces ad-hoc status flags with 6 polymorphic [OrderState](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderState.kt#L9) classes controlling payment, packing, shipping, delivery, and cancellation rules. |
| **Strategy** | Define interchangeable algorithms and choose one at runtime. | Allows swapping algorithmic families cleanly via a common interface without conditional branching in the context. | **Omitted (as new Lab 3 pattern)**: Already introduced in Lab 0/1 as [PricingStrategy](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/domain/Contracts.kt#L6) (`StandardPricingStrategy`, `BulkDiscountPricingStrategy`). Kept as existing domain dependency rather than duplicating earlier labs. |
| **Template Method** | Define an algorithm's skeleton in a base class and let subclasses override specific steps. | Reuses fixed workflow ordering across inheritance hierarchies while customizing individual hooks. | **Omitted**: `lab2` favors composition ([PaymentDecorator](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/decorator/PaymentDecorator.kt#L6) + [StoreCheckoutFacade](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/facade/StoreCheckoutFacade.kt#L20)). Inheritance-locked steps cannot be switched dynamically at runtime. |
| **Visitor** | Add new operations to an object structure without changing its classes. | Uses double dispatch (`accept`/`visit`) to run unrelated operations across a fixed, stable hierarchy of element classes. | **Omitted**: Checkout models (channels, decorators, commands, states) are designed to remain open to adding new element subclasses; Visitor breaks OCP whenever element types grow. |

---

## Architecture Overview

### Complete Class Diagram
The diagram below captures the implemented behavioral patterns and their integration with Lab 1 & Lab 2 classes:

```mermaid
classDiagram
    direction TB

    %% Command Pattern
    class OrderCommand {
        <<interface / Command>>
        +String description
        +Boolean canUndo
        +execute()
        +undo()
    }
    class OrderCommandInvoker {
        <<Invoker>>
        -ArrayDeque~OrderCommand~ commandQueue
        -ArrayDeque~OrderCommand~ undoStack
        -MutableList~String~ historyLog
        +enqueue(OrderCommand)
        +executeNow(OrderCommand)
        +processQueue() Int
        +undoLast() OrderCommand
        +getHistory() List~String~
    }
    OrderCommandInvoker o--> OrderCommand : queues & invokes

    class CheckoutOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }
    class PackOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }
    class ShipOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -String trackingNumber
        +execute()
        +undo()
    }
    class CancelOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -String reason
        +execute()
        +undo()
    }
    class DeliverOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }
    class UpdatePriorityCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -Boolean newPriority
        +execute()
        +undo()
    }
    OrderCommand <|.. CheckoutOrderCommand
    OrderCommand <|.. PackOrderCommand
    OrderCommand <|.. ShipOrderCommand
    OrderCommand <|.. CancelOrderCommand
    OrderCommand <|.. DeliverOrderCommand
    OrderCommand <|.. UpdatePriorityCommand

    %% State Pattern + Observer Subject
    class OrderEventSubject {
        <<interface / Subject>>
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +notifyObservers(OrderEvent)
    }
    class DefaultOrderEventSubject {
        <<SubjectDelegate>>
        -MutableList~OrderObserver~ observers
        -Int dispatchDepth
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +notifyObservers(OrderEvent)
    }
    OrderEventSubject <|.. DefaultOrderEventSubject

    class OrderLifecycle {
        <<Context / Receiver / Subject>>
        +Order order
        -OrderState state
        -CheckoutFacade checkoutFacade
        +String currentStateName
        +pay() CheckoutResponse
        +pack()
        +ship(String)
        +deliver()
        +cancel(String)
        ~transitionTo(OrderState, OrderEvent)
    }
    OrderEventSubject <|.. OrderLifecycle : delegates via by
    OrderLifecycle o--> OrderEventSubject
    OrderLifecycle *--> OrderState : current state
    CheckoutOrderCommand --> OrderLifecycle : delegates
    PackOrderCommand --> OrderLifecycle : delegates
    ShipOrderCommand --> OrderLifecycle : delegates
    CancelOrderCommand --> OrderLifecycle : delegates
    DeliverOrderCommand --> OrderLifecycle : delegates
    UpdatePriorityCommand --> OrderLifecycle : delegates

    %% State Hierarchy
    class OrderState {
        <<interface / State>>
        +String name
        +pay(OrderLifecycle) CheckoutResponse
        +pack(OrderLifecycle)
        +ship(OrderLifecycle, String)
        +deliver(OrderLifecycle)
        +cancel(OrderLifecycle, String)
    }
    class BaseOrderState {
        <<abstract>>
        #reject(OrderLifecycle, String)
    }
    OrderState <|.. BaseOrderState
    BaseOrderState <|-- PendingPaymentState
    BaseOrderState <|-- PaidState
    BaseOrderState <|-- PackedState
    BaseOrderState <|-- ShippedState
    BaseOrderState <|-- DeliveredState
    BaseOrderState <|-- CancelledState

    %% Observer Pattern
    class OrderObserver {
        <<interface / Observer>>
        +onOrderEvent(OrderEvent)
    }
    OrderEventSubject o--> OrderObserver : notifies
    OrderObserver <|.. CustomerNotificationObserver
    OrderObserver <|.. WarehouseDispatchObserver
    OrderObserver <|.. AnalyticsMetricsObserver

    %% Lab 2 Structural Integration
    class CheckoutFacade {
        <<interface / Lab 2 Facade>>
        +checkoutOrder(Order, Boolean, String) CheckoutResponse
    }
    OrderLifecycle --> CheckoutFacade : PendingPaymentState.pay()
```

---

## Detailed Pattern Breakdown

### 1. State Pattern
> *Change an object's behavior when its internal state changes.*

#### Status: PASS

#### Motivation & Role in Domain
In Lab 2, `Order` was a static snapshot once payment finished. In a real store fulfillment lifecycle, an order moves through distinct operational phases: `PENDING_PAYMENT`, `PAID`, `PACKED`, `SHIPPED`, `DELIVERED`, and `CANCELLED`. Allowed operations depend strictly on the current phase: packing is invalid before payment, shipping requires packing first, cancellation is rejected once shipped, and delivered orders are immutable. Encoding these rules with `when`/`if` branches inside `OrderLifecycle` creates fragile monolithic code. The State pattern encapsulates each phase's valid transitions and error handling into isolated polymorphic classes.

#### Pattern Structure & UML Class Diagram

```mermaid
classDiagram
    direction TB

    class OrderLifecycle {
        <<Context>>
        +Order order
        -OrderState state
        +String currentStateName
        +pay() CheckoutResponse
        +pack()
        +ship(String)
        +deliver()
        +cancel(String)
        +refundPayment()
        +unpack()
        +recallShipment()
        +reopenCancelled()
        ~transitionTo(OrderState, OrderEvent)
    }

    class OrderState {
        <<interface / State>>
        +String name
        +updatePriority(OrderLifecycle, Boolean)
        +pay(OrderLifecycle) CheckoutResponse
        +refundPayment(OrderLifecycle)
        +pack(OrderLifecycle)
        +unpack(OrderLifecycle)
        +ship(OrderLifecycle, String)
        +recallShipment(OrderLifecycle)
        +deliver(OrderLifecycle)
        +cancel(OrderLifecycle, String)
        +reopen(OrderLifecycle)
    }

    class BaseOrderState {
        <<abstract>>
        #reject(OrderLifecycle, String)
    }

    class PendingPaymentState {
        <<ConcreteState>>
        +updatePriority(...)
        +pay(...)
        +cancel(...)
    }
    class PaidState {
        <<ConcreteState>>
        +pack(...)
        +refundPayment(...)
        +cancel(...)
    }
    class PackedState {
        <<ConcreteState>>
        +ship(...)
        +unpack(...)
        +cancel(...)
    }
    class ShippedState {
        <<ConcreteState>>
        +String trackingNumber
        +deliver(...)
        +recallShipment(...)
    }
    class DeliveredState {
        <<ConcreteState (Terminal)>>
    }
    class CancelledState {
        <<ConcreteState>>
        +String reason
        -OrderState previousState
        +reopen(...)
    }

    OrderLifecycle *-- OrderState : delegates all actions
    OrderState <|.. BaseOrderState
    BaseOrderState <|-- PendingPaymentState
    BaseOrderState <|-- PaidState
    BaseOrderState <|-- PackedState
    BaseOrderState <|-- ShippedState
    BaseOrderState <|-- DeliveredState
    BaseOrderState <|-- CancelledState
```

#### Analysis & Implementation Details
- **Context (`OrderLifecycle`)**: Contains zero state-enum branching. Every method delegates directly to `state.action(this, ...)`.
- **State Interface & Base (`OrderState` / `BaseOrderState`)**: Defines all lifecycle operations and provides uniform rejection (`IllegalStateException`) for transitions disallowed in a given state.
- **Concrete States (6 states)**:
  - [`PendingPaymentState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PendingPaymentState.kt#L10): Allows priority modification, delegates `pay()` to Lab 2's `CheckoutFacade`, transitions to `PaidState` on success (or stays in `PENDING_PAYMENT` on fraud rejection), and allows cancellation.
  - [`PaidState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PaidState.kt#L9): Allows `pack()` -> `PackedState`, `refundPayment()` -> `PendingPaymentState`, and `cancel()`.
  - [`PackedState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/PackedState.kt#L9): Allows `ship(trackingNumber)` -> `ShippedState`, `unpack()` -> `PaidState`, and `cancel()`.
  - [`ShippedState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/ShippedState.kt#L9): Allows `deliver()` -> `DeliveredState` and `recallShipment()` -> `PackedState`; rejects `cancel()`.
  - [`DeliveredState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/DeliveredState.kt#L7): Terminal state rejecting all transitions.
  - [`CancelledState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/CancelledState.kt#L9): Retains `previousState` to support `reopen()` undo back to the exact prior state.

#### Key Code Reference
```kotlin
// src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L35-L53
    fun updatePriority(priority: Boolean) = state.updatePriority(this, priority)
    fun pay(): CheckoutResponse = state.pay(this)
    fun refundPayment() = state.refundPayment(this)
    fun pack() = state.pack(this)
    fun unpack() = state.unpack(this)
    fun ship(trackingNumber: String) = state.ship(this, trackingNumber)
    fun recallShipment() = state.recallShipment(this)
    fun deliver() = state.deliver(this)
    fun cancel(reason: String) = state.cancel(this, reason)
    fun reopenCancelled() = state.reopen(this)

    internal fun transitionTo(newState: OrderState, event: OrderEvent) {
        state = newState
        notifyObservers(event)
    }

    internal fun emitEvent(event: OrderEvent) {
        notifyObservers(event)
    }
```
*Why this makes the pattern work*: `OrderLifecycle` delegates every lifecycle call unconditionally to its `state` reference without any `if` or `when` inspection, while each concrete state triggers `transitionTo(newState, event)` to change behavior at runtime and announce the transition to observers.

#### Unit Tests & Verification
Verified via [`StatePatternTest.kt`](file:///home/ilie/Documents/tmps/lab3/src/test/kotlin/com/tmps/lab3/StatePatternTest.kt):
1. `testStateAllowsValidTransitionsFromPendingToDelivered`: Verifies the full happy-path transition chain `PENDING_PAYMENT -> PAID -> PACKED -> SHIPPED -> DELIVERED`.
2. `testStateRejectsForbiddenTransitionsAcrossLifecycle`: Verifies `IllegalStateException` is thrown for illegal operations (`pack`/`ship`/`deliver` before payment, `ship` before pack, `cancel` while `SHIPPED`, and all actions in terminal `DELIVERED`).
3. `testStateReopenFromCancelledRestoresExactPriorState`: Verifies cancelling from `PAID` transitions to `CANCELLED`, and `reopenCancelled()` restores `PAID`.

Execution log:
```
State Pattern Tests:
Running StatePatternTest: testStateAllowsValidTransitionsFromPendingToDelivered ... PASSED (21.99 ms)
Running StatePatternTest: testStateRejectsForbiddenTransitionsAcrossLifecycle ... PASSED (6.38 ms)
Running StatePatternTest: testStateReopenFromCancelledRestoresExactPriorState ... PASSED (1.11 ms)
```

---

### 2. Observer Pattern
> *Notify dependent objects automatically when an object's state changes.*

#### Status: PASS

#### Motivation & Role in Domain
When an order transitions between lifecycle phases (payment cleared, failed fraud screening, packed, shipped, delivered, cancelled, or reverted), multiple unrelated consumers react independently: customer notifications, warehouse picking/dispatch queues, and business analytics metrics. Hardcoding references to those modules inside `OrderLifecycle` or concrete `OrderState` classes violates SRP and OCP. The Observer pattern lets any subscriber register or detach at runtime via the `OrderObserver` interface.

#### Pattern Structure & UML Class Diagram

```mermaid
classDiagram
    direction TB

    class OrderEventSubject {
        <<interface / Subject>>
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +notifyObservers(OrderEvent)
        +subscriberCount() Int
    }

    class DefaultOrderEventSubject {
        <<ConcreteSubjectDelegate>>
        -MutableList~OrderObserver~ observers
        -Int dispatchDepth
        +subscribe(OrderObserver)
        +unsubscribe(OrderObserver)
        +notifyObservers(OrderEvent)
        +subscriberCount() Int
    }

    class OrderLifecycle {
        <<Subject (via Kotlin delegation)>>
    }

    class OrderObserver {
        <<interface / Observer>>
        +onOrderEvent(OrderEvent)
    }

    class CustomerNotificationObserver {
        <<ConcreteObserver>>
        +MutableList~String~ sentMessages
        +onOrderEvent(OrderEvent)
    }

    class WarehouseDispatchObserver {
        <<ConcreteObserver>>
        +MutableSet~Long~ pendingPickQueue
        +MutableSet~Long~ packedReadyQueue
        +MutableMap~Long, String~ shippedTracking
        +onOrderEvent(OrderEvent)
    }

    class AnalyticsMetricsObserver {
        <<ConcreteObserver>>
        +Int totalEventsObserved
        +Int paidOrdersCount
        +Int failedPaymentsCount
        +Int deliveredOrdersCount
        +Int cancelledOrdersCount
        +Double totalBaseRevenueMdl
        +onOrderEvent(OrderEvent)
    }

    OrderEventSubject <|.. DefaultOrderEventSubject
    OrderEventSubject <|.. OrderLifecycle : delegates to
    DefaultOrderEventSubject o--> OrderObserver : maintains & notifies
    OrderObserver <|.. CustomerNotificationObserver
    OrderObserver <|.. WarehouseDispatchObserver
    OrderObserver <|.. AnalyticsMetricsObserver
```

#### Analysis & Implementation Details
- **Subject Interface & Implementation**: [`OrderEventSubject`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L8) and [`DefaultOrderEventSubject`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L21) manage subscription lists idempotently, support runtime `unsubscribe`, iterate over an immutable snapshot (`observers.toList()`), and enforce a `maxDispatchDepth` re-entrancy guard to prevent infinite notification loops.
- **Observer Contract**: [`OrderObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderObserver.kt#L8) accepts immutable [`OrderEvent`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEvent.kt#L6) sealed instances.
- **Concrete Observers**:
  - [`CustomerNotificationObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/CustomerNotificationObserver.kt#L7): Formats customer alerts for every status change.
  - [`WarehouseDispatchObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/WarehouseDispatchObserver.kt#L7): Manages physical pick/pack/ship queues and inventory release on cancel or rollback.
  - [`AnalyticsMetricsObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/AnalyticsMetricsObserver.kt#L7): Aggregates paid/failed/delivered/cancelled counts and base MDL revenue.

#### Key Code Reference
```kotlin
// src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L28-L51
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
```
*Why this makes the pattern work*: `DefaultOrderEventSubject` holds only `OrderObserver` abstractions, supports dynamic registration/removal, iterates a defensive copy so unsubscribe during dispatch never throws `ConcurrentModificationException`, and guards `dispatchDepth` to break infinite recursive update cycles.

#### Unit Tests & Verification
Verified via [`ObserverPatternTest.kt`](file:///home/ilie/Documents/tmps/lab3/src/test/kotlin/com/tmps/lab3/ObserverPatternTest.kt):
1. `testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot`: Proves multiple subscribers receive notifications and unsubscribed observers stop receiving subsequent events immediately.
2. `testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops`: Proves duplicate subscription is idempotent and a recursive observer calling `notifyObservers()` terminates safely at `maxDispatchDepth`.
3. `testConcreteObserversUpdateStateAndMetricsProperly`: Proves `CustomerNotificationObserver`, `WarehouseDispatchObserver`, and `AnalyticsMetricsObserver` record accurate alerts, queues, and revenue across events.

Execution log:
```
Observer Pattern Tests:
Running ObserverPatternTest: testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot ... PASSED (1.81 ms)
Running ObserverPatternTest: testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops ... PASSED (3.44 ms)
Running ObserverPatternTest: testConcreteObserversUpdateStateAndMetricsProperly ... PASSED (3.09 ms)
```

---

### 3. Command Pattern
> *Turn a request into an object so it can be queued, logged or undone.*

#### Status: PASS

#### Motivation & Role in Domain
Backoffice and fulfillment operators perform multi-step operations against orders (adjusting priority, executing checkout payment, packing, shipping, cancelling, delivering). Rather than calling receiver methods directly—which prevents batching, audit history, and rollback—encapsulating each request as an [`OrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommand.kt#L8) lets [`OrderCommandInvoker`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L8) queue commands in FIFO order, record a complete execution audit log, and roll back mistakes cleanly in LIFO order via `undoLast()`.

#### Pattern Structure & UML Class Diagram

```mermaid
classDiagram
    direction TB

    class OrderCommandInvoker {
        <<Invoker>>
        -ArrayDeque~OrderCommand~ commandQueue
        -ArrayDeque~OrderCommand~ undoStack
        -MutableList~String~ historyLog
        +enqueue(OrderCommand)
        +executeNow(OrderCommand)
        +processQueue() Int
        +undoLast() OrderCommand
        +getHistory() List~String~
    }

    class OrderCommand {
        <<interface / Command>>
        +String description
        +Boolean canUndo
        +execute()
        +undo()
    }

    class OrderLifecycle {
        <<Receiver>>
        +updatePriority(Boolean)
        +pay() CheckoutResponse
        +refundPayment()
        +pack()
        +unpack()
        +ship(String)
        +recallShipment()
        +deliver()
        +cancel(String)
        +reopenCancelled()
    }

    class UpdatePriorityCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -Boolean newPriority
        -Boolean previousPriority
        +execute()
        +undo()
    }
    class CheckoutOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }
    class PackOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }
    class ShipOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -String trackingNumber
        +execute()
        +undo()
    }
    class CancelOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        -String reason
        +execute()
        +undo()
    }
    class DeliverOrderCommand {
        <<ConcreteCommand>>
        -OrderLifecycle receiver
        +execute()
        +undo()
    }

    OrderCommandInvoker o--> OrderCommand : queues & stores undoStack
    OrderCommand <|.. UpdatePriorityCommand
    OrderCommand <|.. CheckoutOrderCommand
    OrderCommand <|.. PackOrderCommand
    OrderCommand <|.. ShipOrderCommand
    OrderCommand <|.. CancelOrderCommand
    OrderCommand <|.. DeliverOrderCommand
    UpdatePriorityCommand --> OrderLifecycle : delegates to
    CheckoutOrderCommand --> OrderLifecycle : delegates to
    PackOrderCommand --> OrderLifecycle : delegates to
    ShipOrderCommand --> OrderLifecycle : delegates to
    CancelOrderCommand --> OrderLifecycle : delegates to
    DeliverOrderCommand --> OrderLifecycle : delegates to
```

#### Analysis & Implementation Details
- **Command Contract**: [`OrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommand.kt#L8) exposes `description`, `canUndo`, `execute()`, and `undo()`.
- **Invoker (`OrderCommandInvoker`)**: Supports deferred FIFO queue batching (`enqueue` + `processQueue`), immediate execution (`executeNow`), complete execution history (`getHistory`), and atomic LIFO undo rollback (`undoLast` only pops after `command.undo()` succeeds).
- **Receiver Separation**: All business logic, payment facade invocation, state guards, and observer broadcasting stay inside the Receiver ([`OrderLifecycle`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L16)), while concrete commands remain thin request wrappers.
- **Concrete Commands (6 commands)**: `UpdatePriorityCommand`, `CheckoutOrderCommand`, `PackOrderCommand`, `ShipOrderCommand`, `CancelOrderCommand` (all reversible), and `DeliverOrderCommand` (`canUndo = false` since delivery confirmation is terminal).

#### Key Code Reference
```kotlin
// src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L18-L48
    fun executeNow(command: OrderCommand) {
        try {
            command.execute()
            historyLog.add("EXECUTED: ${command.description}")
            if (command.canUndo) {
                undoStack.addLast(command)
            }
        } catch (e: RuntimeException) {
            historyLog.add("FAILED: ${command.description} (${e.message})")
            throw e
        }
    }

    fun processQueue(): Int {
        var processed = 0
        while (commandQueue.isNotEmpty()) {
            val next = commandQueue.removeFirst()
            executeNow(next)
            processed++
        }
        return processed
    }

    fun undoLast(): OrderCommand? {
        if (undoStack.isEmpty()) return null
        val command = undoStack.last()
        command.undo()
        undoStack.removeLast()
        historyLog.add("UNDONE: ${command.description}")
        return command
    }
```
```kotlin
// src/main/kotlin/com/tmps/lab3/patterns/command/ShipOrderCommand.kt#L22-L31
    override fun execute() {
        receiver.ship(trackingNumber)
        executed = true
    }

    override fun undo() {
        check(executed) { "Cannot undo ShipOrderCommand before execution." }
        receiver.recallShipment()
        executed = false
    }
```
*Why this makes the pattern work*: `OrderCommandInvoker` operates exclusively on the `OrderCommand` interface to enqueue, execute, log, and undo commands in LIFO order, while each concrete command delegates domain actions and rollback (`ship` / `recallShipment`) to the `OrderLifecycle` receiver.

#### Unit Tests & Verification
Verified via [`CommandPatternTest.kt`](file:///home/ilie/Documents/tmps/lab3/src/test/kotlin/com/tmps/lab3/CommandPatternTest.kt):
1. `testExecutingAndUndoingCommandsRestoresOriginalState`: Proves `UpdatePriorityCommand`, `CheckoutOrderCommand`, and `CancelOrderCommand` restore the exact prior priority/state when undone.
2. `testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder`: Proves queuing 4 commands processes them sequentially in FIFO order (`SHIPPED`), and 4 calls to `undoLast()` unwind back through `PACKED -> PAID -> PENDING_PAYMENT -> priority=false`.
3. `testIrreversibleDeliveryCommandCannotBeUndone`: Proves `DeliverOrderCommand` reports `canUndo = false` and throws `IllegalStateException` on direct `undo()`.

Execution log:
```
Command Pattern Tests:
Running CommandPatternTest: testExecutingAndUndoingCommandsRestoresOriginalState ... PASSED (4.17 ms)
Running CommandPatternTest: testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder ... PASSED (11.41 ms)
Running CommandPatternTest: testIrreversibleDeliveryCommandCannotBeUndone ... PASSED (0.41 ms)
```

---

## Pattern Interaction & Execution Verification

### Unified Sequence Diagram
The sequence diagram below traces one complete flow across Lab 1 (Builder, Abstract Factory), Lab 2 (Facade, Adapter, Decorators), and Lab 3 (Command, State, Observer):

```mermaid
sequenceDiagram
    autonumber
    actor Operator
    participant Invoker as OrderCommandInvoker (Command)
    participant Cmd as CheckoutOrderCommand (Command)
    participant Context as OrderLifecycle (State & Subject)
    participant State as PendingPaymentState (State)
    participant Facade as StoreCheckoutFacade (Lab 2 Facade)
    participant Adapter as HttpCurrencyExchangeAdapter (Lab 2 Adapter)
    participant Decorators as Fraud + Audit Decorators (Lab 2)
    participant Observers as Customer + Warehouse + Analytics (Observer)

    Operator->>Invoker: enqueue(CheckoutOrderCommand) & processQueue()
    Invoker->>Cmd: execute()
    Cmd->>Context: pay()
    Context->>State: pay(context)
    State->>Facade: checkoutOrder(order, isWholesale=false, "EUR")
    Facade->>Adapter: convert(baseTotal, "MDL", "EUR")
    Adapter-->>Facade: 110.54 EUR
    Facade->>Decorators: processPayment(3001, "Ion Creanga", 110.54, "EUR")
    Decorators-->>Facade: PaymentResult.Success
    Facade-->>State: CheckoutResponse.Success
    State->>Context: transitionTo(PaidState, PaymentSucceeded)
    Context->>Observers: onOrderEvent(PaymentSucceeded)
    Observers-->>Context: alerts sent, warehouse queued, metrics updated
    Cmd-->>Invoker: execution complete (pushed to undoStack)
```

### Integration Tests & CLI Execution Log
Verified via [`IntegrationFlowTest.kt`](file:///home/ilie/Documents/tmps/lab3/src/test/kotlin/com/tmps/lab3/IntegrationFlowTest.kt):
- `testFullCrossLabInteractionCommandFacadeAdapterDecoratorStateObserver`: Proves queued commands drive `OrderLifecycle` through Lab 2's Facade/Adapter/Decorator checkout into `SHIPPED` while notifying all three concrete observers.
- `testFraudRejectionKeepsPendingStateAndNotifiesObservers`: Proves fraud interception keeps `PENDING_PAYMENT`, notifies observers of `PaymentFailed`, and does not push failed checkout onto the undo stack.

Full test suite execution (`./test.sh`):
```
TMPS Lab 3: Automated Unit Test Suite
Verifying State, Observer, Command, and Cross-Lab Integration

State Pattern Tests:
Running StatePatternTest: testStateAllowsValidTransitionsFromPendingToDelivered ... PASSED (21.99 ms)
Running StatePatternTest: testStateRejectsForbiddenTransitionsAcrossLifecycle ... PASSED (6.38 ms)
Running StatePatternTest: testStateReopenFromCancelledRestoresExactPriorState ... PASSED (1.11 ms)

Observer Pattern Tests:
Running ObserverPatternTest: testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot ... PASSED (1.81 ms)
Running ObserverPatternTest: testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops ... PASSED (3.44 ms)
Running ObserverPatternTest: testConcreteObserversUpdateStateAndMetricsProperly ... PASSED (3.09 ms)

Command Pattern Tests:
Running CommandPatternTest: testExecutingAndUndoingCommandsRestoresOriginalState ... PASSED (4.17 ms)
Running CommandPatternTest: testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder ... PASSED (11.41 ms)
Running CommandPatternTest: testIrreversibleDeliveryCommandCannotBeUndone ... PASSED (0.41 ms)

Integration Flow Tests:
Running IntegrationFlowTest: testFullCrossLabInteractionCommandFacadeAdapterDecoratorStateObserver ... PASSED (27.16 ms)
Running IntegrationFlowTest: testFraudRejectionKeepsPendingStateAndNotifiesObservers ... PASSED (1.43 ms)

Test Summary: 11 run, 11 passed, 0 failed.
```

Full CLI demo execution (`./run.sh`):
```
TMPS Lab 3: Behavioral Design Patterns Demonstration (Kotlin)
Behavioral Patterns: State, Observer, Command (building on Lab 0, Lab 1, and Lab 2)

Scenario 1: Queued Commands, Full Checkout Pipeline (EUR), State Flow, and Runtime Unsubscribe
Initial State for Order #3001: PENDING_PAYMENT (Subscribers: 3)
Processing 4 queued commands...
  Customer Alert [Order #3001]: Priority set to HIGH.
  Audit: Starting payment for Order #3001 | Client: Ion Creanga | Amount: 110.54 EUR
  Audit: Success - TxRef=INTERNAL-TX-482DB7D4 settled in 2.99 ms
RETAIL RECEIPT
Store: TechStore Chisinau
Order ID: #3001
Customer: Ion Creanga
Priority: Yes
Items:
  Ergonomic Keyboard x1 @ 1200.00 MDL = 1200.00 MDL
  Wireless Gaming Mouse x1 @ 650.00 MDL = 650.00 MDL
Total (incl. 20% VAT): 2220.00 MDL
  Customer Alert [Order #3001]: Payment confirmed (110.54 EUR, Tx INTERNAL-TX-482DB7D4).
  Warehouse [Order #3001]: Payment cleared. Added to picking queue.
  Customer Alert [Order #3001]: Your 2 item(s) are packed and ready for dispatch.
  Warehouse [Order #3001]: Packed (2 units). Staged at loading bay.
  Customer Alert [Order #3001]: Order shipped via courier. Tracking: MD-TRACK-3001.
  Warehouse [Order #3001]: Dispatched to Str. Stefan cel Mare 168, Chisinau (Tracking: MD-TRACK-3001).
Current State after queue: SHIPPED
Unsubscribing WarehouseDispatchObserver at runtime before delivery confirmation...
Active subscribers: 2
  Customer Alert [Order #3001]: Order delivered. Thank you for shopping with us.
Final State for Order #3001: DELIVERED

Scenario 2: Wholesale Order (USD), Forbidden Transition Protection, and Command Undo
  Audit: Starting payment for Order #3002 | Client: Moldova AgroTech SRL | Amount: 415.33 USD
  Audit: Success - TxRef=INTERNAL-TX-54D744C5 settled in 0.12 ms
COMMERCIAL INVOICE (B2B)
Issuer: TechStore Chisinau
Invoice Ref: INV-3002
Client: Moldova AgroTech SRL
Shipping Destination: Parcul Industrial Tracom, Chisinau
Total Units: 30
Line Items:
  [ITEM] Industrial Sensor Node    Qty: 15   Unit: 450.00 MDL
  [ITEM] Mounting Brackets Pack    Qty: 15   Unit: 50.00 MDL
Accounting Summary:
  Gross Subtotal:     7500.00 MDL
  Bulk Discount (15%): -1125.00 MDL
  Tax (VAT 20%):       +1275.00 MDL
  Final Invoice Due:  7650.00 MDL
  Customer Alert [Order #3002]: Payment confirmed (415.33 USD, Tx INTERNAL-TX-54D744C5).
  Warehouse [Order #3002]: Payment cleared. Added to picking queue.
  Customer Alert [Order #3002]: Your 30 item(s) are packed and ready for dispatch.
  Warehouse [Order #3002]: Packed (30 units). Staged at loading bay.
  Customer Alert [Order #3002]: Order shipped via courier. Tracking: MD-B2B-9002.
  Warehouse [Order #3002]: Dispatched to Parcul Industrial Tracom, Chisinau (Tracking: MD-B2B-9002).
State before attempted cancel: SHIPPED
State guard rejected invalid transition: Cannot cancel order #3002 while in state 'SHIPPED'.
Undoing ShipOrderCommand and PackOrderCommand via CommandInvoker...
  Customer Alert [Order #3002]: Status updated from SHIPPED back to PACKED (Shipment MD-B2B-9002 recalled before courier departure).
  Warehouse [Order #3002]: Reverted from SHIPPED to PACKED (Shipment MD-B2B-9002 recalled before courier departure).
State after 1st undo: PACKED
  Customer Alert [Order #3002]: Status updated from PACKED back to PAID (Order unpacked back to warehouse queue).
  Warehouse [Order #3002]: Reverted from PACKED to PAID (Order unpacked back to warehouse queue).
State after 2nd undo: PAID
Cancelling paid order and then undoing cancellation...
  Customer Alert [Order #3002]: Order cancelled (Customer adjusted order quantity (refund initiated)).
  Warehouse [Order #3002]: Order cancelled. Releasing reserved inventory.
State after cancel: CANCELLED
  Customer Alert [Order #3002]: Status updated from CANCELLED back to PAID (Cancellation 'Customer adjusted order quantity' undone).
  Warehouse [Order #3002]: Reverted from CANCELLED to PAID (Cancellation 'Customer adjusted order quantity' undone).
State after undoing cancel: PAID

Scenario 3: Fraud Rejection Keeps State Safe and Notifies Observers
  Customer Alert [Order #3003]: Payment declined (FRAUD_LIMIT_EXCEEDED - Transaction amount 9772.56 USD exceeds safety ceiling of 5000.00 USD).
State after fraud block: PENDING_PAYMENT

Analytics Metrics Summary:
  Total events observed: 13
  Paid orders:           2
  Failed payments:       1
  Delivered orders:      1
  Cancelled orders:      0
  Base revenue (MDL):    9870.00

Command Invoker Audit History (18 entries):
  QUEUED: Set priority=true for Order #3001
  QUEUED: Checkout & Pay Order #3001 (EUR)
  QUEUED: Pack Order #3001
  QUEUED: Ship Order #3001 (Tracking: MD-TRACK-3001)
  EXECUTED: Set priority=true for Order #3001
  EXECUTED: Checkout & Pay Order #3001 (EUR)
  EXECUTED: Pack Order #3001
  EXECUTED: Ship Order #3001 (Tracking: MD-TRACK-3001)
  EXECUTED: Deliver Order #3001
  EXECUTED: Checkout & Pay Order #3002 (USD)
  EXECUTED: Pack Order #3002
  EXECUTED: Ship Order #3002 (Tracking: MD-B2B-9002)
  FAILED: Cancel Order #3002 (Late cancellation request) (Cannot cancel order #3002 while in state 'SHIPPED'.)
  UNDONE: Ship Order #3002 (Tracking: MD-B2B-9002)
  UNDONE: Pack Order #3002
  EXECUTED: Cancel Order #3002 (Customer adjusted order quantity)
  UNDONE: Cancel Order #3002 (Customer adjusted order quantity)
  EXECUTED: Checkout & Pay Order #3003 (USD)

Demonstration finished successfully.
```

---

## Common Pitfalls Avoided

| Pattern | Pitfall Warned in Guidelines | How This Implementation Avoided It |
| :--- | :--- | :--- |
| **State** | *A `switch` on a state enum inside the context instead of state classes; transitions scattered in client code.* | [`OrderLifecycle`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L16) holds no state enum and has zero `when`/`if` branches. All rules and transitions reside inside 6 concrete [`OrderState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderState.kt#L9) subclasses. |
| **Observer** | *The subject depends on concrete observer classes; observers cannot unsubscribe; notifications trigger endless update loops.* | [`DefaultOrderEventSubject`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L21) depends strictly on [`OrderObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderObserver.kt#L8), supports runtime `unsubscribe`, uses snapshot iteration, and enforces `maxDispatchDepth` against recursive loops. |
| **Command** | *Commands only wrap a method call with no undo, queue or history; business logic lives in the command instead of the receiver.* | [`OrderCommandInvoker`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L8) provides FIFO batch queuing, audit history logging, and LIFO `undo()`. Domain logic stays in `OrderLifecycle` and `StoreCheckoutFacade`. |
| **Any Pattern** | *Patterns live in isolated demos and never interact; code copied from tutorials.* | All patterns cooperate in a single lifecycle pipeline (`Command -> Facade/Adapter/Decorator -> State -> Observer`) extending the Lab 0/1/2 e-commerce codebase. |

---

## Conclusions & Retrospective

### What Was Harder Than Expected
- **Reconciling Strict State Rules with Command Undo**: Preventing illegal state transitions (such as cancelling a shipped order) while still allowing legitimate operator rollback (`undo()`) required designing rollback capabilities (`unpack`, `recallShipment`, `refundPayment`, `reopen`) directly into the `OrderState` polymorphism rather than letting commands forcibly mutate `OrderLifecycle`'s internal state field.
- **Preserving Order Identity Across Facade and Lifecycle**: In Lab 2, `StoreCheckoutFacade.checkout(request)` instantiated a fresh `Order` via `OrderBuilder` on every call. Extending `CheckoutFacade` with `checkoutOrder(order, isWholesale, targetCurrency)` kept Lab 2 compatibility intact while ensuring `PendingPaymentState` settles the exact `Order` tracked by `OrderLifecycle`.

### What Would Be Designed Differently
- **Persistent Event Store & Command Replay**: Instead of keeping `historyLog` and `undoStack` purely in memory, commands and `OrderEvent` payloads could be serialized to an append-only event log to enable crash recovery and cross-session audit replay.
- **Externalized Policy Config for Refund Windows**: Reopening cancelled orders or recalling shipments currently permits rollback unconditionally while in `CANCELLED` or `SHIPPED`; adding configurable time windows or role permissions would mirror production backoffice constraints more closely.

---

## Pattern Summary Matrix

| Pattern | Implementing Types | Role & Domain Value | GoF Classification |
| :--- | :--- | :--- | :--- |
| **State** | [`OrderState`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderState.kt#L9), [`OrderLifecycle`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/state/OrderLifecycle.kt#L16), 6 Concrete States | Enforces strict phase-dependent transitions (`PENDING_PAYMENT` -> `PAID` -> `PACKED` -> `SHIPPED` -> `DELIVERED` / `CANCELLED`) without conditional branching. | Behavioral (Object) |
| **Observer** | [`OrderEventSubject`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderEventSubject.kt#L8), [`OrderObserver`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/observer/OrderObserver.kt#L8), 3 Concrete Observers | Broadcasts lifecycle events to dynamically subscribed customer, warehouse, and analytics consumers with loop protection. | Behavioral (Object) |
| **Command** | [`OrderCommand`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommand.kt#L8), [`OrderCommandInvoker`](file:///home/ilie/Documents/tmps/lab3/src/main/kotlin/com/tmps/lab3/patterns/command/OrderCommandInvoker.kt#L8), 6 Concrete Commands | Encapsulates order operations for FIFO queuing, audit history tracking, and LIFO undo rollback. | Behavioral (Object) |
