package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day01Test
 * <p>
 * @author lijun
 * @since 2026-12-01 14:49
 * @version 1.0
 * 
 */
class Day01Test {


    private val day01 = Day01()

    private val sampleInput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent()

    @Test
    fun testDay01() {
        assertContains("186276", day01.solvePart1(sampleInput))
    }

    @Test
    fun mostCommonIds() {
        val sampleList = listOf(57, 57, 55, 57, 76, 78, 57, 45, 43, 78, 43, 76, 43, 78, 57, 45, 57, 76, 43, 43, 76,)
        assertEquals(186276, day01.mostCommonIds(sampleList))
    }
}