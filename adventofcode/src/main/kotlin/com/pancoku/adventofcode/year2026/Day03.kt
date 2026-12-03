package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.Point
import com.pancoku.adventofcode.utils.green

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day03
 * <p>
 * @author lijun
 * @since 2026
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 3)
class Day03 : AbsDaySolver() {

    internal fun parseTrees(input: String): Set<Point> {
        val trees = HashSet<Point>()
        input.trim().lines().forEachIndexed { r, line ->
            line.forEachIndexed { c, ch ->
                if (ch == '#') {
                    trees.add(Point(r.toLong(), c.toLong()))
                }
            }
        }
        return trees
    }

    override fun solvePart1(input: String): Int {
        val trees = parseTrees(input)
        return squaresCountOfMap(trees)
    }

    internal fun squaresCountOfMap(trees : Set<Point>) : Int {
        val rows = trees.groupBy { it.x }
        var count = 0

        for ((r, rowTrees) in rows) {
            val cols = rowTrees.map { it.y }.sorted()
            for (i in cols.indices) {
                for (j in i + 1 until cols.size) {
                    val c1 = cols[i]
                    val c2 = cols[j]
                    val side = c2 - c1
                    if (Point(r + side, c1) in trees && Point(r + side, c2) in trees) {
                        count++
                    }
                }
            }
        }
        return count
    }

    override fun solvePart2(input: String): Int {
        val trees = parseTrees(input)
        return squaresCountOfMap2(trees)
    }

    internal fun squaresCountOfMap2(trees : Set<Point>) : Int {
        val treeList = trees.toList()
        var count = 0

        for ((x, y) in treeList) {
            for ((x1, y1) in treeList) {
                val dx = x1 - x
                val dy = y1 - y
                if (dx > 0 && dy >= 0) {
                    val p3 = Point(x1 + dy, y1 - dx)
                    val p4 = Point(x + dy, y - dx)
                    if (p3 in trees && p4 in trees) {
                        count++
                    }
                }
            }
        }
        return count
    }
}
