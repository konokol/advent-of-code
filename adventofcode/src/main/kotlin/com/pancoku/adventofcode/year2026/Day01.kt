package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.green

@AutoService(DaySolver::class)
@AOC(year = 2026, day = 1)
class Day01 : AbsDaySolver() {
    override fun solvePart1(input: String): String {
        val list = input.lines()
            .filter { it.isNotBlank() }
            .mapNotNull { it.toIntOrNull() };
        val product = mostCommonIds(list).toString().green()

        return "Processed ${input.lines().size} lines for Part 1. Answer is $product"
    }

    internal fun mostCommonIds(list: List<Int>): Int {
        return list.groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
            .reduce { acc, entry -> acc * entry }
    }

    override fun solvePart2(input: String): String {
        val list = input.lines()
            .filter { it.isNotBlank() }
            .mapNotNull { it.toIntOrNull() };
        val product = leastCommonIds(list).toString().green()

        return "Processed ${input.lines().size} lines for Part 2. Answer is $product"
    }

    internal fun leastCommonIds(list: List<Int>): Int {
        return list.groupingBy { it }
            .eachCount()
            .entries
            .sortedBy { it.value }
            .take(3)
            .map { it.key }
            .reduce { acc, entry -> acc * entry }
    }
}
