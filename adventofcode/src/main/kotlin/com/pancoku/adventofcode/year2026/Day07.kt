package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day07
 * <p>
 * @author lijun
 * @since 2026-12-07
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 7)
class Day07 : AbsDaySolver() {

    data class Point(val x: Long, val y: Long)

    sealed interface Instruction {
        val name: String

        data class Direct(override val name: String, val point: Point) : Instruction

        data class Offset(override val name: String, val dx: Long, val dy: Long, val ref: String) : Instruction

        data class Midpoint(override val name: String, val p1: String, val p2: String) : Instruction
    }

    override fun solvePart1(input: String): String {
        val instructions = input.lines()
            .mapNotNull { parseInstruction(it) }

        val shovelPos = findShovelCoordinates(instructions, targetName = "SHOVEL")
        return "${shovelPos.x},${shovelPos.y}"
    }

    internal fun parseInstruction(line: String): Instruction? {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return null

        if (trimmed.contains(" is at ")) {
            val name = trimmed.substringBefore(" is at ").trim()
            val coords = trimmed.substringAfter(" is at ").trim()
            val (x, y) = coords.split(",").map { it.trim().toLong() }
            return Instruction.Direct(name, Point(x, y))
        }

        if (trimmed.contains(" is between ") && trimmed.contains(" and ")) {
            val name = trimmed.substringBefore(" is between ").trim()
            val betweenPart = trimmed.substringAfter(" is between ").trim()
            val p1 = betweenPart.substringBefore(" and ").trim()
            val p2 = betweenPart.substringAfter(" and ").trim()
            return Instruction.Midpoint(name, p1, p2)
        }

        if (trimmed.contains(" from ")) {
            val name = trimmed.substringBefore(" is ").trim()
            val offsetPart = trimmed.substringAfter(" is ").substringBefore(" from ").trim()
            val ref = trimmed.substringAfter(" from ").trim()

            val (dxStr, dyStr) = offsetPart.split(",")
            val dx = dxStr.trim().toLong()
            val dy = dyStr.trim().toLong()
            return Instruction.Offset(name, dx, dy, ref)
        }

        return null
    }

    internal fun findShovelCoordinates(instructions: List<Instruction>, targetName: String = "SHOVEL"): Point {
        data class Edge(val to: String, val dx: Long, val dy: Long)

        val offsetGraph = mutableMapOf<String, MutableList<Edge>>()
        val allNames = mutableSetOf<String>()

        for (inst in instructions) {
            when (inst) {
                is Instruction.Direct -> allNames.add(inst.name)
                is Instruction.Offset -> {
                    allNames.add(inst.name)
                    allNames.add(inst.ref)
                    // inst.name = inst.ref + (dx, dy)
                    offsetGraph.getOrPut(inst.ref) { mutableListOf() }.add(Edge(inst.name, inst.dx, inst.dy))
                    offsetGraph.getOrPut(inst.name) { mutableListOf() }.add(Edge(inst.ref, -inst.dx, -inst.dy))
                }
                is Instruction.Midpoint -> {
                    allNames.add(inst.name)
                    allNames.add(inst.p1)
                    allNames.add(inst.p2)
                }
            }
        }

        // 1. Group nodes into offset connected components
        val compRep = mutableMapOf<String, String>()
        val relOffset = mutableMapOf<String, Point>()

        for (name in allNames) {
            if (name in compRep) continue
            val queue = ArrayDeque<String>()
            queue.add(name)
            compRep[name] = name
            relOffset[name] = Point(0L, 0L)

            while (queue.isNotEmpty()) {
                val u = queue.removeFirst()
                val uOffset = relOffset[u]!!
                val edges = offsetGraph[u] ?: emptyList()

                for (edge in edges) {
                    val v = edge.to
                    if (v !in compRep) {
                        compRep[v] = name
                        relOffset[v] = Point(uOffset.x + edge.dx, uOffset.y + edge.dy)
                        queue.add(v)
                    }
                }
            }
        }

        // 2. Reduce equations to component representatives
        val repNames = compRep.values.distinct()
        val m = repNames.size
        val repToIdx = repNames.withIndex().associate { it.value to it.index }

        val xEqs = mutableListOf<Pair<Map<String, Double>, Double>>()
        val yEqs = mutableListOf<Pair<Map<String, Double>, Double>>()

        for (inst in instructions) {
            when (inst) {
                is Instruction.Direct -> {
                    val rep = compRep[inst.name]!!
                    val off = relOffset[inst.name]!!
                    xEqs.add(mapOf(rep to 1.0) to (inst.point.x - off.x).toDouble())
                    yEqs.add(mapOf(rep to 1.0) to (inst.point.y - off.y).toDouble())
                }
                is Instruction.Midpoint -> {
                    val repA = compRep[inst.name]!!; val offA = relOffset[inst.name]!!
                    val repB = compRep[inst.p1]!!; val offB = relOffset[inst.p1]!!
                    val repC = compRep[inst.p2]!!; val offC = relOffset[inst.p2]!!

                    val coeffs = mutableMapOf<String, Double>()
                    coeffs[repA] = (coeffs[repA] ?: 0.0) + 2.0
                    coeffs[repB] = (coeffs[repB] ?: 0.0) - 1.0
                    coeffs[repC] = (coeffs[repC] ?: 0.0) - 1.0

                    val rhsX = (offB.x + offC.x - 2 * offA.x).toDouble()
                    val rhsY = (offB.y + offC.y - 2 * offA.y).toDouble()

                    xEqs.add(coeffs to rhsX)
                    yEqs.add(coeffs to rhsY)
                }
                is Instruction.Offset -> {
                    // Encoded in offset connected components
                }
            }
        }

        // 3. Solve representatives using fast Double matrix Gaussian Elimination
        fun solveRepSystem(equations: List<Pair<Map<String, Double>, Double>>): DoubleArray {
            val eqCount = equations.size
            val matrix = Array(eqCount) { r ->
                val (coeffs, rhs) = equations[r]
                DoubleArray(m + 1) { c ->
                    if (c == m) rhs
                    else {
                        val name = repNames[c]
                        coeffs[name] ?: 0.0
                    }
                }
            }

            var pivotRow = 0
            val pivotColToRow = IntArray(m) { -1 }

            for (c in 0 until m) {
                if (pivotRow >= eqCount) break
                var sel = -1
                var maxVal = 1e-9
                for (r in pivotRow until eqCount) {
                    val absVal = abs(matrix[r][c])
                    if (absVal > maxVal) {
                        maxVal = absVal
                        sel = r
                    }
                }
                if (sel == -1) continue

                val temp = matrix[pivotRow]
                matrix[pivotRow] = matrix[sel]
                matrix[sel] = temp

                val divVal = matrix[pivotRow][c]
                for (j in c..m) matrix[pivotRow][j] /= divVal

                for (r in 0 until eqCount) {
                    if (r != pivotRow && abs(matrix[r][c]) > 1e-9) {
                        val factor = matrix[r][c]
                        for (j in c..m) {
                            matrix[r][j] -= factor * matrix[pivotRow][j]
                        }
                    }
                }

                pivotColToRow[c] = pivotRow
                pivotRow++
            }

            val res = DoubleArray(m)
            for (c in 0 until m) {
                val r = pivotColToRow[c]
                if (r != -1) {
                    res[c] = matrix[r][m]
                }
            }
            return res
        }

        val repX = solveRepSystem(xEqs)
        val repY = solveRepSystem(yEqs)

        val targetRep = compRep[targetName] ?: throw IllegalStateException("Unknown target: $targetName")
        val targetRepIdx = repToIdx[targetRep]!!
        val targetOff = relOffset[targetName]!!

        val finalX = (repX[targetRepIdx] + targetOff.x).roundToLong()
        val finalY = (repY[targetRepIdx] + targetOff.y).roundToLong()

        return Point(finalX, finalY)
    }

    override fun solvePart2(input: String): String {
        val instructions = input.lines()
            .mapNotNull { parseInstruction(it) }

        val xPos = findShovelCoordinates(instructions, targetName = "X")
        return "${xPos.x},${xPos.y}"
    }
}
