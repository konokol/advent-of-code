package com.pancoku.adventofcode.year2025

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day11Test {

    @Test
    fun testDifferentPaths() {
        val day11 = Day11()
        val graph = mapOf(
            "aaa" to listOf("you", "hhh"),
            "you" to listOf("bbb", "ccc"),
            "bbb" to listOf("ddd", "eee"),
            "ccc" to listOf("ddd", "eee", "fff"),
            "ddd" to listOf("ggg"),
            "eee" to listOf("out"),
            "fff" to listOf("out"),
            "ggg" to listOf("out"),
            "hhh" to listOf("ccc", "fff", "iii"),
            "iii" to listOf("out")
        )
        val paths = day11.differentPaths(graph)
        assertEquals(5, paths)
    }

    @Test
    fun testDay11Part1Example() {
        val day11 = Day11()
        val input = """
            aaa: you hhh
            you: bbb ccc
            bbb: ddd eee
            ccc: ddd eee fff
            ddd: ggg
            eee: out
            fff: out
            ggg: out
            hhh: ccc fff iii
            iii: out
        """.trimIndent()

        val result = day11.solvePart1(input)
        println("PART 1: $result")
        assertTrue(result.contains("5"))
    }
}
