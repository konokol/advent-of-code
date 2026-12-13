package com.pancoku.adventofcode.year2026

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day12Test {

    private val day12 = Day12()

    private val sampleInput = """
        Room "T":

        92tt9
        2929t
        TTt2T
        ttt29
        99t9t

        ##.##
        ##..#
        ..#..
        #...#
        ##.##


        Room "t":

        t9tt9
        9t2tt
        t9t9t
        tt22t
        9tt29

        ##.##
        ##..#
        ..#..
        #..##
        ##.##


        Room "9":

        92229
        ttt9t
        t2ttt
        t9t29
        9tt9t

        ##.##
        ###.#
        ..#..
        #.###
        ##.##


        Room "2":

        92299
        222t2
        222t2
        9t222
        29229

        ##.##
        #..##
        ..#..
        ##..#
        ##.##
    """.trimIndent()

    @Test
    fun testParseRooms() {
        val rooms = day12.parseRooms(sampleInput)
        assertEquals(4, rooms.size)
        assertTrue(rooms.containsKey('T'))
        assertTrue(rooms.containsKey('t'))
        assertTrue(rooms.containsKey('9'))
        assertTrue(rooms.containsKey('2'))
    }

    @Test
    fun testLevel0Expansions() {
        val rooms = day12.parseRooms(sampleInput)
        assertEquals(40L, day12.solvePart1Steps(rooms, 'T', expansions = 0))
        assertEquals(222L, day12.solvePart1Steps(rooms, 'T', expansions = 1))
        assertEquals(1168L, day12.solvePart1Steps(rooms, 'T', expansions = 2))
    }

    @Test
    fun testLevel8ExpansionsExample() {
        val result = day12.solvePart1(sampleInput)
        assertEquals("19472200", result)
    }

}
