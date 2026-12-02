package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.green

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day02
 * <p>
 * @author lijun
 * @since 2026
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 2)
class Day02 : AbsDaySolver() {

    override fun solvePart1(input: String): Int {
        return totalDistance(input)
    }

    internal fun totalDistance(input: String): Int {
        val colors = "roygbv"
        var curr = 0
        var totalDistance = 0

        for (ch in input.trim()) {
            val target = colors.indexOf(ch)
            if (target == -1) continue
            val step = Math.floorMod(target - curr - 1, 6) + 1
            totalDistance += step
            curr = target
        }
        return totalDistance
    }

    override fun solvePart2(input: String): String {
        val lines = input.lines().filter { it.isNotBlank() }
        val ans = "Not implemented".green()
        return "\nProcessed ${lines.size} lines for Part 2. Answer is $ans"
    }
}
