package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver
import java.math.BigInteger
import java.util.PriorityQueue

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day10
 * <p>
 * @author lijun
 * @since 2026-12-10
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 10)
class Day10 : AbsDaySolver() {

    data class Point(val r: Int, val c: Int)

    class StateKey(val indices: IntArray) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is StateKey) return false
            return indices.contentEquals(other.indices)
        }

        override fun hashCode(): Int {
            return indices.contentHashCode()
        }
    }

    private class SmallNode(val key: Long, val g: Int, val f: Int) : Comparable<SmallNode> {
        override fun compareTo(other: SmallNode): Int = this.f.compareTo(other.f)
    }

    private class LargeNode(val key: StateKey, val g: Int, val f: Int) : Comparable<LargeNode> {
        override fun compareTo(other: LargeNode): Int = this.f.compareTo(other.f)
    }

    override fun solvePart1(input: String): String {
        val regions = input.trim().split(Regex("\\r?\\n\\r?\\n"))
            .filter { it.isNotBlank() }

        var totalProduct = BigInteger.ONE

        for (regionStr in regions) {
            val minInstructions = solveRegion(regionStr)
            totalProduct = totalProduct.multiply(BigInteger.valueOf(minInstructions))
        }

        return totalProduct.toString()
    }

    internal fun solveRegion(regionStr: String): Long {
        val lines = regionStr.lines().filter { it.isNotBlank() }
        val h = lines.size
        val w = lines[0].length

        val robots = mutableListOf<Point>()
        val shelters = mutableListOf<Point>()

        for (r in 0 until h) {
            val line = lines[r]
            for (c in 0 until w) {
                when (line[c]) {
                    '@' -> robots.add(Point(r, c))
                    'S' -> shelters.add(Point(r, c))
                }
            }
        }

        val k = robots.size
        if (k == 0) return 0L

        val costMatrix = Array(k) { LongArray(k) { 1_000_000L } }

        val dr = intArrayOf(-1, 1, 0, 0)
        val dc = intArrayOf(0, 0, -1, 1)

        for (i in 0 until k) {
            val start = robots[i]
            val dist = Array(h) { IntArray(w) { -1 } }
            val queue = ArrayDeque<Point>()

            dist[start.r][start.c] = 0
            queue.add(start)

            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val d = dist[curr.r][curr.c]

                for (dir in 0 until 4) {
                    val nr = curr.r + dr[dir]
                    val nc = curr.c + dc[dir]

                    if (nr in 0 until h && nc in 0 until w && lines[nr][nc] != '#' && dist[nr][nc] == -1) {
                        dist[nr][nc] = d + 1
                        queue.add(Point(nr, nc))
                    }
                }
            }

            for (j in 0 until k) {
                val shelter = shelters[j]
                val d = dist[shelter.r][shelter.c]
                if (d != -1) {
                    costMatrix[i][j] = d.toLong()
                }
            }
        }

        return hungarian(costMatrix)
    }

    internal fun hungarian(cost: Array<LongArray>): Long {
        val n = cost.size
        val u = LongArray(n + 1)
        val v = LongArray(n + 1)
        val p = IntArray(n + 1)
        val way = IntArray(n + 1)

        for (i in 1..n) {
            p[0] = i
            var j0 = 0
            val minv = LongArray(n + 1) { Long.MAX_VALUE }
            val used = BooleanArray(n + 1)

            do {
                used[j0] = true
                val i0 = p[j0]
                var delta = Long.MAX_VALUE
                var j1 = 0

                for (j in 1..n) {
                    if (!used[j]) {
                        val cur = cost[i0 - 1][j - 1] - u[i0] - v[j]
                        if (cur < minv[j]) {
                            minv[j] = cur
                            way[j] = j0
                        }
                        if (minv[j] < delta) {
                            delta = minv[j]
                            j1 = j
                        }
                    }
                }

                for (j in 0..n) {
                    if (used[j]) {
                        u[p[j]] += delta
                        v[j] -= delta
                    } else {
                        minv[j] -= delta
                    }
                }
                j0 = j1
            } while (p[j0] != 0)

            do {
                val j1 = way[j0]
                p[j0] = p[j1]
                j0 = j1
            } while (j0 != 0)
        }

        return -v[0]
    }

    override fun solvePart2(input: String): String {
        val regions = input.trim().split(Regex("\\r?\\n\\r?\\n"))
            .filter { it.isNotBlank() }

        var totalProduct = BigInteger.ONE

        for (regionStr in regions) {
            val minInstructions = solveRegionBroadcast(regionStr)
            totalProduct = totalProduct.multiply(BigInteger.valueOf(minInstructions))
        }

        return totalProduct.toString()
    }

    internal fun solveRegionBroadcast(regionStr: String): Long {
        val lines = regionStr.lines().filter { it.isNotBlank() }
        val h = lines.size
        val w = lines[0].length

        val robots = mutableListOf<Int>()
        val shelterSet = BooleanArray(h * w)

        for (r in 0 until h) {
            val line = lines[r]
            for (c in 0 until w) {
                val idx = r * w + c
                when (line[c]) {
                    '@' -> robots.add(idx)
                    'S' -> shelterSet[idx] = true
                }
            }
        }

        val k = robots.size
        if (k == 0) return 0L

        // 1. Precompute single-robot shortest distance from all shelters using reverse BFS
        val distToShelter = IntArray(h * w) { 1_000_000 }
        val bfsQueue = IntArray(h * w)
        var head = 0
        var tail = 0

        for (i in 0 until h * w) {
            if (shelterSet[i]) {
                distToShelter[i] = 0
                bfsQueue[tail++] = i
            }
        }

        val offsets = intArrayOf(-w, w, -1, 1)

        while (head < tail) {
            val curr = bfsQueue[head++]
            val d = distToShelter[curr]
            val r = curr / w
            val c = curr % w

            if (r > 0) {
                val nIdx = curr - w
                if (lines[r - 1][c] != '#' && distToShelter[nIdx] == 1_000_000) {
                    distToShelter[nIdx] = d + 1
                    bfsQueue[tail++] = nIdx
                }
            }
            if (r < h - 1) {
                val nIdx = curr + w
                if (lines[r + 1][c] != '#' && distToShelter[nIdx] == 1_000_000) {
                    distToShelter[nIdx] = d + 1
                    bfsQueue[tail++] = nIdx
                }
            }
            if (c > 0) {
                val nIdx = curr - 1
                if (lines[r][c - 1] != '#' && distToShelter[nIdx] == 1_000_000) {
                    distToShelter[nIdx] = d + 1
                    bfsQueue[tail++] = nIdx
                }
            }
            if (c < w - 1) {
                val nIdx = curr + 1
                if (lines[r][c + 1] != '#' && distToShelter[nIdx] == 1_000_000) {
                    distToShelter[nIdx] = d + 1
                    bfsQueue[tail++] = nIdx
                }
            }
        }

        fun isGoal(indices: IntArray): Boolean {
            for (i in 0 until k) {
                val idx = indices[i]
                if (!shelterSet[idx]) return false
                for (j in i + 1 until k) {
                    if (indices[j] == idx) return false
                }
            }
            return true
        }

        fun heuristic(indices: IntArray): Int {
            var maxD = 0
            var sumD = 0
            for (i in 0 until k) {
                val d = distToShelter[indices[i]]
                if (d > maxD) maxD = d
                sumD += d
            }
            val avgD = (sumD + k - 1) / k
            return kotlin.math.max(maxD, avgD)
        }

        fun applyBroadcast(indices: IntArray, dirIdx: Int, out: IntArray) {
            for (i in 0 until k) {
                out[i] = indices[i]
            }

            val currentOccupied = BooleanArray(h * w)
            for (i in 0 until k) {
                currentOccupied[indices[i]] = true
            }

            val off = offsets[dirIdx]

            for (i in 0 until k) {
                val curr = indices[i]
                val r = curr / w
                val c = curr % w

                var canMove = false
                when (dirIdx) {
                    0 -> canMove = (r > 0 && lines[r - 1][c] != '#')
                    1 -> canMove = (r < h - 1 && lines[r + 1][c] != '#')
                    2 -> canMove = (c > 0 && lines[r][c - 1] != '#')
                    3 -> canMove = (c < w - 1 && lines[r][c + 1] != '#')
                }

                if (canMove) {
                    val target = curr + off
                    if (!currentOccupied[target]) {
                        out[i] = target
                    }
                }
            }
        }

        val startIndices = robots.toIntArray()
        if (isGoal(startIndices)) return 0L

        val isSmallK = (k <= 4)
        fun packLongKey(indices: IntArray): Long {
            var key = 0L
            for (i in 0 until k) {
                key = (key shl 16) or (indices[i].toLong() and 0xFFFFL)
            }
            return key
        }

        fun unpackLongKey(key: Long, out: IntArray) {
            var temp = key
            for (i in k - 1 downTo 0) {
                out[i] = (temp and 0xFFFFL).toInt()
                temp = temp ushr 16
            }
        }

        if (isSmallK) {
            val startKey = packLongKey(startIndices)
            val distMap = HashMap<Long, Int>()
            val pq = PriorityQueue<SmallNode>()

            val currBuf = IntArray(k)
            val nextIndices = IntArray(k)

            distMap[startKey] = 0
            val startH = heuristic(startIndices)
            pq.add(SmallNode(startKey, 0, startH))

            while (pq.isNotEmpty()) {
                val node = pq.poll()
                val key = node.key
                val g = node.g
                if (g > (distMap[key] ?: Int.MAX_VALUE)) continue

                unpackLongKey(key, currBuf)
                if (isGoal(currBuf)) {
                    return g.toLong()
                }

                for (d in 0 until 4) {
                    applyBroadcast(currBuf, d, nextIndices)
                    val newKey = packLongKey(nextIndices)
                    val newG = g + 1

                    if (newG < (distMap[newKey] ?: Int.MAX_VALUE)) {
                        distMap[newKey] = newG
                        val hVal = heuristic(nextIndices)
                        pq.add(SmallNode(newKey, newG, newG + hVal))
                    }
                }
            }
        } else {
            val startKey = StateKey(startIndices)
            val distMap = HashMap<StateKey, Int>()
            val pq = PriorityQueue<LargeNode>()

            distMap[startKey] = 0
            val startH = heuristic(startIndices)
            pq.add(LargeNode(startKey, 0, startH))

            while (pq.isNotEmpty()) {
                val node = pq.poll()
                val keyObj = node.key
                val g = node.g
                if (g > (distMap[keyObj] ?: Int.MAX_VALUE)) continue

                val currBuf = keyObj.indices
                if (isGoal(currBuf)) {
                    return g.toLong()
                }

                for (d in 0 until 4) {
                    val nextArr = IntArray(k)
                    applyBroadcast(currBuf, d, nextArr)
                    val newKeyObj = StateKey(nextArr)
                    val newG = g + 1

                    if (newG < (distMap[newKeyObj] ?: Int.MAX_VALUE)) {
                        distMap[newKeyObj] = newG
                        val hVal = heuristic(nextArr)
                        pq.add(LargeNode(newKeyObj, newG, newG + hVal))
                    }
                }
            }
        }

        return -1L
    }
}
