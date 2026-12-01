package com.tmps.lab3

import kotlin.system.exitProcess

fun main() {
    println("TMPS Lab 3: Automated Unit Test Suite")
    println("Verifying State, Observer, Command, and Cross-Lab Integration")
    println()

    var totalTests = 0
    var passedTests = 0
    var failedTests = 0

    fun runTest(suiteName: String, testName: String, testFn: () -> Unit) {
        totalTests++
        val formattedTitle = "$suiteName: $testName"
        print("Running $formattedTitle ... ")
        try {
            val start = System.nanoTime()
            testFn()
            val elapsedMs = (System.nanoTime() - start) / 1_000_000.0
            println("PASSED (${"%.2f".format(elapsedMs)} ms)")
            passedTests++
        } catch (t: Throwable) {
            println("FAILED")
            println("  Error: ${t.message}")
            t.printStackTrace()
            failedTests++
        }
    }

    println("State Pattern Tests:")
    val stateSuite = StatePatternTest()
    runTest("StatePatternTest", "testStateAllowsValidTransitionsFromPendingToDelivered") {
        stateSuite.testStateAllowsValidTransitionsFromPendingToDelivered()
    }
    runTest("StatePatternTest", "testStateRejectsForbiddenTransitionsAcrossLifecycle") {
        stateSuite.testStateRejectsForbiddenTransitionsAcrossLifecycle()
    }
    runTest("StatePatternTest", "testStateReopenFromCancelledRestoresExactPriorState") {
        stateSuite.testStateReopenFromCancelledRestoresExactPriorState()
    }
    println()

    println("Observer Pattern Tests:")
    val observerSuite = ObserverPatternTest()
    runTest("ObserverPatternTest", "testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot") {
        observerSuite.testAllSubscribedObserversReceiveEventsAndUnsubscribedDoNot()
    }
    runTest("ObserverPatternTest", "testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops") {
        observerSuite.testSubjectPreventsDuplicateSubscriptionsAndEndlessNotificationLoops()
    }
    runTest("ObserverPatternTest", "testConcreteObserversUpdateStateAndMetricsProperly") {
        observerSuite.testConcreteObserversUpdateStateAndMetricsProperly()
    }
    println()

    println("Command Pattern Tests:")
    val commandSuite = CommandPatternTest()
    runTest("CommandPatternTest", "testExecutingAndUndoingCommandsRestoresOriginalState") {
        commandSuite.testExecutingAndUndoingCommandsRestoresOriginalState()
    }
    runTest("CommandPatternTest", "testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder") {
        commandSuite.testCommandInvokerQueuesProcessesFifoAndUndoesLifoOrder()
    }
    runTest("CommandPatternTest", "testIrreversibleDeliveryCommandCannotBeUndone") {
        commandSuite.testIrreversibleDeliveryCommandCannotBeUndone()
    }
    println()

    println("Integration Flow Tests:")
    val integrationSuite = IntegrationFlowTest()
    runTest("IntegrationFlowTest", "testFullCrossLabInteractionCommandFacadeAdapterDecoratorStateObserver") {
        integrationSuite.testFullCrossLabInteractionCommandFacadeAdapterDecoratorStateObserver()
    }
    runTest("IntegrationFlowTest", "testFraudRejectionKeepsPendingStateAndNotifiesObservers") {
        integrationSuite.testFraudRejectionKeepsPendingStateAndNotifiesObservers()
    }
    println()

    println("Test Summary: $totalTests run, $passedTests passed, $failedTests failed.")

    if (failedTests > 0) {
        exitProcess(1)
    }
}
