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
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.roundToInt

private data class RoadCell<T>(
    val col: Int,
    val row: Int,
    val v: T,
    val chainId: Int // ✅ чтобы не линковать одинаковый цвет из разных цепочек
)

/**
 * Раскладка как BigRoad (UI-шная 6-строчная): вниз/вправо/anti-stick/tail.
 * Для derived мы раскладываем "цвета" (RED/BLUE) ровно так же.
 */
private fun <T : Any> buildRoadCellsGeneric(
    values: List<T>,
    rows: Int,
    colCount: Int
): List<RoadCell<T>> {

    val grid = HashMap<Pair<Int, Int>, RoadCell<T>>()

    fun get(col: Int, row: Int): RoadCell<T>? = grid[col to row]
    fun occupied(col: Int, row: Int): Boolean = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, RoadCell<T>>()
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
    var last: T? = null

    var chainId = 0 // ✅ растёт когда меняется v (цвет derived)

    fun ensureFits() {
        while (curCol >= colCount) {
            shiftLeftOne()
            curCol -= 1
            headCol -= 1
            if (curCol < 0) curCol = 0
            if (headCol < 0) headCol = 0
        }
    }

    fun place(v: T) {
        ensureFits()
        grid[curCol to curRow] = RoadCell(curCol, curRow, v, chainId)
    }

    fun nextTailPos(currentCol: Int, currentRow: Int, v: T): Pair<Int, Int> {
        // drop вниз если downLeft другой цвет
        val down = currentRow + 1
        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)
            if (downLeft != null && downLeft.v != v) return currentCol to down
        }

        var c = currentCol + 1
        val r = currentRow

        while (true) {
            val occ = get(c, r)
            if (occ == null) return c to r

            if (occ.v == v) {
                c += 1
                val d2 = r + 1
                if (d2 < rows && !occupied(c, d2)) return c to d2
                continue
            } else {
                val d2 = r + 1
                if (d2 < rows && !occupied(c, d2)) return c to d2
                c += 1
            }
        }
    }

    for (v in values) {
        if (last == null) {
            curCol = 0; curRow = 0; headCol = 0; inTail = false
            chainId = 0
            place(v)
            last = v
            continue
        }

        if (v == last) {
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)

                // anti-stick: перед "вниз" смотрим слева в целевой строке
                val wouldStickSameColorOnLeft =
                    (downRow < rows) && (get(curCol - 1, downRow)?.v == v)

                if (canGoDownBasic && !wouldStickSameColorOnLeft) {
                    curRow = downRow
                } else if (canGoDownBasic && wouldStickSameColorOnLeft) {
                    val targetCol = curCol + 1
                    if (!occupied(targetCol, curRow)) {
                        curCol = targetCol
                    } else {
                        inTail = true
                        val (nc, nr) = nextTailPos(curCol, curRow, v)
                        curCol = nc; curRow = nr
                    }
                } else {
                    inTail = true
                    val (nc, nr) = nextTailPos(curCol, curRow, v)
                    curCol = nc; curRow = nr
                }
            } else {
                val (nc, nr) = nextTailPos(curCol, curRow, v)
                curCol = nc; curRow = nr
            }

            place(v)
        } else {
            // ✅ новая цепочка цвета
            chainId += 1

            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false

            while (occupied(curCol, curRow)) curCol += 1

            place(v)
            last = v
        }
    }

    return grid.values.sortedWith(compareBy<RoadCell<T>> { it.col }.thenBy { it.row })
}

@Composable
fun DerivedRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,

    n: Int, // 1=BigEyeBoy, 2=SmallRoad, 3=Cockroach
    shape: DerivedRoadShape,

    rows: Int = 6,
    backgroundColor: Color = BaccaratTheme.colors.roadBackground,
    backgroundBrush: Brush? = BaccaratTheme.colors.roadBackgroundBrush,
    redColor: Color = BaccaratTheme.colors.bankerColor,
    blueColor: Color = BaccaratTheme.colors.playerColor,

    // ✅ NEW: сетка, но объединённая 2x2 (каждая линия через 2 клетки)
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

    // ✅ derived считаем из ЛОГИЧЕСКОГО big road
    val derivedColors = remember(results, n) {
        buildDerivedColorsLogical(results, n)
    }

    // UI-раскладка derived (6 строк)
    val cells = remember(derivedColors, rows, colCount) {
        buildRoadCellsGeneric(derivedColors, rows, colCount)
    }

    val cellMap = remember(cells) {
        cells.associateBy { it.col to it.row }
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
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

            // ✅ NEW: сетка 2x2 (линии через 2 клетки)
            if (showGrid) {
                val step = 2

                // вертикальные линии (включая границы 0 и colCount)
                var c = 0
                while (c <= colCount) {
                    val x = left + c * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(x, top),
                        end = Offset(x, top + height),
                        strokeWidth = gridStrokePx
                    )
                    c += step
                }
                // гарантируем правую границу если colCount не кратно 2
                if (colCount % step != 0) {
                    val x = left + colCount * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(x, top),
                        end = Offset(x, top + height),
                        strokeWidth = gridStrokePx
                    )
                }

                // горизонтальные линии (включая границы 0 и rows)
                var r = 0
                while (r <= rows) {
                    val y = top + r * cellSize
                    drawLine(
                        color = gridColor,
                        start = Offset(left, y),
                        end = Offset(left + width, y),
                        strokeWidth = gridStrokePx
                    )
                    r += step
                }
                // гарантируем нижнюю границу если rows не кратно 2
                if (rows % step != 0) {
                    val y = top + rows * cellSize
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

            fun sameChainAt(dx: Int, dy: Int): Boolean {
                val nCell = cellMap[(c.col + dx) to (c.row + dy)] ?: return false
                return (nCell.v == c.v) && (nCell.chainId == c.chainId)
            }

            val links = listOf(
                sameChainAt(0, -1),
                sameChainAt(1, 0),
                sameChainAt(0, 1),
                sameChainAt(-1, 0)
            )

            val color = when (c.v) {
                DerivedColor.RED -> redColor
                DerivedColor.BLUE -> blueColor
            }

            DerivedRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(cellSize)),
                color = color,
                shape = shape,
                links = links,
                cellColor = backgroundColor
            )
        }
    }
}

@Composable
fun BigEyeBoyRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,
    showGrid: Boolean
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 1,
    showGrid = showGrid,
    shape = DerivedRoadShape.BIG_EYE_BOY
)

@Composable
fun SmallRoadRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,
    showGrid: Boolean
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 2,
    showGrid = showGrid,
    shape = DerivedRoadShape.SMALL
)

@Composable
fun CockroachRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,
    showGrid: Boolean
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 3,
    showGrid = showGrid,
    shape = DerivedRoadShape.COCKROACH
)