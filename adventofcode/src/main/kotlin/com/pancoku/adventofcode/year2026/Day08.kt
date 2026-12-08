package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day08
 * <p>
 * @author lijun
 * @since 2026-12-08
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 8)
class Day08 : AbsDaySolver() {

    data class Config(val seed: String, val start: Int, val length: Int)

    override fun solvePart1(input: String): String {
        val config = parseInput(input)
        return generatePassword(config.seed, config.start, config.length)
    }

    internal fun parseInput(input: String): Config {
        var seed = ""
        var start = 0
        var length = 0

        for (line in input.lines().map { it.trim() }) {
            if (line.isBlank()) continue
            when {
                line.startsWith("Seed:", ignoreCase = true) -> {
                    seed = line.substringAfter(":").trim()
                }
                line.startsWith("Password start:", ignoreCase = true) -> {
                    start = line.substringAfter(":").trim().toInt()
                }
                line.startsWith("Password length:", ignoreCase = true) -> {
                    length = line.substringAfter(":").trim().toInt()
                }
            }
        }
        return Config(seed, start, length)
    }

    internal fun generatePassword(seed: String, start: Int, length: Int): String {
        val targetLen = start - 1 + length
        val sb = StringBuilder(seed)
        var step = 1

        while (sb.length < targetLen) {
            val startIndex = step - 1
            val sliceLen = step
            if (startIndex + sliceLen <= sb.length) {
                val slice = sb.substring(startIndex, startIndex + sliceLen)
                sb.append(slice.reversed())
            } else {
                break
            }
            step++
        }

        val startIndex0 = start - 1
        return sb.substring(startIndex0, startIndex0 + length)
    }

    override fun solvePart2(input: String): String {
        val config = parseInput(input)
        val part2Start = config.start.toLong() + 100_000_000_000_000L
        return generatePasswordPart2(config.seed, part2Start, config.length)
    }

    internal fun generatePasswordPart2(seed: String, start: Long, length: Int): String {
        val start0 = start - 1
        val sb = StringBuilder(length)
        for (i in 0 until length) {
            sb.append(getCharAtIndex(seed, start0 + i))
        }
        return sb.toString()
    }

    internal fun getCharAtIndex(seed: String, k: Long): Char {
        val l0 = seed.length.toLong()
        var currentK = k

        while (currentK >= l0) {
            val r = currentK - l0
            val (n, lNMinus1Offset) = findStep(r)
            val lNMinus1 = l0 + lNMinus1Offset
            val i = currentK - lNMinus1
            currentK = 2 * n - 2 - i
        }

        return seed[currentK.toInt()]
    }

    private fun findStep(r: Long): Pair<Long, Long> {
        var n = floor((1.0 + sqrt(1.0 + 8.0 * r.toDouble())) / 2.0).toLong()
        if (n < 1L) n = 1L

        while (n > 1L && (n - 1) * n / 2 > r) {
            n--
        }
        while (n * (n + 1) / 2 <= r) {
            n++
        }

        val lNMinus1Offset = (n - 1) * n / 2
        return Pair(n, lNMinus1Offset)
    }
}
