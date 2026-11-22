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
}