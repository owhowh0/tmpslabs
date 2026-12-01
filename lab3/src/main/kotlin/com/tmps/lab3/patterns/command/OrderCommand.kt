package com.tmps.lab3.patterns.command

/**
 * Command Pattern (Command Interface):
 * Encapsulates an order lifecycle action as a standalone object so it can be
 * queued, logged in execution history, and undone.
 */
interface OrderCommand {
    val description: String
    val canUndo: Boolean get() = true

    fun execute()
    fun undo()
}
