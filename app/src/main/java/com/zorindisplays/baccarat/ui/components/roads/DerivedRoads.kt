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

private enum class DerColor { RED, BLUE }

private data class RoadCell<T>(
    val col: Int,
    val row: Int,
    val v: T
)

/**
 * Универсальная дорога: размещение как BigRoad (вниз, затем вправо, с anti-stick),
 * но для "значений" T (Winner или DerColor).
 */
private fun <T : Any> buildRoadCellsGeneric(
    values: List<T>,
    rows: Int,
    colCount: Int
): List<RoadCell<T>> {

    val grid = HashMap<Pair<Int, Int>, RoadCell<T>>()
    val timeline = ArrayList<RoadCell<T>>(values.size)

    fun get(col: Int, row: Int): RoadCell<T>? = grid[col to row]
    fun occupied(col: Int, row: Int): Boolean = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, RoadCell<T>>()
        val newTimeline = ArrayList<RoadCell<T>>(timeline.size)

        for (cell in grid.values) {
            val newCol = cell.col - 1
            if (newCol >= 0) {
                moved[newCol to cell.row] = cell.copy(col = newCol)
            }
        }
        for (cell in timeline) {
            val newCol = cell.col - 1
            if (newCol >= 0) newTimeline += cell.copy(col = newCol)
        }

        grid.clear()
        grid.putAll(moved)

        timeline.clear()
        timeline.addAll(newTimeline)
    }

    var curCol = 0
    var curRow = 0

    var headCol = 0     // колонка "головы" текущей серии
    var inTail = false  // если вошли в tail — до смены цвета считаем tail

    var last: T? = null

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
        val cell = RoadCell(curCol, curRow, v)
        grid[curCol to curRow] = cell
        timeline += cell
    }

    /**
     * Tail: всегда пытаемся вправо, но с твоими стратегиями drop/gap при коллизиях.
     */
    fun nextTailPos(currentCol: Int, currentRow: Int, v: T): Pair<Int, Int> {
        // ✅ спец-правило "drop вниз если downLeft другой цвет" (как вы уже починили)
        val down = currentRow + 1
        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)
            if (downLeft != null && downLeft.v != v) {
                return currentCol to down
            }
        }

        var c = currentCol + 1
        val r = currentRow

        while (true) {
            val occ = get(c, r)
            if (occ == null) return c to r

            if (occ.v == v) {
                // тот же "цвет": gap + попытка drop
                c += 1
                val d2 = r + 1
                if (d2 < rows && !occupied(c, d2)) return c to d2
                continue
            } else {
                // другой: drop сразу в этой же колонке столкновения
                val d2 = r + 1
                if (d2 < rows && !occupied(c, d2)) return c to d2
                c += 1
            }
        }
    }

    for (v in values) {
        if (last == null) {
            curCol = 0
            curRow = 0
            headCol = 0
            inTail = false
            place(v)
            last = v
            continue
        }

        if (v == last) {
            // продолжаем серию
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)

                // ✅ ОБЩЕЕ anti-stick (на любой строке):
                // если в целевой строке слева уже стоит тот же цвет — вниз нельзя, иначе "слипнется"
                val wouldStickSameColorOnLeft =
                    (downRow < rows) && (get(curCol - 1, downRow)?.v == v)

                if (canGoDownBasic && !wouldStickSameColorOnLeft) {
                    curRow = downRow
                    place(v)
                } else if (canGoDownBasic && wouldStickSameColorOnLeft) {
                    // сдвиг колонки вправо (НЕ tail)
                    val targetCol = curCol + 1
                    val targetRow = curRow

                    if (!occupied(targetCol, targetRow)) {
                        curCol = targetCol
                        place(v)
                    } else {
                        // fallback -> tail
                        inTail = true
                        val (nc, nr) = nextTailPos(curCol, curRow, v)
                        curCol = nc
                        curRow = nr
                        place(v)
                    }
                } else {
                    // вниз нельзя -> tail
                    inTail = true
                    val (nc, nr) = nextTailPos(curCol, curRow, v)
                    curCol = nc
                    curRow = nr
                    place(v)
                }
            } else {
                val (nc, nr) = nextTailPos(curCol, curRow, v)
                curCol = nc
                curRow = nr
                place(v)
            }
        } else {
            // смена серии: старт после головы
            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false

            while (occupied(curCol, curRow)) curCol += 1

            place(v)
            last = v
        }
    }

    // рисуем по колонкам/строкам
    return grid.values.sortedWith(compareBy<RoadCell<T>> { it.col }.thenBy { it.row })
}

/**
 * Собираем "таймлайн" BigRoad (позиции каждой нетай-раздачи) так же, как ты рисуешь BigRoad.
 * Важно: именно по этим позициям делаем сравнения для derived.
 */
private data class BigPos(val col: Int, val row: Int, val newColumn: Boolean)

private fun buildBigRoadTimelinePositions(
    results: List<GameResult>,
    rows: Int,
    colCount: Int
): List<BigPos> {

    // берём только BANKER/PLAYER, TIE пропускаем (как в статье: derived пропускают tie) :contentReference[oaicite:1]{index=1}
    val vals = results.mapNotNull { r ->
        when (r.winner) {
            Winner.BANKER, Winner.PLAYER -> r.winner
            Winner.TIE -> null
        }
    }

    // чтобы получить ещё и newColumn, повторяем размещение с фиксацией "перехода колонки"
    val grid = HashMap<Pair<Int, Int>, RoadCell<Winner>>()
    val timeline = ArrayList<RoadCell<Winner>>(vals.size)
    val pos = ArrayList<BigPos>(vals.size)

    fun get(col: Int, row: Int): RoadCell<Winner>? = grid[col to row]
    fun occupied(col: Int, row: Int): Boolean = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, RoadCell<Winner>>()
        val newTimeline = ArrayList<RoadCell<Winner>>(timeline.size)
        val newPos = ArrayList<BigPos>(pos.size)

        for (cell in grid.values) {
            val nc = cell.col - 1
            if (nc >= 0) moved[nc to cell.row] = cell.copy(col = nc)
        }
        for (cell in timeline) {
            val nc = cell.col - 1
            if (nc >= 0) newTimeline += cell.copy(col = nc)
        }
        for (p in pos) {
            val nc = p.col - 1
            if (nc >= 0) newPos += p.copy(col = nc)
        }

        grid.clear(); grid.putAll(moved)
        timeline.clear(); timeline.addAll(newTimeline)
        pos.clear(); pos.addAll(newPos)
    }

    var curCol = 0
    var curRow = 0
    var headCol = 0
    var inTail = false
    var last: Winner? = null

    fun ensureFits() {
        while (curCol >= colCount) {
            shiftLeftOne()
            curCol -= 1
            headCol -= 1
            if (curCol < 0) curCol = 0
            if (headCol < 0) headCol = 0
        }
    }

    fun place(w: Winner, newColumn: Boolean) {
        ensureFits()
        val cell = RoadCell(curCol, curRow, w)
        grid[curCol to curRow] = cell
        timeline += cell
        pos += BigPos(curCol, curRow, newColumn)
    }

    fun nextTailPos(currentCol: Int, currentRow: Int, w: Winner): Pair<Int, Int> {
        val down = currentRow + 1
        if (down < rows && !occupied(currentCol, down)) {
            val downLeft = get(currentCol - 1, down)
            if (downLeft != null && downLeft.v != w) return currentCol to down
        }

        var c = currentCol + 1
        val r = currentRow
        while (true) {
            val occ = get(c, r)
            if (occ == null) return c to r

            if (occ.v == w) {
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

    for (w in vals) {
        if (last == null) {
            curCol = 0; curRow = 0; headCol = 0; inTail = false
            place(w, newColumn = true) // первая "как новая колонка"
            last = w
            continue
        }

        if (w == last) {
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)
                val wouldStickSameColorOnLeft =
                    (downRow < rows) && (get(curCol - 1, downRow)?.v == w)

                if (canGoDownBasic && !wouldStickSameColorOnLeft) {
                    curRow = downRow
                    place(w, newColumn = false)
                } else if (canGoDownBasic && wouldStickSameColorOnLeft) {
                    val targetCol = curCol + 1
                    val targetRow = curRow
                    if (!occupied(targetCol, targetRow)) {
                        curCol = targetCol
                        place(w, newColumn = false)
                    } else {
                        inTail = true
                        val (nc, nr) = nextTailPos(curCol, curRow, w)
                        curCol = nc; curRow = nr
                        place(w, newColumn = false)
                    }
                } else {
                    inTail = true
                    val (nc, nr) = nextTailPos(curCol, curRow, w)
                    curCol = nc; curRow = nr
                    place(w, newColumn = false)
                }
            } else {
                val (nc, nr) = nextTailPos(curCol, curRow, w)
                curCol = nc; curRow = nr
                place(w, newColumn = false)
            }
        } else {
            // новая колонка (смена цвета)
            curCol = headCol + 1
            curRow = 0
            headCol = curCol
            inTail = false
            while (occupied(curCol, curRow)) curCol += 1
            place(w, newColumn = true)
            last = w
        }
    }

    return pos
}

private fun columnDepthAt(grid: Map<Pair<Int, Int>, Boolean>, col: Int): Int {
    var maxRow = -1
    for ((k, v) in grid) {
        if (!v) continue
        if (k.first == col) maxRow = maxOf(maxRow, k.second)
    }
    return maxRow + 1 // 0 если пусто
}

/**
 * Рассчёт derived цветов по BigRoad (n=1/2/3):
 * - если newColumn: сравниваем глубины col-1 и col-1-n
 * - если same column: сравниваем "пусто/не пусто" ячеек (col-n,row) и (col-n,row-1)
 *
 * Это соответствует описанию сравнения "оба пусты или оба не пусты" в статье. :contentReference[oaicite:2]{index=2}
 */
private fun buildDerivedColors(
    results: List<GameResult>,
    rows: Int,
    colCount: Int,
    n: Int
): List<DerColor> {

    val bigTimeline = buildBigRoadTimelinePositions(results, rows, colCount)

    // будем "проигрывать" заполнение BigRoad, чтобы видеть occupancy в момент сравнения
    val occ = HashMap<Pair<Int, Int>, Boolean>()
    fun isOcc(c: Int, r: Int): Boolean = occ[c to r] == true

    val out = ArrayList<DerColor>()

    for (i in bigTimeline.indices) {
        val p = bigTimeline[i]

        // сначала отмечаем текущую bigRoad ячейку занятой (activeCell уже существует)
        occ[p.col to p.row] = true

        // стартовые условия из статьи:
        // можно начинать, когда bigRoad достиг:
        // col == n+1 и row>=1  OR  col >= n+2 (0-based)
        val canStart =
            (p.col == n + 1 && p.row >= 1) || (p.col >= n + 2)

        if (!canStart) continue

        val isRed = if (p.newColumn) {
            val a = p.col - 1
            val b = p.col - 1 - n
            if (b < 0) {
                false // данных не хватает
            } else {
                val da = columnDepthAt(occ, a)
                val db = columnDepthAt(occ, b)
                da == db
            }
        } else {
            val cmpCol = p.col - n
            if (cmpCol < 0) {
                false
            } else {
                val left = isOcc(cmpCol, p.row)
                val up = if (p.row - 1 >= 0) isOcc(cmpCol, p.row - 1) else false
                left == up
            }
        }

        out += if (isRed) DerColor.RED else DerColor.BLUE
    }

    return out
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

    // красный/синий
    redColor: Color = BaccaratTheme.colors.bankerColor,
    blueColor: Color = BaccaratTheme.colors.playerColor
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    val width = colCount * cellSize
    val height = rows * cellSize
    val left = centerX - width / 2f
    val top = topY

    val derivedColors = remember(results, rows, colCount, n) {
        buildDerivedColors(
            results = results,
            rows = rows,
            colCount = colCount,
            n = n
        )
    }

    val cells = remember(derivedColors, rows, colCount) {
        buildRoadCellsGeneric(
            values = derivedColors,
            rows = rows,
            colCount = colCount
        )
    }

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

            fun sameAt(dx: Int, dy: Int): Boolean {
                val nCell = cellMap[(c.col + dx) to (c.row + dy)] ?: return false
                return nCell.v == c.v
            }

            val links = listOf(
                sameAt(0, -1),
                sameAt(1, 0),
                sameAt(0, 1),
                sameAt(-1, 0)
            )

            val color = when (c.v) {
                DerColor.RED -> redColor
                DerColor.BLUE -> blueColor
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

// Врапперы под твои 3 дороги
@Composable
fun BigEyeBoyRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 1,
    shape = DerivedRoadShape.BIG_EYE_BOY
)

@Composable
fun SmallRoadRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 2,
    shape = DerivedRoadShape.SMALL
)

@Composable
fun CockroachRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>
) = DerivedRoad(
    centerX = centerX,
    topY = topY,
    cellSize = cellSize,
    colCount = colCount,
    results = results,
    n = 3,
    shape = DerivedRoadShape.COCKROACH
)
