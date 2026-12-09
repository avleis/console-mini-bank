package org.example.ui

class ConsoleMenu(
    val title: String,
    val options: List<String>,
    val exitOption: String = "Exit"
) {
    fun showMenu() {
        if (title.isNotEmpty()) {
            println(title)
        }

        val line = "─".repeat(maxOf(title.length, 24))
        println(line)
        options.forEachIndexed { index, option ->
            println("${index + 1} - $option")
        }
        println("0 - $exitOption")
        println(line)
    }

    fun choose(prompt: String = "Choose option: "): String {
        print("\u001b[H\u001b[2J")
        System.out.flush()

        showMenu()

        while (true) {
            print(prompt)
            try {
                when (val choice = readLineOrExit().trim().toInt()) {
                    0 -> return exitOption
                    in 1..options.size -> return options[choice - 1]
                    else -> println("Invalid option.")
                }
            } catch (e: NumberFormatException) {
                println(e.message)
            }
        }
    }

    fun pause() {
        print("\nPress Enter to continue... ")
        readlnOrNull()
    }
}
