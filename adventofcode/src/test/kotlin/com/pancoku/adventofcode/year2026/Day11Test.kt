package com.pancoku.adventofcode.year2026

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class Day11Test {

    private val day11 = Day11()

    private val sampleInput = """
        acc = acc + 48 if acc < 460
        acc = 1538 - acc
        acc = 2109 - acc if acc > 1055
        acc = acc + 513
        acc = acc + -8 if acc > 1554
        acc = 3937 - acc
        acc = 4773 - acc if acc > 2385
        acc = acc + 1 if acc > 2380
        acc = 4765 - acc if acc < 2382
        acc = acc + -1 if acc < 2384
        acc = 4769 - acc if acc < 2385
        acc = acc + -359
    """.trimIndent()

    @Test
    fun testParseInstruction() {
        val inst1 = day11.parseInstruction("acc = acc + 48 if acc < 460")
        assertIs<Day11.Instruction>(inst1)
        assertIs<Day11.Op.Add>(inst1.op)
        assertEquals(48L, (inst1.op as Day11.Op.Add).x)
        assertIs<Day11.Cond.Less>(inst1.cond)
        assertEquals(460L, (inst1.cond as Day11.Cond.Less).y)

        val inst2 = day11.parseInstruction("acc = 1538 - acc")
        assertIs<Day11.Instruction>(inst2)
        assertIs<Day11.Op.SubFrom>(inst2.op)
        assertEquals(1538L, (inst2.op as Day11.Op.SubFrom).x)
        assertEquals(Day11.Cond.None, inst2.cond)
    }

    @Test
    fun testDay11Part1Example() {
        val result = day11.solvePart1(sampleInput)
        assertEquals("3545", result)
    }

    @Test
    fun testDay11Part2Example() {
        val result = day11.solvePart2(sampleInput)
        assertEquals("40", result)
    }
}
