package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import kotlin.collections.map
import kotlin.math.pow

/**
 * Copyright ©2026 [YourCompany]. All rights reserved.
 * Day05
 * <p>
 * @author lijun
 * @since 2026-12-05 14:15
 * @version 1.0
 * 
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 5)
class Day05: AbsDaySolver() {

    sealed interface Button {
        fun apply(value: Int): Int

        // [A]: Appends digits of A to the displayed value (replaces 0 if value == 0)
        data class Append(val suffix: String, val multiplier: Int, val addend: Int) : Button {
            override fun apply(value: Int): Int = if (value == 0) addend else value * multiplier + addend
        }

        // [*A]: Multiplies displayed value by A
        data class Multiply(val factor: Int) : Button {
            override fun apply(value: Int): Int = value * factor
        }

        // [/A]: Integer division by A (rounded down)
        data class Divide(val divisor: Int) : Button {
            override fun apply(value: Int): Int = value / divisor
        }

        // [A->B]: Replaces all occurrences of substring A with B in decimal representation
        data class Replace(val from: String, val to: String) : Button {
            override fun apply(value: Int): Int {
                val replaced = value.toString().replace(from, to)
                return if (replaced.isEmpty()) 0 else replaced.toInt()
            }
        }

        // [oct]: Converts displayed value to octal string, then parses those digits as a base-10 Int
        data object Octal : Button {
            override fun apply(value: Int): Int = value.toString(8).toInt()
        }

        // [bksp]: Removes the rightmost digit (becomes 0 if single digit)
        data object Backspace : Button {
            override fun apply(value: Int): Int = value / 10
        }
    }

    override fun solvePart1(input: String): Int {
        val tokens = input.trim()
            .split(" ")
            .map { it.trim() }
            .map { it.substring(1, it.length - 1) }
        return sumOfReachableButtonsAt3(tokens)
    }

    internal fun sumOfReachableButtonsAt3(tokens: List<String>): Int {
        val buttons = tokens.map { parse(it) }
        val bestDepth = hashMapOf<Int, Int>()
        val set = mutableSetOf<Int>()
        dfs(buttons, bestDepth, 0, 0, 3, set)
        return set.sum()
    }

    private fun dfs(buttons: List<Button>,
            bestDepth: MutableMap<Int, Int>,
            current: Int,
            presses: Int,
            maxPresses: Int,
            set: MutableSet<Int>) {
        set.add(current)
        if (presses == maxPresses) return

        val prevBest = bestDepth[current]
        if (prevBest != null && prevBest <= presses) return
        bestDepth[current] = presses

        for (btn in buttons) {
            dfs(buttons, bestDepth, btn.apply(current), presses + 1, maxPresses, set)
        }
    }

    private fun parse(token: String): Button {
        return when {
            token == "oct" -> Button.Octal
            token == "bksp" -> Button.Backspace
            token.startsWith("*") -> Button.Multiply(token.substring(1).toInt())
            token.startsWith("/") -> Button.Divide(token.substring(1).toInt())
            "->" in token -> {
                val (from, to) = token.split("->", limit = 2)
                Button.Replace(from, to)
            }
            else -> {
                // Pure digits [A]
                val multi = 10.0.pow(token.length.toDouble()).toInt()
                Button.Append(token, multi, token.toInt())
            }
        }
    }

    override fun solvePart2(input: String): Int {
        val tokens = input.trim()
            .split(" ")
            .map { it.trim() }
            .map { it.substring(1, it.length - 1) }
        return sumOfReachableButtons(tokens)
    }

    internal fun sumOfReachableButtons(tokens: List<String>): Int {
        val buttons = tokens.map { parse(it) }
        return bfs(buttons)
    }

    private fun bfs(buttons: List<Button>): Int {
        // Since the screen displays at most 4 digits (0..9999), use a BooleanArray for O(1) lookup
        val visited = BooleanArray(10_000)
        val queue = ArrayDeque<Int>()

        visited[0] = true
        queue.addLast(0)
        var totalSum = 0

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            totalSum += current

            for (btn in buttons) {
                val next = btn.apply(current)
                // Safety feature: ignore button press if the resulting value exceeds 4 digits (> 9999)
                if (next in 0L..9999L) {
                    if (!visited[next]) {
                        visited[next] = true
                        queue.addLast(next)
                    }
                }
            }
        }

        return totalSum
    }
}