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

    private val colors = "roygbv"

    override fun solvePart1(input: String): Int {
        return totalDistance(input.trim())
    }

    internal fun totalDistance(input: String): Int {
        var curr = 0
        var totalDistance = 0

        for (ch in input) {
            val target = colors.indexOf(ch)
            if (target == -1) continue
            val step = Math.floorMod(target - curr - 1, 6) + 1
            totalDistance += step
            curr = target
        }
        return totalDistance
    }

    override fun solvePart2(input: String): Int {
        return distanceOfRearrangedProgram(input.trim())
    }

    internal fun distanceOfRearrangedProgram(input: String): Int {
        val remaining = IntArray(6)
        var totalSteps = 0

        for (ch in input) {
            val idx = colors.indexOf(ch)
            if (idx != -1) {
                remaining[idx]++
                totalSteps++
            }
        }

        var curr = 0
        var totalDistance = 0

        // greedy
        repeat(totalSteps) {
            var bestTarget = -1
            var maxStep = 0

            for (target in 0 until 6) {
                if (remaining[target] > 0) {
                    val step = Math.floorMod(target - curr - 1, 6) + 1
                    if (step > maxStep) {
                        maxStep = step
                        bestTarget = target
                    }
                }
            }

            totalDistance += maxStep
            curr = bestTarget
            remaining[bestTarget]--
        }

        return totalDistance
    }
}
