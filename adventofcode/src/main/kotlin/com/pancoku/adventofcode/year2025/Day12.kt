package com.pancoku.adventofcode.year2025

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.green
import com.pancoku.adventofcode.utils.yellow

/**
 * Copyright ©2026 [YourCompany]. All rights reserved.
 * Day12
 * <p>
 * @author lijun
 * @since 2026-11-22 16:56
 * @version 1.0
 * 
 */
@AutoService(DaySolver::class)
@AOC(year = 2025, day = 12)
class Day12: AbsDaySolver() {

    data class RegionQuery(
        val width: Int,
        val height: Int,
        val counts: List<Int>
    )

    override fun solvePart1(input: String): String {
        val blocks = input.trim().split(Regex("\\R\\s*\\R"))

        // All blocks except the last one represent individual polyomino shapes
        val shapeAreas = blocks.dropLast(1).associate { block ->
            val lines = block.lines()
            val id = lines.first().trim().removeSuffix(":").toInt()
            val area = lines.drop(1).sumOf { row -> row.count { it == '#' } }
            id to area
        }

        // The last block contains all region queries (one query per line)
        val queries = blocks.last().lines()
            .filter { it.isNotBlank() }
            .map { line ->
                val (dimPart, countsPart) = line.split(":")
                val (width, height) = dimPart.trim().split("x").map { it.toInt() }
                val counts = countsPart.trim().split("\\s+".toRegex()).map { it.toInt() }
                RegionQuery(width, height, counts)
            }


        val answer = validRegions(shapeAreas, queries).toString().green()
        return "\nPart 1. The answer is $answer."
    }

    internal fun validRegions(shapeAreas: Map<Int, Int>, queries: List<RegionQuery>): Int {
        return queries.count { query ->
            val regionArea = query.width * query.height
            val requiredArea = query.counts.mapIndexed { id, count ->
                count * (shapeAreas[id] ?: 0)
            }.sum()
            requiredArea <= regionArea
        }
    }

    override fun solvePart2(input: String): String {
        return "Free start!".yellow()
    }
}