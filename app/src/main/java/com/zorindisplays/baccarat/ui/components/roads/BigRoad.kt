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
    val tieCount: Int,
    val chainId: Int,            // ✅ чтобы не линковать одинаковый цвет из разных серий

    // ✅ атрибуты ОТ ПОСЛЕДНЕЙ НИЧЬИ (если tieCount > 0)
    val tieBankerPair: Boolean = false,
    val tiePlayerPair: Boolean = false,
    val tieNatural: Boolean = false
)

@Composable
fun BigRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,
    rows: Int = 6,

    backgroundColor: Color = BaccaratTheme.colors.roadBackground,

    // ✅ NEW: показывать ли сетку
    showGrid: Boolean = false,
    // ✅ NEW: цвет сетки (по умолчанию = screenBackground)
    gridColor: Color = BaccaratTheme.colors.screenBackground,
    // ✅ NEW: толщина линий (в px, т.к. всё у тебя в px-координатах)
    gridStrokePx: Float = 1f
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
            // фон
            drawRect(
                color = backgroundColor,
                topLeft = Offset(left, top),
                size = Size(width, height)
            )

            // ✅ NEW: сетка
            if (showGrid) {
                // вертикальные линии (включая границы)
                for (c in 0..colCount) {
                    val x = left + c * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(x, top),
                        end = Offset(x, top + height),
                        strokeWidth = gridStrokePx
                    )
                }
                // горизонтальные линии (включая границы)
                for (r in 0..rows) {
                    val y = top + r * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(left, y),
                        end = Offset(left + width, y),
                        strokeWidth = gridStrokePx
                    )
                }
            }
        }

        cells.forEach { c ->
            val x = left + c.col * cellSize
            val y = top + c.row * cellSize

            val result = when (c.winner) {
                Winner.BANKER -> BigRoadResult.BANKER
                Winner.PLAYER -> BigRoadResult.PLAYER
                Winner.TIE -> BigRoadResult.TIE // не должно случиться
            }

            fun sameChainAt(dx: Int, dy: Int): Boolean {
                val n = cellMap[(c.col + dx) to (c.row + dy)] ?: return false
                return (n.winner == c.winner) && (n.chainId == c.chainId) // ✅ ключевая правка
            }

            val links = listOf(
                sameChainAt(0, -1),
                sameChainAt(1, 0),
                sameChainAt(0, 1),
                sameChainAt(-1, 0)
            )

            // ✅ пары/натуральные показываем от последней ничьи, если tieCount > 0
            val showBankerPair = if (c.tieCount > 0) c.tieBankerPair else c.isBankerPair
            val showPlayerPair = if (c.tieCount > 0) c.tiePlayerPair else c.isPlayerPair
            val showNatural = if (c.tieCount > 0) c.tieNatural else c.isNatural

            BigRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(cellSize)),
                result = result,
                isBankerPair = showBankerPair,
                isPlayerPair = showPlayerPair,
                isNatural = showNatural,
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

    var headCol = 0
    var inTail = false

    var lastNonTieWinner: Winner? = null

    var pendingTie = 0

    // ✅ флаги от последней ничьи (для pending и для записи в клетку)
    var pendingTieBankerPair = false
    var pendingTiePlayerPair = false
    var pendingTieNatural = false

    var chainId = 0 // ✅ серия/цепочка: растёт при смене победителя (не tie)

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
            tieCount = pendingTie,
            chainId = chainId,

            // ✅ если перед этой клеткой были ничьи — берём флаги последней ничьи
            tieBankerPair = if (pendingTie > 0) pendingTieBankerPair else false,
            tiePlayerPair = if (pendingTie > 0) pendingTiePlayerPair else false,
            tieNatural = if (pendingTie > 0) pendingTieNatural else false
        )

        pendingTie = 0
        grid[curCol to curRow] = cell
    }

    fun incTieOnCurrent(src: GameResult) {
        // ✅ обновляем "последнюю ничью"
        pendingTieBankerPair = src.pair.banker
        pendingTiePlayerPair = src.pair.player
        pendingTieNatural = src.natural

        if (lastNonTieWinner == null) {
            pendingTie += 1
            return
        }

        val existing = get(curCol, curRow)
        if (existing != null) {
            grid[curCol to curRow] = existing.copy(
                tieCount = existing.tieCount + 1,
                // ✅ оверлей от последней ничьи
                tieBankerPair = src.pair.banker,
                tiePlayerPair = src.pair.player,
                tieNatural = src.natural
            )
        } else {
            pendingTie += 1
        }
    }

    /**
     * ✅ Tail:
     * 1) если можно упасть ВНИЗ (и не "слипнется" с таким же цветом слева в целевой клетке) — падаем вниз.
     * 2) иначе — обычное движение вправо с коллизиями.
     */
    fun nextTailPos(currentCol: Int, currentRow: Int, winner: Winner): Pair<Int, Int> {
        val down = currentRow + 1

        // ✅ 1) приоритетный drop вниз
        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)
            val wouldStickSameColorOnLeft = (downLeft?.winner == winner)
            if (!wouldStickSameColorOnLeft) {
                return currentCol to down
            }
        }

        // ✅ 2) вправо с коллизиями (твоя логика)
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
            incTieOnCurrent(gr)
            continue
        }

        val w = gr.winner

        if (lastNonTieWinner == null) {
            curCol = 0
            curRow = 0
            headCol = 0
            inTail = false
            chainId = 0
            placeCell(w, gr)
            lastNonTieWinner = w
            continue
        }

        if (w == lastNonTieWinner) {
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)

                val wouldStickSameColorOnLeft =
                    (downRow < rows) && (get(curCol - 1, downRow)?.winner == w)

                if (canGoDownBasic && !wouldStickSameColorOnLeft) {
                    curRow = downRow
                    placeCell(w, gr)
                } else if (canGoDownBasic && wouldStickSameColorOnLeft) {
                    val targetCol = curCol + 1
                    val targetRow = curRow

                    if (!occupied(targetCol, targetRow)) {
                        curCol = targetCol
                        placeCell(w, gr)
                    } else {
                        inTail = true
                        val (nc, nr) = nextTailPos(curCol, curRow, w)
                        curCol = nc
                        curRow = nr
                        placeCell(w, gr)
                    }
                } else {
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
            // ✅ смена серии => новая chainId
            chainId += 1

            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false

            while (occupied(curCol, curRow)) curCol += 1

            placeCell(w, gr)
            lastNonTieWinner = w
        }
    }

    return grid.values.sortedWith(compareBy<BigCell> { it.col }.thenBy { it.row })
}