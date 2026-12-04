package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import com.pancoku.adventofcode.utils.Point
import com.pancoku.adventofcode.utils.green
import kotlin.collections.get
import kotlin.compareTo
import kotlin.math.min

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day04
 * <p>
 * @author lijun
 * @since 2026-12-04
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 4)
class Day04 : AbsDaySolver() {

    override fun solvePart1(input: String): Long {
        val answer = input.lines()
            .parallelStream()
            .filter { it.isNotBlank() }
            .mapToLong { minInstructions(it.trim()).toLong() }
            .sum()
        return answer
    }

    internal fun minInstructions(barcode: String): Int {
        val n = barcode.length
        if (n <= 1) return n

        // line length <= 64, pack bitmasks into 6 Longs (zero heap allocation)
        var rMask = 0L
        var oMask = 0L
        var yMask = 0L
        var gMask = 0L
        var bMask = 0L
        var vMask = 0L

        for (i in 0 until n) {
            val bit = 1L shl i
            when (barcode[i]) {
                'r' -> rMask = rMask or bit
                'o' -> oMask = oMask or bit
                'y' -> yMask = yMask or bit
                'g' -> gMask = gMask or bit
                'b' -> bMask = bMask or bit
                'v' -> vMask = vMask or bit
            }
        }

        val allKnown = rMask or oMask or yMask or gMask or bMask or vMask
        if (allKnown == 0L) return 1

        // Test candidate periods p in ascending order
        for (p in 1 until n) {
            if (!hasConflictInPeriod(p, n, rMask, oMask, yMask, gMask, bMask, vMask)) {
                return p
            }
        }
        return n

    }

    /**
     * Uses bit-folding to verify if period [p] has any color conflicts in O(L / p) bitwise operations.
     */
    private fun hasConflictInPeriod(
        p: Int, n: Int,
        r: Long, o: Long, y: Long, g: Long, b: Long, v: Long
    ): Boolean {
        var fr = 0L; var fo = 0L; var fy = 0L
        var fg = 0L; var fb = 0L; var fv = 0L

        // Fold all chunks of length p into the lowest p bits via bitwise OR
        var shift = 0
        while (shift < n) {
            fr = fr or (r ushr shift)
            fo = fo or (o ushr shift)
            fy = fy or (y ushr shift)
            fg = fg or (g ushr shift)
            fb = fb or (b ushr shift)
            fv = fv or (v ushr shift)
            shift += p
        }

        val periodMask = (1L shl p) - 1L
        fr = fr and periodMask; fo = fo and periodMask; fy = fy and periodMask
        fg = fg and periodMask; fb = fb and periodMask; fv = fv and periodMask

        // Pairwise overlap detection: works accurately even when 3 or 5 colors collide at the same bit
        var seen = fr
        var conflict = seen and fo; seen = seen or fo
        conflict = conflict or (seen and fy); seen = seen or fy
        conflict = conflict or (seen and fg); seen = seen or fg
        conflict = conflict or (seen and fb); seen = seen or fb
        conflict = conflict or (seen and fv)

        return conflict != 0L
    }

    override fun solvePart2(input: String): Int {
        val barcode = input.filterNot { it.isWhitespace() }
        return minInstructions2(barcode)
    }

    internal fun minInstructions2(barcode: String): Int {
        val n = barcode.length
        if (n <= 1) return n

        val words = (n + 63) ushr 6
        // 6 bitmasks for colors: r(0), o(1), y(2), g(3), b(4), v(5)
        val masks = Array(6) { LongArray(words) }
        var hasAnyKnown = false

        for (i in 0 until n) {
            val cIdx = when (barcode[i]) {
                'r' -> 0
                'o' -> 1
                'y' -> 2
                'g' -> 3
                'b' -> 4
                'v' -> 5
                else -> -1
            }
            if (cIdx != -1) {
                masks[cIdx][i ushr 6] = masks[cIdx][i ushr 6] or (1L shl (i and 63))
                hasAnyKnown = true
            }
        }

        if (!hasAnyKnown) return 1

        // Reusable buffer to accumulate folded bits for the first period [0 until p]
        val maxPeriodWords = (n + 63) ushr 6
        val seen = LongArray(maxPeriodWords)
        val currColor = LongArray(words)

        // Test each candidate period p in ascending order
        for (p in 1 until n) {
            if (!hasConflictInGiantBarcode(p, n, words, masks, seen, currColor)) {
                return p
            }
        }
        return n
    }

    /**
     * Checks if period [p] has any color conflicts across the entire [n]-length barcode
     * using 64-bit word-aligned bit-folding.
     */
    private fun hasConflictInGiantBarcode(
        p: Int,
        n: Int,
        totalWords: Int,
        masks: Array<LongArray>,
        seen: LongArray,
        currColor: LongArray
    ): Boolean {
        val pWords = (p + 63) ushr 6
        for (w in 0 until pWords) {
            seen[w] = 0L
        }

        for (c in 0 until 6) {
            // Clear buffer for the current color
            for (w in 0 until pWords) {
                currColor[w] = 0L
            }

            val colorMask = masks[c]
            var offset = 0
            while (offset < n) {
                val chunkLen = minOf(p, n - offset)
                val startWord = offset ushr 6
                val bitShift = offset and 63
                val fullWords = chunkLen ushr 6
                val remBits = chunkLen and 63

                // Fold full 64-bit words of this color into currColor
                for (w in 0 until fullWords) {
                    val extracted = if (bitShift == 0) {
                        colorMask[startWord + w]
                    } else {
                        val lo = colorMask[startWord + w] ushr bitShift
                        val hi = if (startWord + w + 1 < totalWords) {
                            colorMask[startWord + w + 1] shl (64 - bitShift)
                        } else 0L
                        lo or hi
                    }
                    currColor[w] = currColor[w] or extracted
                }

                // Fold remaining tail bits (< 64) into currColor
                if (remBits > 0) {
                    val w = fullWords
                    val tailMask = (1L shl remBits) - 1L
                    val extracted = (if (bitShift == 0) {
                        colorMask[startWord + w]
                    } else {
                        val lo = colorMask[startWord + w] ushr bitShift
                        val hi = if (startWord + w + 1 < totalWords) {
                            colorMask[startWord + w + 1] shl (64 - bitShift)
                        } else 0L
                        lo or hi
                    }) and tailMask
                    currColor[w] = currColor[w] or extracted
                }

                offset += p
            }

            // Now compare this color's complete folded pattern against all previously seen colors
            for (w in 0 until pWords) {
                if ((seen[w] and currColor[w]) != 0L) return true
                seen[w] = seen[w] or currColor[w]
            }
        }

        return false
    }
}
