package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day09
 * <p>
 * @author lijun
 * @since 2026-12-09
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 9)
class Day09 : AbsDaySolver() {

    companion object {
        private const val BIT_UP = 1
        private const val BIT_DOWN = 2
        private const val BIT_LEFT = 4
        private const val BIT_RIGHT = 8

        private const val MASK_EMPTY = 0
        private const val MASK_OBSTRUCTION = -1

        private const val MASK_VERT = BIT_UP or BIT_DOWN             // | = 3
        private const val MASK_HORIZ = BIT_LEFT or BIT_RIGHT         // - = 12
        private const val MASK_F = BIT_DOWN or BIT_RIGHT            // F = 10
        private const val MASK_7 = BIT_DOWN or BIT_LEFT             // 7 = 6
        private const val MASK_L = BIT_UP or BIT_RIGHT              // L = 9
        private const val MASK_J = BIT_UP or BIT_LEFT               // J = 5

        private val CANDIDATE_MASKS = intArrayOf(MASK_VERT, MASK_HORIZ, MASK_F, MASK_7, MASK_L, MASK_J)

        private val DIR_BIT = intArrayOf(BIT_UP, BIT_DOWN, BIT_LEFT, BIT_RIGHT)

        private fun getBaseCost(mask: Int): Long = when (mask) {
            MASK_VERT -> 2L
            MASK_HORIZ -> 3L
            MASK_F -> 5L
            MASK_7 -> 7L
            MASK_L -> 11L
            MASK_J -> 13L
            else -> 0L
        }

        private fun charToMask(ch: Char): Int = when (ch) {
            '#' -> MASK_OBSTRUCTION
            '|' -> MASK_VERT
            '-' -> MASK_HORIZ
            'F' -> MASK_F
            '7' -> MASK_7
            'L' -> MASK_L
            'J' -> MASK_J
            else -> MASK_EMPTY
        }

        private fun maskToChar(mask: Int): Char = when (mask) {
            MASK_VERT -> '|'
            MASK_HORIZ -> '-'
            MASK_F -> 'F'
            MASK_7 -> '7'
            MASK_L -> 'L'
            MASK_J -> 'J'
            MASK_OBSTRUCTION -> '#'
            else -> '.'
        }
    }

    override fun solvePart1(input: String): String {
        val grid = deduceGrid(input)
        val time = calculateTotalPrintTime(grid)
        return time.toString()
    }

    internal fun deduceGrid(input: String): Array<CharArray> {
        val lines = input.lines().filter { it.isNotBlank() }
        val h = lines.size
        val w = lines[0].length

        val hPad = h + 2
        val wPad = w + 2
        val gridPadded = IntArray(hPad * wPad) { MASK_OBSTRUCTION }

        for (r in 0 until h) {
            val line = lines[r]
            for (c in 0 until w) {
                gridPadded[(r + 1) * wPad + (c + 1)] = charToMask(line[c])
            }
        }

        val queueIdx = IntArray(hPad * wPad * 4)
        val inQueue = BooleanArray(hPad * wPad)
        runQueueDeductionPadded(gridPadded, hPad, wPad, queueIdx, inQueue)

        return Array(h) { r ->
            CharArray(w) { c ->
                maskToChar(gridPadded[(r + 1) * wPad + (c + 1)])
            }
        }
    }

    override fun solvePart2(input: String): String {
        val grid = deduceFullLoopGrid(input)
        val time = calculateTotalPrintTime(grid)
        return time.toString()
    }

    internal fun deduceFullLoopGrid(input: String): Array<CharArray> {
        val lines = input.lines().filter { it.isNotBlank() }
        val h = lines.size
        val w = lines[0].length

        val hPad = h + 2
        val wPad = w + 2
        val gridPadded = IntArray(hPad * wPad) { MASK_OBSTRUCTION }

        var totalTraceTiles = 0
        for (r in 0 until h) {
            val line = lines[r]
            for (c in 0 until w) {
                val mask = charToMask(line[c])
                gridPadded[(r + 1) * wPad + (c + 1)] = mask
                if (mask != MASK_OBSTRUCTION) {
                    totalTraceTiles++
                }
            }
        }

        val queueIdx = IntArray(hPad * wPad * 4)
        val inQueue = BooleanArray(hPad * wPad)
        val visitedBuf = BooleanArray(hPad * wPad)
        val deductedStack = IntArray(hPad * wPad)

        runQueueDeductionPadded(gridPadded, hPad, wPad, queueIdx, inQueue)
        solveDFSOptimizedPadded(gridPadded, hPad, wPad, totalTraceTiles, queueIdx, inQueue, visitedBuf, deductedStack)

        return Array(h) { r ->
            CharArray(w) { c ->
                maskToChar(gridPadded[(r + 1) * wPad + (c + 1)])
            }
        }
    }

    private fun runQueueDeductionPadded(
        grid: IntArray,
        hPad: Int,
        wPad: Int,
        queueIdx: IntArray,
        inQueue: BooleanArray
    ) {
        var head = 0
        var tail = 0

        val offsets = intArrayOf(-wPad, wPad, -1, 1)

        for (r in 1..hPad - 2) {
            for (c in 1..wPad - 2) {
                val idx = r * wPad + c
                if (grid[idx] == MASK_EMPTY) {
                    queueIdx[tail++] = idx
                    inQueue[idx] = true
                }
            }
        }

        while (head < tail) {
            val idx = queueIdx[head++]
            inQueue[idx] = false

            if (grid[idx] != MASK_EMPTY) continue

            var validCount = 0
            var singleValidMask = 0

            for (tileMask in CANDIDATE_MASKS) {
                if (isValidTileMaskPadded(grid, idx, tileMask, wPad)) {
                    validCount++
                    if (validCount == 1) {
                        singleValidMask = tileMask
                    } else {
                        break
                    }
                }
            }

            if (validCount == 1) {
                grid[idx] = singleValidMask

                for (off in offsets) {
                    val nIdx = idx + off
                    if (grid[nIdx] == MASK_EMPTY && !inQueue[nIdx]) {
                        queueIdx[tail++] = nIdx
                        inQueue[nIdx] = true
                    }
                }
            }
        }
    }

    private fun runQueueDeductionTrackPadded(
        grid: IntArray,
        wPad: Int,
        queueIdx: IntArray,
        inQueue: BooleanArray,
        deductedStack: IntArray,
        stackStart: Int,
        stackEnd: Int
    ): Int {
        var head = 0
        var tail = 0
        var currentEnd = stackEnd
        val offsets = intArrayOf(-wPad, wPad, -1, 1)

        for (k in stackStart until stackEnd) {
            val idx = deductedStack[k]
            for (off in offsets) {
                val nIdx = idx + off
                if (grid[nIdx] == MASK_EMPTY && !inQueue[nIdx]) {
                    queueIdx[tail++] = nIdx
                    inQueue[nIdx] = true
                }
            }
        }

        while (head < tail) {
            val idx = queueIdx[head++]
            inQueue[idx] = false

            if (grid[idx] != MASK_EMPTY) continue

            var validCount = 0
            var singleValidMask = 0

            for (tileMask in CANDIDATE_MASKS) {
                if (isValidTileMaskPadded(grid, idx, tileMask, wPad)) {
                    validCount++
                    if (validCount == 1) {
                        singleValidMask = tileMask
                    } else {
                        break
                    }
                }
            }

            if (validCount == 0) {
                while (head < tail) {
                    val cIdx = queueIdx[head++]
                    inQueue[cIdx] = false
                }
                return -1
            }

            if (validCount == 1) {
                grid[idx] = singleValidMask
                deductedStack[currentEnd++] = idx

                for (off in offsets) {
                    val nIdx = idx + off
                    if (grid[nIdx] == MASK_EMPTY && !inQueue[nIdx]) {
                        queueIdx[tail++] = nIdx
                        inQueue[nIdx] = true
                    }
                }
            }
        }

        return currentEnd
    }

    private fun solveDFSOptimizedPadded(
        grid: IntArray,
        hPad: Int,
        wPad: Int,
        totalTraceTiles: Int,
        queueIdx: IntArray,
        inQueue: BooleanArray,
        visitedBuf: BooleanArray,
        deductedStack: IntArray
    ): Boolean {
        val emptyIndices = IntArray(hPad * wPad)
        var numEmpty = 0

        for (r in 1..hPad - 2) {
            for (c in 1..wPad - 2) {
                val idx = r * wPad + c
                if (grid[idx] == MASK_EMPTY) {
                    emptyIndices[numEmpty++] = idx
                }
            }
        }

        return solveDFSRecursivePadded(
            grid, hPad, wPad, totalTraceTiles, emptyIndices, numEmpty,
            queueIdx, inQueue, visitedBuf, deductedStack, 0
        )
    }

    private fun solveDFSRecursivePadded(
        grid: IntArray,
        hPad: Int,
        wPad: Int,
        totalTraceTiles: Int,
        emptyIndices: IntArray,
        numEmpty: Int,
        queueIdx: IntArray,
        inQueue: BooleanArray,
        visitedBuf: BooleanArray,
        deductedStack: IntArray,
        stackTop: Int
    ): Boolean {
        if (numEmpty == 0) {
            return isSingleClosedLoopPadded(grid, hPad, wPad, totalTraceTiles, visitedBuf)
        }

        var minCandidates = 7
        var bestIdx = -1
        var m1 = 0; var m2 = 0; var m3 = 0; var m4 = 0; var m5 = 0; var m6 = 0

        for (k in 0 until numEmpty) {
            val i = emptyIndices[k]
            if (grid[i] != MASK_EMPTY) continue

            var count = 0
            var cm1 = 0; var cm2 = 0; var cm3 = 0; var cm4 = 0; var cm5 = 0; var cm6 = 0

            for (tileMask in CANDIDATE_MASKS) {
                if (isValidTileMaskPadded(grid, i, tileMask, wPad)) {
                    count++
                    when (count) {
                        1 -> cm1 = tileMask
                        2 -> cm2 = tileMask
                        3 -> cm3 = tileMask
                        4 -> cm4 = tileMask
                        5 -> cm5 = tileMask
                        6 -> cm6 = tileMask
                    }
                }
            }

            if (count == 0) return false

            if (count < minCandidates) {
                minCandidates = count
                bestIdx = i
                m1 = cm1; m2 = cm2; m3 = cm3; m4 = cm4; m5 = cm5; m6 = cm6
                if (minCandidates == 1) break
            }
        }

        if (bestIdx == -1) {
            return isSingleClosedLoopPadded(grid, hPad, wPad, totalTraceTiles, visitedBuf)
        }

        val candidatesToTry = IntArray(minCandidates)
        if (minCandidates >= 1) candidatesToTry[0] = m1
        if (minCandidates >= 2) candidatesToTry[1] = m2
        if (minCandidates >= 3) candidatesToTry[2] = m3
        if (minCandidates >= 4) candidatesToTry[3] = m4
        if (minCandidates >= 5) candidatesToTry[4] = m5
        if (minCandidates >= 6) candidatesToTry[5] = m6

        val nextEmptyIndices = IntArray(numEmpty)

        for (tileMask in candidatesToTry) {
            grid[bestIdx] = tileMask
            deductedStack[stackTop] = bestIdx

            val newStackTop = runQueueDeductionTrackPadded(
                grid, wPad, queueIdx, inQueue, deductedStack, stackTop, stackTop + 1
            )

            var validBranch = (newStackTop != -1)
            if (validBranch) {
                for (k in stackTop until newStackTop) {
                    if (checkEarlySubLoopPadded(grid, wPad, deductedStack[k], totalTraceTiles, visitedBuf)) {
                        validBranch = false
                        break
                    }
                }
            }

            if (validBranch) {
                var nextNumEmpty = 0
                for (k in 0 until numEmpty) {
                    val idx = emptyIndices[k]
                    if (grid[idx] == MASK_EMPTY) {
                        nextEmptyIndices[nextNumEmpty++] = idx
                    }
                }

                if (solveDFSRecursivePadded(
                        grid, hPad, wPad, totalTraceTiles, nextEmptyIndices, nextNumEmpty,
                        queueIdx, inQueue, visitedBuf, deductedStack, newStackTop
                    )
                ) {
                    return true
                }
            }

            // Backtrack in-place!
            val backtrackEnd = if (newStackTop != -1) newStackTop else stackTop + 1
            for (k in stackTop until backtrackEnd) {
                grid[deductedStack[k]] = MASK_EMPTY
            }
        }

        return false
    }

    private fun checkEarlySubLoopPadded(
        grid: IntArray,
        wPad: Int,
        startIdx: Int,
        totalTraceTiles: Int,
        visited: BooleanArray
    ): Boolean {
        val offsets = intArrayOf(-wPad, wPad, -1, 1)
        var curr = startIdx
        var prev = -1
        var count = 0

        while (true) {
            visited[curr] = true
            count++

            val mask = grid[curr]
            var next = -1
            var knownNeighbors = 0

            for (d in 0 until 4) {
                val dBit = DIR_BIT[d]
                if ((mask and dBit) != 0) {
                    val nIdx = curr + offsets[d]
                    if (grid[nIdx] > MASK_EMPTY) {
                        knownNeighbors++
                        if (nIdx != prev && next == -1) {
                            next = nIdx
                        }
                    }
                }
            }

            if (knownNeighbors < 2 || next == -1) {
                var p = startIdx
                var pPrev = -1
                while (p != -1 && visited[p]) {
                    visited[p] = false
                    val pMask = grid[p]
                    var pNext = -1
                    for (d in 0 until 4) {
                        if ((pMask and DIR_BIT[d]) != 0) {
                            val nIdx = p + offsets[d]
                            if (grid[nIdx] > MASK_EMPTY && nIdx != pPrev) {
                                pNext = nIdx
                                break
                            }
                        }
                    }
                    pPrev = p
                    p = pNext
                }
                return false
            }

            if (visited[next]) {
                val isSubLoop = (next == startIdx) && (count < totalTraceTiles)
                visited.fill(false)
                return isSubLoop
            }

            prev = curr
            curr = next
        }
    }

    private fun isSingleClosedLoopPadded(
        grid: IntArray,
        hPad: Int,
        wPad: Int,
        totalTraceTiles: Int,
        visited: BooleanArray
    ): Boolean {
        val startIdx = (0 until hPad * wPad).firstOrNull { grid[it] > MASK_EMPTY } ?: return false
        visited.fill(false)

        val offsets = intArrayOf(-wPad, wPad, -1, 1)
        var currIdx = startIdx
        var prevIdx = -1
        var count = 0

        while (true) {
            if (visited[currIdx]) {
                return currIdx == startIdx && count == totalTraceTiles
            }

            visited[currIdx] = true
            count++

            val mask = grid[currIdx]
            var nextIdx = -1
            for (i in 0 until 4) {
                val dBit = DIR_BIT[i]
                if ((mask and dBit) != 0) {
                    val nIdx = currIdx + offsets[i]
                    if (nIdx != prevIdx) {
                        nextIdx = nIdx
                        break
                    }
                }
            }

            if (nextIdx == -1) return false
            prevIdx = currIdx
            currIdx = nextIdx
        }
    }

    private fun isValidTileMaskPadded(
        grid: IntArray,
        idx: Int,
        tileMask: Int,
        wPad: Int
    ): Boolean {
        // UP: idx - wPad
        val nUp = grid[idx - wPad]
        if ((tileMask and BIT_UP) != 0) {
            if (nUp == MASK_OBSTRUCTION || (nUp > MASK_EMPTY && (nUp and BIT_DOWN) == 0)) return false
        } else {
            if (nUp > MASK_EMPTY && (nUp and BIT_DOWN) != 0) return false
        }

        // DOWN: idx + wPad
        val nDown = grid[idx + wPad]
        if ((tileMask and BIT_DOWN) != 0) {
            if (nDown == MASK_OBSTRUCTION || (nDown > MASK_EMPTY && (nDown and BIT_UP) == 0)) return false
        } else {
            if (nDown > MASK_EMPTY && (nDown and BIT_UP) != 0) return false
        }

        // LEFT: idx - 1
        val nLeft = grid[idx - 1]
        if ((tileMask and BIT_LEFT) != 0) {
            if (nLeft == MASK_OBSTRUCTION || (nLeft > MASK_EMPTY && (nLeft and BIT_RIGHT) == 0)) return false
        } else {
            if (nLeft > MASK_EMPTY && (nLeft and BIT_RIGHT) != 0) return false
        }

        // RIGHT: idx + 1
        val nRight = grid[idx + 1]
        if ((tileMask and BIT_RIGHT) != 0) {
            if (nRight == MASK_OBSTRUCTION || (nRight > MASK_EMPTY && (nRight and BIT_LEFT) == 0)) return false
        } else {
            if (nRight > MASK_EMPTY && (nRight and BIT_LEFT) != 0) return false
        }

        return true
    }

    internal fun calculateTotalPrintTime(grid: Array<CharArray>): Long {
        val h = grid.size
        val w = grid[0].size
        var totalTime = 0L

        for (r in 0 until h) {
            for (c in 0 until w) {
                val ch = grid[r][c]
                val mask = charToMask(ch)
                val baseCost = getBaseCost(mask)
                if (baseCost == 0L) continue
                val posFactor = 1L + r + 1000L * c
                totalTime += baseCost * posFactor
            }
        }
        return totalTime
    }
}
