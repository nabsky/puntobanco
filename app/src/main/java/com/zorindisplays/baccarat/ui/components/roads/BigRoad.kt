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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.roundToInt

private data class BigCell(
    val col: Int,
    val row: Int,
    val winner: Winner,          // ✅ теперь может быть и TIE (для "первых ничьих")
    val isBankerPair: Boolean,
    val isPlayerPair: Boolean,
    val isNatural: Boolean,
    val tieCount: Int,
    val chainId: Int,            // ✅ серия; для tie-only можно ставить -1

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
    backgroundBrush: Brush? = BaccaratTheme.colors.roadBackgroundBrush,

    showNatural: Boolean = true,

    // ✅ показывать ли сетку
    showGrid: Boolean = false,
    gridColor: Color = BaccaratTheme.colors.gridLineColor
        .takeOrElse { BaccaratTheme.colors.screenBackground },
    gridStrokePx: Float = BaccaratTheme.colors.gridStrokePx,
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
            val topLeft = Offset(left, top)
            val rectSize = Size(width, height)

            drawPanelRect(
                topLeft = topLeft,
                size = rectSize,
                color = backgroundColor,
                brush = backgroundBrush
            )

            drawRect(
                color = Color.Black.copy(alpha = 0.035f),
                topLeft = Offset(left, top),
                size = Size(width, height),
                style = Stroke(width = 1f)
            )

            // верхний хайлайт 1px
            drawLine(
                color = Color.White.copy(alpha = 0.35f),
                start = Offset(left, top + 0.5f),
                end = Offset(left + width, top + 0.5f),
                strokeWidth = 1f
            )

            // нижняя тень 1px
            drawLine(
                color = Color.Black.copy(alpha = 0.08f),
                start = Offset(left, top + height - 0.5f),
                end = Offset(left + width, top + height - 0.5f),
                strokeWidth = 1f
            )

            // сетка
            if (showGrid) {
                for (c in 0..colCount) {
                    val x = left + c * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(x, top),
                        end = Offset(x, top + height),
                        strokeWidth = gridStrokePx
                    )
                }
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
                Winner.TIE -> BigRoadResult.TIE
            }

            fun sameChainAt(dx: Int, dy: Int): Boolean {
                val n = cellMap[(c.col + dx) to (c.row + dy)] ?: return false
                // ✅ tie-only никогда не линкуем
                if (c.winner == Winner.TIE || n.winner == Winner.TIE) return false
                return (n.winner == c.winner) && (n.chainId == c.chainId)
            }

            val links = if (c.winner == Winner.TIE) {
                listOf(false, false, false, false)
            } else {
                listOf(
                    sameChainAt(0, -1),
                    sameChainAt(1, 0),
                    sameChainAt(0, 1),
                    sameChainAt(-1, 0)
                )
            }

            // ✅ пары/натуральные показываем от последней ничьи, если tieCount > 0
            val showBankerPairBadge = if (c.tieCount > 0) c.tieBankerPair else c.isBankerPair
            val showPlayerPairBadge = if (c.tieCount > 0) c.tiePlayerPair else c.isPlayerPair
            val showNaturalBadge = if (c.tieCount > 0) c.tieNatural else c.isNatural

            BigRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(cellSize)),
                result = result,
                isBankerPair = showBankerPairBadge,
                isPlayerPair = showPlayerPairBadge,
                isNatural = showNaturalBadge,
                showNatural = showNatural,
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

    // флаги от последней ничьи (для pending и для записи в клетку)
    var pendingTieBankerPair = false
    var pendingTiePlayerPair = false
    var pendingTieNatural = false

    var chainId = 0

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

            tieBankerPair = if (pendingTie > 0) pendingTieBankerPair else false,
            tiePlayerPair = if (pendingTie > 0) pendingTiePlayerPair else false,
            tieNatural = if (pendingTie > 0) pendingTieNatural else false
        )

        pendingTie = 0
        grid[curCol to curRow] = cell
    }

    fun incTieOnCurrent(src: GameResult) {
        // обновляем "последнюю ничью"
        pendingTieBankerPair = src.pair.banker
        pendingTiePlayerPair = src.pair.player
        pendingTieNatural = src.natural

        // ✅ FIX: если это первые события (ещё нет BANKER/PLAYER),
        // рисуем tie-only ячейку в (0,0) без основного кольца
        if (lastNonTieWinner == null) {
            pendingTie += 1
            // держим позицию в (0,0), чтобы первый не-tie потом спокойно перезаписал эту клетку
            curCol = 0
            curRow = 0
            headCol = 0
            inTail = false

            grid[0 to 0] = BigCell(
                col = 0,
                row = 0,
                winner = Winner.TIE,
                isBankerPair = false,
                isPlayerPair = false,
                isNatural = false,
                tieCount = pendingTie,
                chainId = -1,
                tieBankerPair = src.pair.banker,
                tiePlayerPair = src.pair.player,
                tieNatural = src.natural
            )
            return
        }

        val existing = get(curCol, curRow)
        if (existing != null) {
            grid[curCol to curRow] = existing.copy(
                tieCount = existing.tieCount + 1,
                tieBankerPair = src.pair.banker,
                tiePlayerPair = src.pair.player,
                tieNatural = src.natural
            )
        } else {
            pendingTie += 1
        }
    }

    fun nextTailPos(currentCol: Int, currentRow: Int, winner: Winner): Pair<Int, Int> {
        val down = currentRow + 1

        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)
            val wouldStickSameColorOnLeft = (downLeft?.winner == winner)
            if (!wouldStickSameColorOnLeft) return currentCol to down
        }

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
            // ✅ первый не-tie: просто пишем в (0,0), он перезапишет tie-only ячейку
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