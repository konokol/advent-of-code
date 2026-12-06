package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {

    private val sampleInput = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent()

    @Test
    fun tesPart1() {
        val day06 = Day06()
        assertEquals(6, day06.solvePart1(sampleInput))
    }

    @Test
    fun testPart2() {
        val day06 = Day06()
        val result = day06.solvePart2(sampleInput)
        assertEquals("47,30", result)
    }
}
