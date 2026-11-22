package com.pancoku.adventofcode.year2025

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.green

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day11
 * <p>
 * @author lijun
 * @since 2026-11-22 12:27
 * @version 1.0
 * 
 */

@AutoService(DaySolver::class)
@AOC(year = 2025, day = 11)
class Day11: AbsDaySolver() {

    override fun solvePart1(input: String): String {
        val graph = HashMap<String, List<String>>()
        input.lines()
            .filter { it.isNotBlank() }
            .forEach { line ->
                val (entry, pathStr) = line.split(':')
                val paths =  pathStr.split(' ')
                graph[entry.trim()] = paths.map { it.trim() }
            }
        val answer = differentPaths(graph).toString().green()
        return "\nProcessed ${graph.size} lines for part 1. The answer is $answer."
    }

    /**
     * path from 'you' to 'out'
     */
    internal fun differentPaths(graph: Map<String, List<String>>) : Int {
        val memo = mutableMapOf<String, Int>()

        fun dfs(src: String): Int {
            if (src == "out") {
                return 1
            }

            val paths = graph[src] ?: emptyList()
            var count = 0
            for (next in paths) {
                count += dfs(next)
            }
            memo[src] = count
            return count
        }
        return dfs("you")
    }

    override fun solvePart2(input: String): String {
        val graph = HashMap<String, List<String>>()
        input.lines()
            .filter { it.isNotBlank() }
            .forEach { line ->
                val (entry, pathStr) = line.split(':')
                val paths =  pathStr.split(' ')
                graph[entry.trim()] = paths.map { it.trim() }
            }
        val answer = differentPathsByPoints(graph).toString().green()
        return "\nProcessed ${graph.size} lines for part 2. The answer is $answer."
    }

    internal fun differentPathsByPoints(graph: Map<String, List<String>>) : Long {
        // Memoization key: (current node, visited bitmask)
        // Bitmask: 1 = visited "dac", 2 = visited "fft", 3 = visited both
        val memo = HashMap<Pair<String, Int>, Long>()

        fun dfs(src: String, mask: Int): Long {
            // Update bitmask if current node is one of the required checkpoints
            val nextMask = when (src) {
                "dac" -> mask or 1
                "fft" -> mask or 2
                else -> mask
            }

            // Only count the path if both checkpoints were visited (mask == 3) upon reaching "out"
            if (src == "out") {
                return if (nextMask == 3) 1L else 0L
            }

            val state = src to nextMask
            memo[state]?.let { return it }

            val paths = graph[src] ?: emptyList()
            var total = 0L
            for (next in paths) {
                total += dfs(next, nextMask)
            }
            memo[state] = total
            return total
        }

        return dfs("svr", 0)
    }
}
