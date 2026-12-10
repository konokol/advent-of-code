package com.pancoku.adventofcode.year2026

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day10Test {

    private val day10 = Day10()

    private val sampleInput = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################

        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################

        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent()

    @Test
    fun testHungarianAlgorithm() {
        val costMatrix = arrayOf(
            longArrayOf(8, 20, 30),
            longArrayOf(20, 8, 30),
            longArrayOf(30, 30, 12)
        )
        val minCost = day10.hungarian(costMatrix)
        assertEquals(28L, minCost)
    }

    @Test
    fun testSolveRegion1() {
        val region1 = """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################
        """.trimIndent()
        assertEquals(28L, day10.solveRegion(region1))
    }

    @Test
    fun testDay10Part1Example() {
        val result = day10.solvePart1(sampleInput)
        assertEquals("48384", result)
    }

    @Test
    fun testSolveRegionBroadcast1() {
        val region1 = """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################
        """.trimIndent()
        assertEquals(21L, day10.solveRegionBroadcast(region1))
    }

    @Test
    fun testDay10Part2Example() {
        val result = day10.solvePart2(sampleInput)
        assertEquals("11424", result)
    }

    @Test
    fun testPart1ActualInput() {
        val candidates = listOf(
            File("../.inputs/2026/day10.txt"),
            File(".inputs/2026/day10.txt")
        )
        val file = candidates.firstOrNull { it.exists() }
        if (file != null) {
            val result = day10.solvePart1(file.readText())
            println("2026 Day 10 Part 1 Answer: $result")
            assertTrue(result.matches(Regex("^\\d+$")))
        }
    }

    @Test
    fun testPart2ActualInput() {
        val candidates = listOf(
            File("../.inputs/2026/day10.txt"),
            File(".inputs/2026/day10.txt")
        )
        val file = candidates.firstOrNull { it.exists() }
        if (file != null) {
            val result = day10.solvePart2(file.readText())
            println("2026 Day 10 Part 2 Answer: $result")
            assertTrue(result.matches(Regex("^\\d+$")))
        }
    }
}
