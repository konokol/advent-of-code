package com.pancoku.adventofcode.year2025

import kotlin.test.Test
import kotlin.test.assertTrue

class Day12Test {

    @Test
    fun testDay12Part1Example() {
        val day12 = Day12()
        val input = """
            0:
            ###
            ##.
            ##.

            1:
            ###
            ##.
            .##

            2:
            .##
            ###
            ##.

            3:
            ##.
            ###
            ##.

            4:
            ###
            #..
            ###

            5:
            ###
            .#.
            ###

            4x4: 0 0 0 0 2 0
            12x5: 1 0 1 0 2 2
            12x5: 1 0 1 0 3 2
        """.trimIndent()

        val result = day12.solvePart1(input)
        println("PART 1: $result")
        assertTrue(result.contains("2"))
    }
}
