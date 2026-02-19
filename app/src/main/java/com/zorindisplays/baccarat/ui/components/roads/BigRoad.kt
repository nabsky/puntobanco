package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.roundToInt

private data class BigCell(
    val col: Int,
    val row: Int,
    val winner: Winner,          // BANKER/PLAYER (TIE сюда не кладём)
    val isBankerPair: Boolean,
    val isPlayerPair: Boolean,
    val isNatural: Boolean,
    val tieCount: Int
)

@Composable
fun BigRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,

    results: List<GameResult>,

    rows: Int = 6,
    backgroundColor: Color = BaccaratTheme.colors.roadBackground
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    val width = colCount * cellSize
    val height = rows * cellSize
    val left = centerX - width / 2f
    val top = topY

    val cells = remember(results, rows, colCount) {
        buildBigRoadCells(
            results = results,
            rows = rows,
            colCount = colCount
        )
    }

    // Для links нужно знать соседей
    val cellMap = remember(cells) {
        cells.associateBy { it.col to it.row }
    }

    Box(Modifier.fillMaxSize()) {
        // фон
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = backgroundColor,
                topLeft = Offset(left, top),
                size = Size(width, height)
            )
        }

        // элементы
        cells.forEach { c ->
            val x = left + c.col * cellSize
            val y = top + c.row * cellSize

            val result = when (c.winner) {
                Winner.BANKER -> BigRoadResult.BANKER
                Winner.PLAYER -> BigRoadResult.PLAYER
                Winner.TIE -> BigRoadResult.TIE // не должно случиться
            }

            fun sameAt(dx: Int, dy: Int): Boolean {
                val n = cellMap[(c.col + dx) to (c.row + dy)] ?: return false
                return n.winner == c.winner
            }

            // links = [top, right, bottom, left]
            val links = listOf(
                sameAt(0, -1),
                sameAt(1, 0),
                sameAt(0, 1),
                sameAt(-1, 0)
            )

            BigRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(cellSize)),
                result = result,
                isBankerPair = c.isBankerPair,
                isPlayerPair = c.isPlayerPair,
                isNatural = c.isNatural,
                tieCount = c.tieCount,
                links = links
            )
        }
    }
}

private fun buildBigRoadCells(
    results: List<GameResult>,
    rows: Int,
    colCount: Int
): List<BigCell> {

    val grid = HashMap<Pair<Int, Int>, BigCell>()
    fun occupied(col: Int, row: Int) = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, BigCell>()
        for (cell in grid.values) {
            val newCol = cell.col - 1
            if (newCol >= 0) {
                moved[newCol to cell.row] = cell.copy(col = newCol)
            }
        }
        grid.clear()
        grid.putAll(moved)
    }

    var curCol = 0
    var curRow = 0

    var headCol = 0          // ✅ колонка "головы" текущей серии
    var inTail = false       // ✅ начали хвост? тогда пока серия не сменится — всегда вправо

    var lastNonTieWinner: Winner? = null
    var pendingTie = 0

    fun ensureFits() {
        while (curCol >= colCount) {
            shiftLeftOne()
            curCol -= 1
            headCol -= 1
            if (curCol < 0) curCol = 0
            if (headCol < 0) headCol = 0
        }
    }

    fun placeCell(winner: Winner, src: GameResult) {
        ensureFits()

        val cell = BigCell(
            col = curCol,
            row = curRow,
            winner = winner,
            isBankerPair = src.pair.banker,
            isPlayerPair = src.pair.player,
            isNatural = src.natural,
            tieCount = pendingTie
        )
        pendingTie = 0
        grid[curCol to curRow] = cell
    }

    fun incTieOnCurrent() {
        if (lastNonTieWinner == null) {
            pendingTie += 1
            return
        }
        val key = curCol to curRow
        val existing = grid[key]
        if (existing != null) {
            grid[key] = existing.copy(tieCount = existing.tieCount + 1)
        } else {
            pendingTie += 1
        }
    }

    for (r in results) {
        if (r.winner == Winner.TIE) {
            incTieOnCurrent()
            continue
        }

        val w = r.winner

        if (lastNonTieWinner == null) {
            // первая нетай-рука всегда (0,0)
            curCol = 0
            curRow = 0
            headCol = 0
            inTail = false
            placeCell(w, r)
            lastNonTieWinner = w
            continue
        }

        if (w == lastNonTieWinner) {
            // продолжаем серию
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDown = (downRow < rows) && !occupied(curCol, downRow)

                if (canGoDown) {
                    curRow = downRow
                } else {
                    curCol += 1
                    inTail = true // ✅ с этого момента до смены серии только вправо
                }
            } else {
                curCol += 1
            }

            placeCell(w, r)

        } else {
            // ✅ смена серии: старт НЕ после хвоста, а после головы
            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false

            placeCell(w, r)
            lastNonTieWinner = w
        }
    }

    return grid.values.sortedWith(compareBy<BigCell> { it.col }.thenBy { it.row })
}
