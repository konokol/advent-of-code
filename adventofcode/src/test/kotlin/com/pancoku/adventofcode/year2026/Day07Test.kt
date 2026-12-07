package com.pancoku.adventofcode.year2026

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class Day07Test {

    private val day07 = Day07()

    private val sampleInput = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent()

    @Test
    fun testParseInstruction() {
        val direct = day07.parseInstruction("A is at 10606,13707")
        assertIs<Day07.Instruction.Direct>(direct)
        assertEquals("A", direct.name)
        assertEquals(10606L, direct.point.x)
        assertEquals(13707L, direct.point.y)

        val offset = day07.parseInstruction("B is +17,-161 from A")
        assertIs<Day07.Instruction.Offset>(offset)
        assertEquals("B", offset.name)
        assertEquals(17L, offset.dx)
        assertEquals(-161L, offset.dy)
        assertEquals("A", offset.ref)

        val midpoint = day07.parseInstruction("SHOVEL is between F and C")
        assertIs<Day07.Instruction.Midpoint>(midpoint)
        assertEquals("SHOVEL", midpoint.name)
        assertEquals("F", midpoint.p1)
        assertEquals("C", midpoint.p2)
    }

    @Test
    fun testFindShovelCoordinates() {
        val instructions = sampleInput.lines().mapNotNull { day07.parseInstruction(it) }
        val shovel = day07.findShovelCoordinates(instructions)
        assertEquals(10185L, shovel.x)
        assertEquals(13797L, shovel.y)
    }

    @Test
    fun testDay07Part1Example() {
        val result = day07.solvePart1(sampleInput)
        assertEquals("10185,13797", result)
    }

    @Test
    fun testDay07Part2Example() {
        val inputWithX = """
            $sampleInput
            X is between B and E
        """.trimIndent()

        val result = day07.solvePart2(inputWithX)
        assertEquals("10501,13717", result)
    }

    @Test
    fun testRealInputPart1AndPart2() {
        val candidates = listOf(
            File("../.inputs/2026/day07.txt"),
            File(".inputs/2026/day07.txt")
        )
        val file = candidates.firstOrNull { it.exists() }
        if (file != null) {
            val p1 = day07.solvePart1(file.readText())
            val p2 = day07.solvePart2(file.readText())
            println("Real Input Part 1 (SHOVEL): $p1")
            println("Real Input Part 2 (X): $p2")
            assertTrue(p1.matches(Regex("^\\d+,\\d+$")))
            assertTrue(p2.matches(Regex("^\\d+,\\d+$")))
        }
    }
}
