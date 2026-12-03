package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day03Test {

    private val inputSample11 = """
        .....
        .....
        .##..
        .##..
        .....
    """.trimIndent()

    private val inputSample12 = """
       .##..
       .##.#
       .....
       #.##.
       ..##.
    """.trimIndent()

    private val inputSample13 = """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
    """.trimIndent()

    private val inputSample14 = """
        #####
        #####
        #####
        #####
        #####
    """.trimIndent()

    private val inputSample21 = """
        ....#..
        .......
        #......
        .......
        ......#
        .......
        ..#....
    """.trimIndent()

    private val inputSample22 = """
        #..#..#
        .......
        .......
        #..#..#
        .......
        .......
        #..#..#
    """.trimIndent()

    private val inputSample23 = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent()

    private val inputSample24 = """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
    """.trimIndent()

    @Test
    fun testDay03Part1() {
        val day03 = Day03()
        assertEquals(1, day03.solvePart1(inputSample11))
        assertEquals(2, day03.solvePart1(inputSample12))
        assertEquals(5, day03.solvePart1(inputSample13))
        assertEquals(30, day03.solvePart1(inputSample14))
    }

    @Test
    fun testDay03Part2() {
        val day03 = Day03()
        assertEquals(1, day03.solvePart2(inputSample21))
        assertEquals(6, day03.solvePart2(inputSample22))
        assertEquals(5, day03.solvePart2(inputSample23))
        assertEquals(196, day03.solvePart2(inputSample24))
    }
}
