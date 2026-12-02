package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day02Test {

    @Test
    fun testDay02Part1() {
        val day02 = Day02()

        assertEquals(11, day02.totalDistance("roygbv"))
        assertEquals(30, day02.totalDistance("vbgyor"))
        assertEquals(35, day02.totalDistance("vvvvvv"))
    }

    @Test
    fun testDay02Part2() {
        val day02 = Day02()

        assertEquals(32, day02.distanceOfRearrangedProgram("rybryb"))
        assertEquals(33, day02.distanceOfRearrangedProgram("vrvbvg"))
        assertEquals(55, day02.distanceOfRearrangedProgram("groovyyoyo"))
        assertEquals(103, day02.distanceOfRearrangedProgram("roygbvroygbvroygbv"))
    }
}
