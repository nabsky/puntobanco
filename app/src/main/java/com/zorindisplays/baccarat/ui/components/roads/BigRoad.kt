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

    val cellMap = remember(cells) {
        cells.associateBy { it.col to it.row }
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = backgroundColor,
                topLeft = Offset(left, top),
                size = Size(width, height)
            )
        }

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

    fun get(col: Int, row: Int): BigCell? = grid[col to row]
    fun occupied(col: Int, row: Int) = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, BigCell>()
        for (cell in grid.values) {
            val newCol = cell.col - 1
            if (newCol >= 0) moved[newCol to cell.row] = cell.copy(col = newCol)
        }
        grid.clear()
        grid.putAll(moved)
    }

    var curCol = 0
    var curRow = 0

    var headCol = 0          // колонка "головы" текущей серии
    var inTail = false       // начали хвост? тогда до смены цвета считаем tail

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
        val existing = get(curCol, curRow)
        if (existing != null) {
            grid[curCol to curRow] = existing.copy(tieCount = existing.tieCount + 1)
        } else {
            pendingTie += 1
        }
    }

    fun nextTailPos(currentCol: Int, currentRow: Int, winner: Winner): Pair<Int, Int> {
        val down = currentRow + 1

        // ✅ Ранний "drop вниз" (как в кейсе B-dragon vs P-dragon)
        // но с исключением: если справа уже хвост того же цвета — НЕ падаем, иначе "слипнемся"
        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)

            val rightSameColor = get(currentCol + 1, currentRow)?.winner == winner

            if (downLeft != null && downLeft.winner != winner && !rightSameColor) {
                return currentCol to down
            }
        }

        // дальше — текущая логика вправо с коллизиями
        var c = currentCol + 1
        val r = currentRow

        while (true) {
            val occ = get(c, r)
            if (occ == null) return c to r

            if (occ.winner == winner) {
                c += 1
                val down2 = r + 1
                if (down2 < rows && !occupied(c, down2)) return c to down2
                continue
            } else {
                val down2 = r + 1
                if (down2 < rows && !occupied(c, down2)) return c to down2
                c += 1
            }
        }
    }


    for (gr in results) {
        if (gr.winner == Winner.TIE) {
            incTieOnCurrent()
            continue
        }

        val w = gr.winner

        if (lastNonTieWinner == null) {
            // первая нетай-рука всегда (0,0)
            curCol = 0
            curRow = 0
            headCol = 0
            inTail = false
            placeCell(w, gr)
            lastNonTieWinner = w
            continue
        }

        if (w == lastNonTieWinner) {
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)

                // ✅ ОБЩЕЕ ПРАВИЛО:
                // если в целевой строке слева уже стоит тот же цвет -> вниз нельзя, иначе "слипнется"
                val wouldStickSameColorOnLeft =
                    (downRow < rows) && (get(curCol - 1, downRow)?.winner == w)

                if (canGoDownBasic && !wouldStickSameColorOnLeft) {
                    curRow = downRow
                    placeCell(w, gr)
                } else if (canGoDownBasic && wouldStickSameColorOnLeft) {
                    // ✅ сдвигаем колонку серии вправо (НЕ tail)
                    val targetCol = curCol + 1
                    val targetRow = curRow

                    if (!occupied(targetCol, targetRow)) {
                        curCol = targetCol
                        placeCell(w, gr)
                    } else {
                        // fallback: если занято — уже tail позиционирование
                        inTail = true
                        val (nc, nr) = nextTailPos(curCol, curRow, w)
                        curCol = nc
                        curRow = nr
                        placeCell(w, gr)
                    }
                } else {
                    // вниз нельзя (упёрлись/занято) => tail
                    inTail = true
                    val (nc, nr) = nextTailPos(curCol, curRow, w)
                    curCol = nc
                    curRow = nr
                    placeCell(w, gr)
                }
            } else {
                val (nc, nr) = nextTailPos(curCol, curRow, w)
                curCol = nc
                curRow = nr
                placeCell(w, gr)
            }
        } else {
            // смена серии: старт НЕ после хвоста, а после головы
            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false

            // ⚠️ на всякий случай: если (headCol+1,0) занято (редко, но возможно при сдвигах),
            // то двигаем вправо пока не найдём свободную стартовую клетку.
            while (occupied(curCol, curRow)) {
                curCol += 1
            }

            placeCell(w, gr)
            lastNonTieWinner = w
        }
    }

    return grid.values.sortedWith(compareBy<BigCell> { it.col }.thenBy { it.row })
}
