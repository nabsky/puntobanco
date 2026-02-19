package com.zorindisplays.baccarat.ui.components.roads

import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner

// RED/BLUE — это "bankerColor/playerColor" в твоей теме
enum class DerivedColor { RED, BLUE }

data class DerivedTriple(
    val bigEyeBoy: DerivedColor?,
    val smallRoad: DerivedColor?,
    val cockroach: DerivedColor?
)

/**
 * ЛОГИЧЕСКИЙ BigRoad:
 * - колонки = серии BANKER/PLAYER
 * - row = индекс в серии (может быть сколько угодно)
 * - TIE не влияет (просто пропускаем)
 */
private data class LogicalPos(
    val col: Int,
    val row: Int,
    val newColumn: Boolean
)

private fun buildLogicalTimeline(results: List<GameResult>): List<LogicalPos> {
    var col = -1
    var row = -1
    var last: Winner? = null

    val out = ArrayList<LogicalPos>()

    for (r in results) {
        val w = r.winner
        if (w == Winner.TIE) continue

        if (last == null) {
            col = 0
            row = 0
            out += LogicalPos(col, row, newColumn = true)
            last = w
            continue
        }

        if (w == last) {
            row += 1
            out += LogicalPos(col, row, newColumn = false)
        } else {
            col += 1
            row = 0
            out += LogicalPos(col, row, newColumn = true)
            last = w
        }
    }

    return out
}

/**
 * Derived (n = 1/2/3) по статье:
 * - если newColumn:
 *      сравниваем "глубины" колонок (col-1) и (col-1-n)  => равны? RED : BLUE
 * - если sameColumn:
 *      сравниваем занятость (col-n,row) и (col-n,row-1)  => одинаково? RED : BLUE
 *
 * ВАЖНО: занятость берётся из ЛОГИЧЕСКОГО BigRoad (бесконечные вниз колонки),
 * а не из твоей 6-строчной отрисовки.
 */
fun buildDerivedColorsLogical(
    results: List<GameResult>,
    n: Int
): List<DerivedColor> {
    val timeline = buildLogicalTimeline(results)
    if (timeline.isEmpty()) return emptyList()

    // lengths[col] = текущая длина колонки (в логике), обновляем по мере прохода
    val lengths = ArrayList<Int>() // растёт по мере появления новых колонок

    fun ensureCol(c: Int) {
        while (lengths.size <= c) lengths.add(0)
    }

    fun isOcc(col: Int, row: Int): Boolean {
        if (col < 0 || row < 0) return false
        if (col >= lengths.size) return false
        return lengths[col] > row
    }

    val out = ArrayList<DerivedColor>()

    for (p in timeline) {
        ensureCol(p.col)

        // обновили логическую структуру BigRoad
        if (p.newColumn) lengths[p.col] = 1
        else lengths[p.col] = lengths[p.col] + 1

        // стартовые условия (0-based) из статьи:
        // (col == n+1 && row >= 1) || (col >= n+2)
        val canStart =
            (p.col == n + 1 && p.row >= 1) || (p.col >= n + 2)

        if (!canStart) continue

        val red = if (p.newColumn) {
            val a = p.col - 1
            val b = p.col - 1 - n
            if (b < 0) false else lengths[a] == lengths[b]
        } else {
            val cmpCol = p.col - n
            if (cmpCol < 0) false else {
                val left = isOcc(cmpCol, p.row)
                val up = isOcc(cmpCol, p.row - 1)
                left == up
            }
        }

        out += if (red) DerivedColor.RED else DerivedColor.BLUE
    }

    return out
}

/**
 * Prediction: добавляем виртуально следующую руку (B или P) и берём последний derived цвет.
 */
fun predictDerivedColorLogical(
    results: List<GameResult>,
    nextWinner: Winner,
    n: Int
): DerivedColor? {
    val extended = results + GameResult(handNumber = results.size + 1, winner = nextWinner)
    return buildDerivedColorsLogical(extended, n).lastOrNull()
}

fun predictAllLogical(results: List<GameResult>, nextWinner: Winner): DerivedTriple {
    return DerivedTriple(
        bigEyeBoy = predictDerivedColorLogical(results, nextWinner, n = 1),
        smallRoad = predictDerivedColorLogical(results, nextWinner, n = 2),
        cockroach = predictDerivedColorLogical(results, nextWinner, n = 3)
    )
}
