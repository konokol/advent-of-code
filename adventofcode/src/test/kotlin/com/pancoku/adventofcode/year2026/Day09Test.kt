package com.pancoku.adventofcode.year2026

import java.io.File
import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day09Test {

    private val day09 = Day09()

    private val sampleInput1 = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent()

    private val sampleInput2 = """
        F-7
        |#|
        L-J
    """.trimIndent()

    private val sampleInput3 = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent()

    @Test
    fun testSample1() {
        val result = day09.solvePart1(sampleInput1)
        assertEquals("290521", result)
    }

    @Test
    fun testSample2() {
        val result = day09.solvePart1(sampleInput2)
        assertEquals("50104", result)
    }

    @Test
    fun testSample3() {
        val result = day09.solvePart1(sampleInput3)
        assertEquals("1853455", result)
    }

    @Test
    fun testPart1ActualInput() {
        val candidates = listOf(
            File("../.inputs/2026/day09.txt"),
            File(".inputs/2026/day09.txt")
        )
        val file = candidates.firstOrNull { it.exists() }
        if (file != null) {
            val result = day09.solvePart1(file.readText())
            println("2026 Day 09 Part 1 Answer: $result")
            assertTrue(result.matches(Regex("^\\d+$")))
        }
    }

    @Test
    fun testPart2Sample1() {
        val result = day09.solvePart2(sampleInput1)
        assertEquals("662985", result)
    }

    @Test
    fun testPart2Sample3() {
        val result = day09.solvePart2(sampleInput3)
        assertEquals("2663193", result)
    }

    @Test
    fun benchmarkPart2() {
        val candidates = listOf(
            File("../.inputs/2026/day09.txt"),
            File(".inputs/2026/day09.txt")
        )
        val file = candidates.firstOrNull { it.exists() }
        if (file != null) {
            val text = file.readText()
            val time = measureTimeMillis {
                val ans = day09.solvePart2(text)
                println("2026 Day 09 Part 2 Answer: $ans")
            }
            println("2026 Day 09 Part 2 Time: ${time}ms")
        }
    }
}
