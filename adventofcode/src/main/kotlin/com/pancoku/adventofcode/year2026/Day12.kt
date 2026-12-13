package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day12
 * <p>
 * @author lijun
 * @since 2026-12-12
 * @version 1.0
 *
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 12)
class Day12 : AbsDaySolver() {

    enum class Door(val idx: Int) {
        TOP(0), BOTTOM(1), LEFT(2), RIGHT(3)
    }

    data class RoomDef(
        val name: Char,
        val recursiveGrid: Array<CharArray>,
        val mundaneGrid: Array<CharArray>
    ) {
        val height: Int get() = mundaneGrid.size
        val width: Int get() = mundaneGrid[0].size
    }

    private class IndexedMinHeap(capacity: Int) {
        private var heapNodes = IntArray(capacity)
        private var heapDists = LongArray(capacity)
        private var heapPos = IntArray(capacity)
        private var seenGen = IntArray(capacity)
        var gen = 0
            private set
        var size = 0
            private set

        fun nextRun(): Int {
            size = 0
            if (gen == Int.MAX_VALUE) {
                seenGen.fill(0)
                gen = 0
            }
            return ++gen
        }

        fun ensureNode(node: Int, currentGen: Int): Boolean {
            if (seenGen[node] != currentGen) {
                seenGen[node] = currentGen
                heapPos[node] = -1
                return true
            }
            return false
        }

        fun isVisited(node: Int, currentGen: Int): Boolean = seenGen[node] == currentGen

        fun pushOrDecrease(node: Int, newDist: Long) {
            var i = heapPos[node]
            if (i < 0) {
                i = size++
            } else if (newDist >= heapDists[i]) {
                return
            }

            while (i > 0) {
                val parent = (i - 1) ushr 1
                val parentDist = heapDists[parent]
                if (newDist >= parentDist) break
                val parentNode = heapNodes[parent]
                heapNodes[i] = parentNode
                heapDists[i] = parentDist
                heapPos[parentNode] = i
                i = parent
            }
            heapNodes[i] = node
            heapDists[i] = newDist
            heapPos[node] = i
        }

        fun popMinNode(): Int {
            val minNode = heapNodes[0]
            heapPos[minNode] = -1
            val lastIdx = --size
            if (lastIdx > 0) {
                val lastNode = heapNodes[lastIdx]
                val lastDist = heapDists[lastIdx]
                var i = 0
                val half = size ushr 1
                while (i < half) {
                    var child = (i shl 1) + 1
                    var childDist = heapDists[child]
                    val right = child + 1
                    if ((right < size) && (heapDists[right] < childDist)) {
                        child = right
                        childDist = heapDists[right]
                    }
                    if (lastDist <= childDist) break
                    val childNode = heapNodes[child]
                    heapNodes[i] = childNode
                    heapDists[i] = childDist
                    heapPos[childNode] = i
                    i = child
                }
                heapNodes[i] = lastNode
                heapDists[i] = lastDist
                heapPos[lastNode] = i
            }
            return minNode
        }
    }

    override fun solvePart1(input: String): String {
        val rooms = parseRooms(input)
        val ans = solvePart1Steps(rooms, targetRoom = 'T', expansions = 8)
        return ans.toString()
    }

    internal fun solvePart1Steps(
        rooms: Map<Char, RoomDef>,
        targetRoom: Char = 'T',
        expansions: Int = 8
    ): Long {
        val roomList = rooms.values.toList()
        val numRooms = roomList.size
        val charToId = HashMap<Char, Int>(numRooms * 2)
        for (i in 0 until numRooms) {
            charToId[roomList[i].name] = i
        }
        val targetId = charToId[targetRoom] ?: error("Target room '$targetRoom' not found")

        val heights = IntArray(numRooms)
        val widths = IntArray(numRooms)
        val recGrids = Array(numRooms) { id ->
            val room = roomList[id]
            val h = room.height
            val w = room.width
            heights[id] = h
            widths[id] = w
            IntArray(h * w).also { flat ->
                for (r in 0 until h) {
                    val row = room.recursiveGrid[r]
                    val offset = r * w
                    for (c in 0 until w) {
                        flat[offset + c] = charToId[row[c]] ?: error("Unknown room '${row[c]}'")
                    }
                }
            }
        }

        val maxArea = (0 until numRooms).maxOf { heights[it] * widths[it] }
        val maxNodes = maxArea * 4

        var curMats = computeMundaneDistances(roomList, maxArea)
        if (expansions < 0) {
            return curMats[targetId][Door.LEFT.idx * 4 + Door.RIGHT.idx]
        }

        val extNeighborsByDim = HashMap<Long, IntArray>(4)
        val outerDoorsByDim = HashMap<Long, IntArray>(4)
        val roomExtNeighbors = Array(numRooms) { id ->
            val h = heights[id]
            val w = widths[id]
            val key = (h.toLong() shl 32) or w.toLong()
            extNeighborsByDim.computeIfAbsent(key) { buildExtNeighbors(h, w) }
        }
        val roomOuterNodes = Array(numRooms) { id ->
            val h = heights[id]
            val w = widths[id]
            val key = (h.toLong() shl 32) or w.toLong()
            outerDoorsByDim.computeIfAbsent(key) { outerDoorNodes(h, w) }
        }

        val dist = LongArray(maxNodes)
        val heap = IndexedMinHeap(maxNodes)

        repeat(expansions) {
            val nextMats = Array(numRooms) { LongArray(16) { INF } }

            for (id in 0 until numRooms) {
                val recGrid = recGrids[id]
                val extNeighbors = roomExtNeighbors[id]
                val outerNodes = roomOuterNodes[id]
                val newMat = nextMats[id]

                for (d1 in 0 until 4) {
                    newMat[d1 * 4 + d1] = 0L
                }

                // Distances are undirected/symmetric, so running from d1 = 0, 1, 2 fills all pairs.
                for (d1 in 0 until 3) {
                    val g = runDijkstra(
                        srcNode = outerNodes[d1],
                        recGrid = recGrid,
                        curMats = curMats,
                        extNeighbors = extNeighbors,
                        outerNodes = outerNodes,
                        minTargetIdx = d1 + 1,
                        maxTargetIdx = 3,
                        dist = dist,
                        heap = heap
                    )
                    for (d2 in (d1 + 1) until 4) {
                        val tNode = outerNodes[d2]
                        val d = if (heap.isVisited(tNode, g)) dist[tNode] else INF
                        newMat[d1 * 4 + d2] = d
                        newMat[d2 * 4 + d1] = d
                    }
                }
            }

            curMats = nextMats
        }

        // Final level only needs LEFT -> RIGHT on targetRoom.
        val outerNodes = roomOuterNodes[targetId]
        val rightNode = outerNodes[Door.RIGHT.idx]

        val g = runDijkstra(
            srcNode = outerNodes[Door.LEFT.idx],
            recGrid = recGrids[targetId],
            curMats = curMats,
            extNeighbors = roomExtNeighbors[targetId],
            outerNodes = outerNodes,
            minTargetIdx = Door.RIGHT.idx,
            maxTargetIdx = Door.RIGHT.idx,
            dist = dist,
            heap = heap
        )

        return if (heap.isVisited(rightNode, g)) dist[rightNode] else INF
    }

    private fun computeMundaneDistances(roomList: List<RoomDef>, maxArea: Int): Array<LongArray> {
        val bfsDist = IntArray(maxArea)
        val queue = IntArray(maxArea)
        val dr = intArrayOf(-1, 1, 0, 0)
        val dc = intArrayOf(0, 0, -1, 1)

        return Array(roomList.size) { id ->
            val room = roomList[id]
            val h = room.height
            val w = room.width
            val grid = room.mundaneGrid
            val doorR = intArrayOf(0, h - 1, h / 2, h / 2)
            val doorC = intArrayOf(w / 2, w / 2, 0, w - 1)
            val mat = LongArray(16) { INF }

            for (d1 in 0 until 4) {
                mat[d1 * 4 + d1] = 0L
            }

            // Undirected grid BFS from d1 = 0, 1, 2 fills the symmetric 4x4 matrix.
            for (d1 in 0 until 3) {
                val sr = doorR[d1]
                val sc = doorC[d1]
                if (grid[sr][sc] == '#') continue

                bfsDist.fill(-1, 0, h * w)
                val startCell = sr * w + sc
                bfsDist[startCell] = 0
                var head = 0
                var tail = 0
                queue[tail++] = startCell

                while (head < tail) {
                    val cell = queue[head++]
                    val r = cell / w
                    val c = cell - r * w

                    val nextDist = bfsDist[cell] + 1
                    for (dir in 0 until 4) {
                        val nr = r + dr[dir]
                        val nc = c + dc[dir]
                        if (nr in 0 until h && nc in 0 until w && grid[nr][nc] != '#') {
                            val nCell = nr * w + nc
                            if (bfsDist[nCell] == -1) {
                                bfsDist[nCell] = nextDist
                                queue[tail++] = nCell
                            }
                        }
                    }
                }

                for (d2 in (d1 + 1) until 4) {
                    val d = bfsDist[doorR[d2] * w + doorC[d2]]
                    if (d != -1) {
                        val dLong = d.toLong()
                        mat[d1 * 4 + d2] = dLong
                        mat[d2 * 4 + d1] = dLong
                    }
                }
            }

            mat
        }
    }

    private fun outerDoorNodes(h: Int, w: Int): IntArray = intArrayOf(
        ((w / 2) shl 2) or Door.TOP.idx,
        (((h - 1) * w + w / 2) shl 2) or Door.BOTTOM.idx,
        (((h / 2) * w) shl 2) or Door.LEFT.idx,
        (((h / 2) * w + (w - 1)) shl 2) or Door.RIGHT.idx
    )

    private fun buildExtNeighbors(h: Int, w: Int): IntArray {
        val nNodes = h * w * 4
        val ext = IntArray(nNodes) { -1 }
        for (r in 0 until h) {
            for (c in 0 until w) {
                val base = (r * w + c) shl 2
                if (r > 0) ext[base or 0] = (((r - 1) * w + c) shl 2) or 1
                if (r + 1 < h) ext[base or 1] = (((r + 1) * w + c) shl 2) or 0
                if (c > 0) ext[base or 2] = ((r * w + (c - 1)) shl 2) or 3
                if (c + 1 < w) ext[base or 3] = ((r * w + (c + 1)) shl 2) or 2
            }
        }
        return ext
    }

    private fun runDijkstra(
        srcNode: Int,
        recGrid: IntArray,
        curMats: Array<LongArray>,
        extNeighbors: IntArray,
        outerNodes: IntArray,
        minTargetIdx: Int,
        maxTargetIdx: Int,
        dist: LongArray,
        heap: IndexedMinHeap
    ): Int {
        val g = heap.nextRun()
        heap.ensureNode(srcNode, g)
        dist[srcNode] = 0L
        heap.pushOrDecrease(srcNode, 0L)

        var remaining = maxTargetIdx - minTargetIdx + 1
        while (heap.size > 0) {
            val u = heap.popMinNode()
            val distU = dist[u]

            if (u != srcNode) {
                var isTarget = false
                for (idx in minTargetIdx..maxTargetIdx) {
                    if (u == outerNodes[idx]) {
                        isTarget = true
                        remaining--
                        break
                    }
                }
                if (isTarget) {
                    if (remaining == 0) break
                    continue
                }
            }

            val cell = u ushr 2
            val door = u and 3
            val subMat = curMats[recGrid[cell]]
            val rowOffset = door shl 2
            val cellBase = cell shl 2

            for (ndoor in 0 until 4) {
                if (ndoor == door) continue
                val weight = subMat[rowOffset or ndoor]
                if (weight >= INF) continue

                val exitNode = cellBase or ndoor
                val ext = extNeighbors[exitNode]
                if (ext >= 0) {
                    val nd = distU + weight + 1L
                    if (heap.ensureNode(ext, g) || nd < dist[ext]) {
                        dist[ext] = nd
                        heap.pushOrDecrease(ext, nd)
                    }
                } else {
                    for (idx in minTargetIdx..maxTargetIdx) {
                        if (exitNode == outerNodes[idx]) {
                            val nd = distU + weight
                            if (heap.ensureNode(exitNode, g) || nd < dist[exitNode]) {
                                dist[exitNode] = nd
                                heap.pushOrDecrease(exitNode, nd)
                            }
                            break
                        }
                    }
                }
            }
        }
        return g
    }

    internal fun parseRooms(input: String): Map<Char, RoomDef> {
        val result = mutableMapOf<Char, RoomDef>()
        var currentName: Char? = null
        val gridLines = ArrayList<String>()

        fun flushRoom() {
            val name = currentName ?: return
            if (gridLines.isEmpty()) return
            require(gridLines.size % 2 == 0) { "Room '$name' has odd line count: ${gridLines.size}" }
            val h = gridLines.size / 2
            val recGrid = Array(h) { r -> gridLines[r].toCharArray() }
            val munGrid = Array(h) { r -> gridLines[h + r].toCharArray() }
            result[name] = RoomDef(name, recGrid, munGrid)
            gridLines.clear()
        }

        for (rawLine in input.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("Room ")) {
                flushRoom()
                currentName = line.substringAfter("\"").substringBefore("\"")[0]
            } else {
                gridLines.add(line)
            }
        }
        flushRoom()

        return result
    }

    override fun solvePart2(input: String): String {
        return "Not implemented"
    }

    companion object {
        private const val INF = Long.MAX_VALUE / 4
    }
}
