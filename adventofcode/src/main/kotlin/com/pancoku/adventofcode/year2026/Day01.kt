package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.green

@AutoService(DaySolver::class)
@AOC(year = 2026, day = 1)
class Day01 : AbsDaySolver() {

    override fun solvePart1(input: String): Int {
        val list = input.lines()
            .filter { it.isNotBlank() }
            .map { it.toInt() }
        return mostCommonIds(list)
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

    override fun solvePart2(input: String): Int {
        val list = input.lines()
            .filter { it.isNotBlank() }
            .map { it.toInt() }
        return leastCommonIds(list)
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
