package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import kotlin.math.roundToLong
import kotlin.math.sqrt

/**
 * Copyright ©2026 [YourCompany]. All rights reserved.
 * Day06
 * <p>
 * @author lijun
 * @since 2026-12-06 15:42
 * @version 1.0
 * 
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 6)
class Day06 : AbsDaySolver() {

    override fun solvePart1(input: String): Int {
        val lines = input.lines()
            .filter { it.isNotBlank() }
        val adjacencies = buildAdjacencies(lines)
        return midIdInGrid(adjacencies)
    }

    private fun buildAdjacencies(lines: List<String>): Map<Int, Set<Int>> {
        val adj = HashMap<Int, HashSet<Int>>()

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            val dashIdx = line.indexOf('-')
            val u = line.substring(0, dashIdx).trim().toInt()
            val uNeighbors = adj.getOrPut(u) { HashSet() }

            val rightPart = line.substring(dashIdx + 1)
            for (token in rightPart.split(',')) {
                val trimmed = token.trim()
                if (trimmed.isNotEmpty()) {
                    val v = trimmed.toInt()
                    uNeighbors.add(v)
                    adj.getOrPut(v) { HashSet() }.add(u)
                }
            }
        }
        return adj
    }

    fun midIdInGrid(adj: Map<Int, Set<Int>>): Int {
        val totalNodes = adj.size
        if (totalNodes == 1) return adj.keys.first()

        // Track active degrees and removed status
        val degree = HashMap<Int, Int>(totalNodes)
        val removed = HashSet<Int>(totalNodes)
        for ((node, neighbors) in adj) {
            degree[node] = neighbors.size
        }

        // Peel off outer perimeter layers (nodes with degree <= 3) round by round
        // Each round shrinks an N x N grid into an (N - 2) x (N - 2) grid until only the center remains
        while (removed.size < totalNodes - 1) {
            val outerLayer = ArrayList<Int>()
            for ((node, deg) in degree) {
                if (node !in removed && deg <= 3) {
                    outerLayer.add(node)
                }
            }

            for (node in outerLayer) {
                removed.add(node)
                for (neighbor in adj[node]!!) {
                    if (neighbor !in removed) {
                        degree[neighbor] = degree[neighbor]!! - 1
                    }
                }
            }
        }

        // The single remaining unremoved node is the exact center of the square grid
        return adj.keys.first { it !in removed }
    }

    override fun solvePart2(input: String): String {
        val lines = input.lines()
            .filter { it.isNotBlank() }
        val adjacencies = buildAdjacencies(lines)
        return coordinatesOfLight2026(adj = adjacencies)
    }

    data class Vec2(val x: Double, val y: Double)

    internal fun coordinatesOfLight2026(
        adj: Map<Int, Set<Int>>,
        anchors: Map<Int, Vec2> = mapOf(
            1 to Vec2(47.0, 30.0),
            2 to Vec2(29.0, 59.0),
            3 to Vec2(56.0, 35.0)
        ),
        targetId: Int = 2026
    ): String {
        val totalNodes = adj.size
        val n = sqrt(totalNodes.toDouble()).roundToLong().toInt()
        val grid = Array(n) { IntArray(n) }
        val visited = HashSet<Int>(totalNodes)

        // 1. Place start corner at grid[0][0]
        val startCorner = adj.entries.first { it.value.size == 2 }.key
        val cornerNeighbors = adj[startCorner]!!.toList()

        grid[0][0] = startCorner
        grid[0][1] = cornerNeighbors[0]
        grid[1][0] = cornerNeighbors[1]
        visited.add(startCorner)
        visited.add(cornerNeighbors[0])
        visited.add(cornerNeighbors[1])

        // 2. Fill top row (row 0, col from 2 until n)
        for (col in 2 until n) {
            val prev = grid[0][col - 1]
            val next = adj[prev]!!.first { it !in visited && adj[it]!!.size <= 3 }
            grid[0][col] = next
            visited.add(next)
        }

        // 3. Fill left column (col 0, row from 2 until n)
        for (row in 2 until n) {
            val prev = grid[row - 1][0]
            val next = adj[prev]!!.first { it !in visited && adj[it]!!.size <= 3 }
            grid[row][0] = next
            visited.add(next)
        }

        // 4. Fill remaining grid cells (row >= 1, col >= 1)
        for (row in 1 until n) {
            for (col in 1 until n) {
                val topNeighbors = adj[grid[row - 1][col]]!!
                val leftNeighbors = adj[grid[row][col - 1]]!!
                val next = leftNeighbors.first { it !in visited && it in topNeighbors }
                grid[row][col] = next
                visited.add(next)
            }
        }

        // Map each light ID to its canonical (u, v) = (col, row) coordinates
        val canonicalCoords = HashMap<Int, Vec2>(totalNodes)
        for (row in 0 until n) {
            for (col in 0 until n) {
                canonicalCoords[grid[row][col]] = Vec2(col.toDouble(), row.toDouble())
            }
        }

        // Solve 2D affine transformation if anchors are present in canonicalCoords
        val validAnchors = anchors.filter { it.key in canonicalCoords }
        if (validAnchors.size < 3) {
            val targetPos = canonicalCoords[targetId] ?: canonicalCoords.values.first()
            return "${targetPos.x.roundToLong()},${targetPos.y.roundToLong()}"
        }

        val ids = validAnchors.keys.toList()
        val p1 = canonicalCoords[ids[0]]!!; val q1 = validAnchors[ids[0]]!!
        val p2 = canonicalCoords[ids[1]]!!; val q2 = validAnchors[ids[1]]!!
        val p3 = canonicalCoords[ids[2]]!!; val q3 = validAnchors[ids[2]]!!

        val du1 = p2.x - p1.x; val dv1 = p2.y - p1.y
        val du2 = p3.x - p1.x; val dv2 = p3.y - p1.y

        val dx1 = q2.x - q1.x; val dy1 = q2.y - q1.y
        val dx2 = q3.x - q1.x; val dy2 = q3.y - q1.y

        // Determinant of the canonical basis matrix
        val det = du1 * dv2 - du2 * dv1
        val a = (dx1 * dv2 - dx2 * dv1) / det
        val b = (du1 * dx2 - du2 * dx1) / det
        val c = (dy1 * dv2 - dy2 * dv1) / det
        val d = (du1 * dy2 - du2 * dy1) / det

        val pTarget = canonicalCoords[targetId] ?: canonicalCoords.values.first()
        val duT = pTarget.x - p1.x
        val dvT = pTarget.y - p1.y

        val finalX = (q1.x + a * duT + b * dvT).roundToLong()
        val finalY = (q1.y + c * duT + d * dvT).roundToLong()

        return "$finalX,$finalY"
    }
}
