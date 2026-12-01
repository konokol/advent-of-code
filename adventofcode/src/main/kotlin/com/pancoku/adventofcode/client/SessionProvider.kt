package com.pancoku.adventofcode.client

import com.pancoku.adventofcode.utils.red
import com.pancoku.adventofcode.utils.yellow
import java.io.File

object SessionProvider {

    /**
     * Resolves the Advent of Code session cookie.
     * Checks `session.txt` at the root directory first, then falls back to `AOC_SESSION` environment variable.
     */
    fun getSessionToken(): String {
        val sessionFile = findSessionFile()
        println("session file path: ${sessionFile?.absolutePath}")
        if (sessionFile != null && sessionFile.exists()) {
            val rawToken = sessionFile.readText().trim()
            if (rawToken.isNotBlank()) {
                return rawToken
            } else {
                println("⚠️ Warning: found session.txt at ${sessionFile.absolutePath}, but the file is empty!".yellow())
            }
        } else {
            println("❌ Error: session.txt not found!".red())
        }

        val envToken = System.getenv("AOC_SESSION")?.trim()
        if (!envToken.isNullOrBlank()) {
            return envToken
        } else {
            println("❌ Error: AOC_SESSION environment variable is not set".red())
        }

        val errorMsg = """
            ❌ FATAL: No session.txt file found and AOC_SESSION environment variable is not set!
            Please either:
              1. Create a `session.txt` file in the project root directory containing your session cookie.
              2. Set the `AOC_SESSION` environment variable.
        """.trimIndent()
        println(errorMsg.red())
        throw IllegalStateException(errorMsg)
    }

    private fun findSessionFile(): File? {
        val candidates = listOf(
            File("session.txt"),
            File("../session.txt"),
            File(System.getProperty("user.dir"), "session.txt")
        )
        return candidates.firstOrNull { it.exists() && it.isFile }
    }
}
