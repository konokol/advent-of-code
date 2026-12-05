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
        fun apply(value: Long): Long

        // [A]: Appends digits of A to the displayed value (replaces 0 if value == 0)
        data class Append(val suffix: String, val multiplier: Long, val addend: Long) : Button {
            override fun apply(value: Long): Long = if (value == 0L) addend else value * multiplier + addend
        }

        // [*A]: Multiplies displayed value by A
        data class Multiply(val factor: Long) : Button {
            override fun apply(value: Long): Long = value * factor
        }

        // [/A]: Integer division by A (rounded down)
        data class Divide(val divisor: Long) : Button {
            override fun apply(value: Long): Long = value / divisor
        }

        // [A->B]: Replaces all occurrences of substring A with B in decimal representation
        data class Replace(val from: String, val to: String) : Button {
            override fun apply(value: Long): Long {
                val replaced = value.toString().replace(from, to)
                return if (replaced.isEmpty()) 0L else replaced.toLong()
            }
        }

        // [oct]: Converts displayed value to octal string, then parses those digits as a base-10 Long
        data object Octal : Button {
            override fun apply(value: Long): Long = value.toString(8).toLong()
        }

        // [bksp]: Removes the rightmost digit (becomes 0 if single digit)
        data object Backspace : Button {
            override fun apply(value: Long): Long = value / 10L
        }
    }

    override fun solvePart1(input: String): Long {
        val tokens = input.trim()
            .split(" ")
            .map { it.trim() }
            .map { it.substring(1, it.length - 1) }
        return sumOfReachableButtonsAt3(tokens)
    }

    internal fun sumOfReachableButtonsAt3(tokens: List<String>): Long {
        val buttons = tokens.map { parse(it) }
        val bestDepth = hashMapOf<Long, Int>()
        val set = mutableSetOf<Long>()
        dfs(buttons, bestDepth, 0, 0, 3, set)
        return set.sum()
    }

    private fun dfs(buttons: List<Button>,
            bestDepth: MutableMap<Long, Int>,
            current: Long,
            presses: Int,
            maxPresses: Int,
            set: MutableSet<Long>) {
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
            token.startsWith("*") -> Button.Multiply(token.substring(1).toLong())
            token.startsWith("/") -> Button.Divide(token.substring(1).toLong())
            "->" in token -> {
                val (from, to) = token.split("->", limit = 2)
                Button.Replace(from, to)
            }
            else -> {
                // Pure digits [A]
                val multi = 10.0.pow(token.length.toDouble()).toLong()
                Button.Append(token, multi, token.toLong())
            }
        }
    }
}