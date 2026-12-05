package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day05Test {

    private val sampleInput = "[9] [*9] [/2] [1->9] [oct] [bksp]"

    @Test
    fun tesPart1() {
        val day05 = Day05()
        assertEquals(4268, day05.solvePart1(sampleInput))
    }

    @Test
    fun testPart2() {
        val day05 = Day05()
        assertEquals(35332647, day05.solvePart2(sampleInput))
    }
}
