package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day04Test {

    private val sampleInput = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent()

    private val sampleInput2 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent()

    @Test
    fun testDay02Part1() {
        val day04 = Day04()
        val output = listOf(3, 2, 5, 4, 1, 1)
        for ((i, line) in sampleInput.lines().withIndex()) {
            assertEquals(output[i], day04.minInstructions(line))
        }
        assertEquals(16, day04.solvePart1(sampleInput))
    }

    @Test
    fun testDay02Part2() {
        val day04 = Day04()
        assertEquals(16, day04.solvePart2(sampleInput2))
    }
}
