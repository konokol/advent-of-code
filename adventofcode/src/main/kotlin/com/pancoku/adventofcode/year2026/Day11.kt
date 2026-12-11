package com.pancoku.adventofcode.year2026

import com.google.auto.service.AutoService
import com.pancoku.adventofcode.solver.AOC
import com.pancoku.adventofcode.solver.AbsDaySolver
import com.pancoku.adventofcode.solver.DaySolver

/**
 * Copyright ©2026 [Pancoku]. All rights reserved.
 * Day11
 * <p>
 * @author lijun
 * @since 2026-12-11
 * @version 1.0
 * 
 */
@AutoService(DaySolver::class)
@AOC(year = 2026, day = 11)
class Day11 : AbsDaySolver() {

    sealed interface Op {
        data class Add(val x: Long) : Op
        data class SubFrom(val x: Long) : Op
    }

    sealed interface Cond {
        object None : Cond
        data class Less(val y: Long) : Cond
        data class Greater(val y: Long) : Cond
    }

    data class Instruction(val op: Op, val cond: Cond = Cond.None)

    data class Interval(val first: Long, val last: Long)

    override fun solvePart1(input: String): String {
        val instructions = input.lines()
            .mapNotNull { parseInstruction(it) }
        val finalAcc = executeProgram(instructions, initialAcc = 2026L)
        return finalAcc.toString()
    }

    internal fun parseInstruction(line: String): Instruction? {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return null

        val parts = trimmed.split(" if ")
        val opPart = parts[0].trim()
        val condPart = if (parts.size > 1) parts[1].trim() else null

        val op = when {
            opPart.startsWith("acc = acc + ") -> {
                val x = opPart.substringAfter("acc = acc + ").trim().toLong()
                Op.Add(x)
            }
            opPart.startsWith("acc = ") && opPart.contains(" - acc") -> {
                val x = opPart.substringAfter("acc = ").substringBefore(" - acc").trim().toLong()
                Op.SubFrom(x)
            }
            else -> error("Unknown instruction: $opPart")
        }

        val cond = when {
            condPart == null -> Cond.None
            condPart.startsWith("acc < ") -> {
                val y = condPart.substringAfter("acc < ").trim().toLong()
                Cond.Less(y)
            }
            condPart.startsWith("acc > ") -> {
                val y = condPart.substringAfter("acc > ").trim().toLong()
                Cond.Greater(y)
            }
            else -> error("Unknown condition: $condPart")
        }

        return Instruction(op, cond)
    }

    internal fun executeProgram(instructions: List<Instruction>, initialAcc: Long = 2026L): Long {
        var acc = initialAcc
        for (inst in instructions) {
            val runInst = when (val c = inst.cond) {
                is Cond.None -> true
                is Cond.Less -> acc < c.y
                is Cond.Greater -> acc > c.y
            }

            if (runInst) {
                acc = when (val o = inst.op) {
                    is Op.Add -> acc + o.x
                    is Op.SubFrom -> o.x - acc
                }
            }
        }
        return acc
    }

    override fun solvePart2(input: String): String {
        val instructions = input.lines()
            .mapNotNull { parseInstruction(it) }
        val count = countLocationIDs(instructions, targetItem = 2026L)
        return count.toString()
    }

    internal fun countLocationIDs(instructions: List<Instruction>, targetItem: Long = 2026L): Long {
        var outputs = listOf(Interval(targetItem, targetItem))

        for (instruction in instructions.asReversed()) {
            val executedInputs = invert(outputs, instruction.op)
            outputs = when (val condition = instruction.cond) {
                Cond.None -> executedInputs
                else -> {
                    val executed = executedInputs.mapNotNull { clip(it, condition, expected = true) }
                    val skipped = outputs.mapNotNull { clip(it, condition, expected = false) }
                    mergeSorted(executed, skipped)
                }
            }
        }

        return outputs.sumOf { it.last - it.first + 1L }
    }

    private fun invert(outputs: List<Interval>, op: Op): List<Interval> = when (op) {
        is Op.Add -> outputs.map { Interval(it.first - op.x, it.last - op.x) }
        is Op.SubFrom -> outputs.asReversed().map {
            Interval(op.x - it.last, op.x - it.first)
        }
    }

    private fun clip(interval: Interval, condition: Cond, expected: Boolean): Interval? {
        val clipped = when (condition) {
            Cond.None -> interval
            is Cond.Less -> if (expected) {
                if (condition.y == Long.MIN_VALUE) return null
                Interval(interval.first, minOf(interval.last, condition.y - 1L))
            } else {
                Interval(maxOf(interval.first, condition.y), interval.last)
            }
            is Cond.Greater -> if (expected) {
                if (condition.y == Long.MAX_VALUE) return null
                Interval(maxOf(interval.first, condition.y + 1L), interval.last)
            } else {
                Interval(interval.first, minOf(interval.last, condition.y))
            }
        }
        return clipped.takeIf { it.first <= it.last }
    }

    private fun mergeSorted(first: List<Interval>, second: List<Interval>): List<Interval> {
        val merged = ArrayList<Interval>(first.size + second.size)
        var firstIndex = 0
        var secondIndex = 0

        while (firstIndex < first.size || secondIndex < second.size) {
            val next = if (
                secondIndex >= second.size ||
                firstIndex < first.size && first[firstIndex].first <= second[secondIndex].first
            ) {
                first[firstIndex++]
            } else {
                second[secondIndex++]
            }

            val previous = merged.lastOrNull()
            if (previous != null && (
                    next.first <= previous.last ||
                    next.first - 1L == previous.last
                )
            ) {
                merged[merged.lastIndex] = Interval(previous.first, maxOf(previous.last, next.last))
            } else {
                merged.add(next)
            }
        }

        return merged
    }
}
