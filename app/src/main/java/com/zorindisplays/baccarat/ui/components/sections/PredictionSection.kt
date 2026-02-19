package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.components.roads.DerivedRoadShape
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min
import kotlin.math.roundToInt

private enum class DerColor { RED, BLUE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun PredictionSection(
    startX: Float = 916f,
    startY: Float = 461f,
    width: Float = 274f,
    height: Float = 619f,

    // входные данные
    results: List<GameResult> = emptyList(),

    // квадраты сверху
    squareSize: Float = 90f,
    leftSquareTopLeft: Offset = Offset(35f, 11f),
    rightSquareTopLeft: Offset = Offset(149f, 11f),
    circleRadius: Float = 36f,

    // ленты
    ribbonSize: Size = Size(66f, 506f),
    leftRibbonTopLeft: Offset = Offset(47f, 101f),
    rightRibbonTopLeft: Offset = Offset(161f, 101f),
    ribbonNotchHeight: Float = 28f,

    // ✅ квадраты предсказаний на ленте
    predictionSquareSize: Float = 90f,

    // где находятся derived-дороги (абсолютные topY из MainScreen) + их высота (rows*cellSize)
    derivedTopYs: List<Float> = listOf(562f, 712f, 862f),
    derivedCellSizePx: Float = 23f,
    derivedRows: Int = 6,

    bankerColor: Color = BaccaratTheme.colors.bankerColor, // RED
    playerColor: Color = BaccaratTheme.colors.playerColor, // BLUE
    circleColor: Color = BaccaratTheme.colors.roadBackground,
    roadBackground: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),
    centerTextYOffset: Float = 2f
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    val tm = rememberTextMeasurer()

    // ---- считаем предсказания (B / P) для 3 derived дорог
    val predictions = remember(results, derivedRows) {
        val forBanker = predictAll(results, Winner.BANKER, rows = derivedRows)
        val forPlayer = predictAll(results, Winner.PLAYER, rows = derivedRows)
        forBanker to forPlayer
    }

    Canvas(
        modifier = Modifier
            .offset { IntOffset(startX.roundToInt(), startY.roundToInt()) }
            .requiredSize(pxToDp(width), pxToDp(height))
    ) {

        fun drawSquareWithCircleAndLetter(
            topLeft: Offset,
            squareColor: Color,
            letter: String,
            letterColor: Color
        ) {
            drawRect(
                color = squareColor,
                topLeft = topLeft,
                size = Size(squareSize, squareSize)
            )

            val c = Offset(
                x = topLeft.x + squareSize / 2f,
                y = topLeft.y + squareSize / 2f
            )

            drawCircle(
                color = circleColor,
                radius = circleRadius,
                center = c
            )

            val layout = tm.measure(
                text = letter,
                style = centerTextStyle.copy(color = letterColor)
            )

            val x = c.x - layout.size.width / 2f

            val ascent = layout.firstBaseline
            val descent = layout.size.height - layout.firstBaseline
            val baselineY = c.y + (ascent - descent) / 2f
            val y = baselineY - layout.firstBaseline + centerTextYOffset

            drawText(layout, topLeft = Offset(x, y))
        }

        fun drawRibbonWithVBottom(topLeft: Offset, color: Color) {
            val l = topLeft.x
            val t = topLeft.y
            val r = l + ribbonSize.width
            val b = t + ribbonSize.height

            val cx = (l + r) / 2f
            val apexY = b - ribbonNotchHeight

            val path = Path().apply {
                moveTo(l, t)
                lineTo(r, t)
                lineTo(r, b)
                lineTo(cx, apexY)
                lineTo(l, b)
                close()
            }

            drawPath(path = path, color = color)
        }

        fun drawDerivedSymbol(
            center: Offset,
            boxSize: Float,
            shape: DerivedRoadShape,
            symbolColor: Color
        ) {
            // Масштабируем от базовых 23px (как у derived items)
            val base = 23f
            val scale = boxSize / base

            val ringRadius = 8f * scale
            val ringStrokeWidth = 4f * scale

            when (shape) {
                DerivedRoadShape.SMALL -> {
                    drawCircle(
                        color = symbolColor,
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = ringStrokeWidth)
                    )
                }

                DerivedRoadShape.BIG_EYE_BOY -> {
                    drawCircle(
                        color = symbolColor,
                        radius = ringRadius + 2.5f * scale,
                        center = center
                    )
                }

                DerivedRoadShape.COCKROACH -> {
                    val comp = ringRadius
                    val p1 = Offset(center.x - comp, center.y + comp) // bottom-left
                    val p2 = Offset(center.x + comp, center.y - comp) // top-right
                    drawLine(
                        color = symbolColor,
                        start = p1,
                        end = p2,
                        strokeWidth = ringStrokeWidth * 1.2f
                    )
                }
            }
        }

        fun drawPredictionSquare(
            ribbonTopLeft: Offset,
            centerY: Float,
            prediction: DerColor,
            shape: DerivedRoadShape
        ) {
            val box = predictionSquareSize

            val x = ribbonTopLeft.x + (ribbonSize.width - box) / 2f
            val y = centerY - box / 2f

            // квадрат фоном дороги
            drawRect(
                color = roadBackground,
                topLeft = Offset(x, y),
                size = Size(box, box)
            )

            // символ
            val symbolColor = when (prediction) {
                DerColor.RED -> bankerColor
                DerColor.BLUE -> playerColor
            }

            val c = Offset(x + box / 2f, y + box / 2f)
            drawDerivedSymbol(center = c, boxSize = box, shape = shape, symbolColor = symbolColor)
        }

        // квадраты сверху
        drawSquareWithCircleAndLetter(
            topLeft = leftSquareTopLeft,
            squareColor = bankerColor,
            letter = "B",
            letterColor = bankerColor
        )
        drawSquareWithCircleAndLetter(
            topLeft = rightSquareTopLeft,
            squareColor = playerColor,
            letter = "P",
            letterColor = playerColor
        )

        // ленты
        drawRibbonWithVBottom(topLeft = leftRibbonTopLeft, color = bankerColor)
        drawRibbonWithVBottom(topLeft = rightRibbonTopLeft, color = playerColor)

        // ---- координаты центров квадратов предикта (напротив derived-дорог)
        val derivedHeight = derivedRows * derivedCellSizePx
        val centersYLocal: List<Float> = derivedTopYs.map { topAbs ->
            val centerAbs = topAbs + derivedHeight / 2f
            centerAbs - startY // переводим в локальные координаты секции
        }

        // порядок: напротив (562, 712, 862) = (BigEyeBoy, Small, Cockroach)
        val shapes = listOf(
            DerivedRoadShape.BIG_EYE_BOY,
            DerivedRoadShape.SMALL,
            DerivedRoadShape.COCKROACH
        )

        val (bankerPred, playerPred) = predictions

        for (i in 0..2) {
            val cy = centersYLocal.getOrNull(i) ?: continue
            val shape = shapes[i]

            // левая лента (B)
            bankerPred.getOrNull(i)?.let { col ->
                drawPredictionSquare(
                    ribbonTopLeft = leftRibbonTopLeft,
                    centerY = cy,
                    prediction = col,
                    shape = shape
                )
            }

            // правая лента (P)
            playerPred.getOrNull(i)?.let { col ->
                drawPredictionSquare(
                    ribbonTopLeft = rightRibbonTopLeft,
                    centerY = cy,
                    prediction = col,
                    shape = shape
                )
            }
        }
    }
}

/* =========================
   Prediction logic (derived)
   ========================= */

private data class BigPos(val col: Int, val row: Int, val newColumn: Boolean)

private data class RoadCell<T>(val col: Int, val row: Int, val v: T)

private fun predictAll(
    results: List<GameResult>,
    nextWinner: Winner,
    rows: Int
): List<DerColor?> {
    // виртуально добавляем следующую руку (BANKER/PLAYER)
    val next = results + GameResult(
        handNumber = (results.size + 1),
        winner = nextWinner
    )

    return listOf(
        predictDerived(next, rows, n = 1),
        predictDerived(next, rows, n = 2),
        predictDerived(next, rows, n = 3)
    )
}

private fun predictDerived(resultsWithNext: List<GameResult>, rows: Int, n: Int): DerColor? {
    val colors = buildDerivedColors(
        results = resultsWithNext,
        rows = rows,
        colCount = 10_000, // тут важно только вычисление, не рисование/сдвиги
        n = n
    )
    return colors.lastOrNull()
}

private fun buildDerivedColors(
    results: List<GameResult>,
    rows: Int,
    colCount: Int,
    n: Int
): List<DerColor> {

    val bigTimeline = buildBigRoadTimelinePositions(results, rows, colCount)

    // occupancy bigroad на момент сравнения
    val occ = HashMap<Pair<Int, Int>, Boolean>()
    fun isOcc(c: Int, r: Int): Boolean = occ[c to r] == true

    fun columnDepthAt(col: Int): Int {
        var maxRow = -1
        for ((k, v) in occ) {
            if (!v) continue
            if (k.first == col) maxRow = maxOf(maxRow, k.second)
        }
        return maxRow + 1
    }

    val out = ArrayList<DerColor>()

    for (p in bigTimeline) {
        // отмечаем текущую клетку bigroad занятой
        occ[p.col to p.row] = true

        // стартовые условия (из статьи): начиная с определённых колонок/рядов
        val canStart =
            (p.col == n + 1 && p.row >= 1) || (p.col >= n + 2)

        if (!canStart) continue

        val red = if (p.newColumn) {
            val a = p.col - 1
            val b = p.col - 1 - n
            if (b < 0) false else columnDepthAt(a) == columnDepthAt(b)
        } else {
            val cmpCol = p.col - n
            if (cmpCol < 0) false else {
                val left = isOcc(cmpCol, p.row)
                val up = if (p.row - 1 >= 0) isOcc(cmpCol, p.row - 1) else false
                left == up
            }
        }

        out += if (red) DerColor.RED else DerColor.BLUE
    }

    return out
}

private fun buildBigRoadTimelinePositions(
    results: List<GameResult>,
    rows: Int,
    colCount: Int
): List<BigPos> {

    val vals = results.mapNotNull { r ->
        when (r.winner) {
            Winner.BANKER, Winner.PLAYER -> r.winner
            Winner.TIE -> null
        }
    }

    val grid = HashMap<Pair<Int, Int>, RoadCell<Winner>>()
    val pos = ArrayList<BigPos>(vals.size)

    fun get(col: Int, row: Int): RoadCell<Winner>? = grid[col to row]
    fun occupied(col: Int, row: Int): Boolean = grid.containsKey(col to row)

    fun shiftLeftOne() {
        val moved = HashMap<Pair<Int, Int>, RoadCell<Winner>>()
        val newPos = ArrayList<BigPos>(pos.size)

        for (cell in grid.values) {
            val nc = cell.col - 1
            if (nc >= 0) moved[nc to cell.row] = cell.copy(col = nc)
        }
        for (p in pos) {
            val nc = p.col - 1
            if (nc >= 0) newPos += p.copy(col = nc)
        }

        grid.clear()
        grid.putAll(moved)

        pos.clear()
        pos.addAll(newPos)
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
        pos += BigPos(curCol, curRow, newColumn)
    }

    fun nextTailPos(currentCol: Int, currentRow: Int, w: Winner): Pair<Int, Int> {
        // drop вниз если downLeft другой цвет (ваша текущая логика)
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
            place(w, newColumn = true)
            last = w
            continue
        }

        if (w == last) {
            if (!inTail) {
                val downRow = curRow + 1
                val canGoDownBasic = (downRow < rows) && !occupied(curCol, downRow)

                // ✅ anti-stick общий (как вы уже починили)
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
