package org.example

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

/** Console output captured while running a block, plus the block's result. */
data class ConsoleRun<T>(val result: T, val output: String)

/**
 * Runs [block] with stdin fed from [lines] (one per line) and stdout captured.
 * Restores the original streams afterwards.
 */
fun <T> withConsole(vararg lines: String, block: () -> T): ConsoleRun<T> {
    val originalIn = System.`in`
    val originalOut = System.out
    val buffer = ByteArrayOutputStream()
    try {
        System.setIn(ByteArrayInputStream(lines.joinToString("\n", postfix = "\n").toByteArray()))
        System.setOut(PrintStream(buffer, true))
        val result = block()
        return ConsoleRun(result, buffer.toString())
    } finally {
        System.setIn(originalIn)
        System.setOut(originalOut)
    }
}
