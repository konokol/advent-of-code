package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {

    private val day08 = Day08()

    private val sampleInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent()

    @Test
    fun testParseInput() {
        val config = day08.parseInput(sampleInput)
        assertEquals("abcde", config.seed)
        assertEquals(60, config.start)
        assertEquals(8, config.length)
    }

    @Test
    fun testGeneratePassword() {
        val password = day08.generatePassword("abcde", 60, 8)
        assertEquals("dceacbed", password)
    }

    @Test
    fun testDay08Part1Example() {
        val result = day08.solvePart1(sampleInput)
        assertEquals("dceacbed", result)
    }

    @Test
    fun testDay08Part2Example() {
        val result = day08.solvePart2(sampleInput)
        assertEquals("edebcaac", result)
    }
}
