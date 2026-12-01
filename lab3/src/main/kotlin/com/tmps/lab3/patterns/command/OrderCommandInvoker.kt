package com.tmps.lab3.patterns.command

/**
 * Command Pattern (Invoker):
 * Coordinates immediate execution, FIFO batch queuing, execution audit history,
 * and LIFO rollback via [undoLast]. Depends exclusively on the [OrderCommand] interface.
 */
class OrderCommandInvoker {
    private val commandQueue: ArrayDeque<OrderCommand> = ArrayDeque()
    private val undoStack: ArrayDeque<OrderCommand> = ArrayDeque()
    private val historyLog: MutableList<String> = mutableListOf()

    fun enqueue(command: OrderCommand) {
        commandQueue.addLast(command)
        historyLog.add("QUEUED: ${command.description}")
    }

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

    fun getQueuedCount(): Int = commandQueue.size
    fun getUndoStackSize(): Int = undoStack.size
    fun getHistory(): List<String> = historyLog.toList()
}
