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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class OverflowShift {
    COLUMN, // ✅ по умолчанию — как на табло: сдвигаем по колонкам (выпадает целая колонка)
    CELL    // сдвигаем по ячейкам (drop по 1 игре)
}

@Composable
fun BeadRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,
    results: List<GameResult>,
    rows: Int = 6,
    overflowShift: OverflowShift = OverflowShift.COLUMN,
    backgroundColor: Color = BaccaratTheme.colors.roadBackground,
    backgroundBrush: Brush? = BaccaratTheme.colors.roadBackgroundBrush,
    cellBackgroundColor: Color = BaccaratTheme.colors.roadBackground,
    hideLastVisible: Boolean = false,
    showNatural: Boolean = true,
    showScore: Boolean = false,
    showGrid: Boolean = false,
    gridColor: Color = BaccaratTheme.colors.gridLineColor,
    gridStrokePx: Float = BaccaratTheme.colors.gridStrokePx,
    useChineseSymbols: Boolean = false,
    markDiameterRatio: Float = 1f,
    markStrokeRatio: Float = 25f / 690f,
    markTextRatio: Float = 240f / 690f,
    markTextYOffsetRatio: Float = 20f / 690f,
    // Новый параметр
    layout: UiLayout,
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    val width = colCount * cellSize
    val height = rows * cellSize
    val left = centerX - width / 2f
    val top = topY

    val capacity = rows * colCount

    val visibleResults = remember(results, capacity, rows, colCount, overflowShift) {
        if (results.size <= capacity) {
            results
        } else {
            when (overflowShift) {
                OverflowShift.CELL -> results.takeLast(capacity)
                OverflowShift.COLUMN -> {
                    val overflowCells = results.size - capacity
                    val overflowCols = ceil(overflowCells / rows.toDouble()).toInt()
                    val dropCells = overflowCols * rows
                    results.drop(dropCells).takeLast(capacity)
                }
            }
        }
    }

    // Цвет лунки: универсальный, хорошо видимый на любом фоне
    val lunkColor = Color(0xCC222222).copy(alpha = 0.18f) // Можно заменить на цвет из темы
    val lunkStroke = cellSize * 0.07f
    val lunkDiameter = cellSize * 0.78f

    // ✅ RETRO: уменьшаем item внутри ячейки и центрируем (чтобы лучше попадал в “лунки”)
    val retroScale = if (layout == UiLayout.RETRO) 0.86f else 1f
    val itemSizePx = cellSize * retroScale
    val insetPx = (cellSize - itemSizePx) / 2f

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topLeft = Offset(left, top)
            val rectSize = Size(width, height)

            if (layout != UiLayout.RETRO) {
                // фон
                drawPanelRect(
                    topLeft = topLeft,
                    size = rectSize,
                    color = backgroundColor,
                    brush = backgroundBrush
                )
                // тонкая рамка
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
            } else {
                // Для RETRO: рисуем "лунки" во всех ячейках с эффектом углубления
                for (col in 0 until colCount) {
                    for (row in 0 until rows) {
                        val x = left + col * cellSize + cellSize / 2f
                        val y = top + row * cellSize + cellSize / 2f

                        // Основной контур
                        drawCircle(
                            color = lunkColor,
                            radius = lunkDiameter / 2f,
                            center = Offset(x, y),
                            style = Stroke(width = lunkStroke)
                        )
                        // Светлый highlight сверху-слева
                        drawArc(
                            color = Color.White.copy(alpha = 0.32f),
                            startAngle = 220f,
                            sweepAngle = 80f,
                            useCenter = false,
                            topLeft = Offset(x - lunkDiameter / 2f, y - lunkDiameter / 2f),
                            size = Size(lunkDiameter, lunkDiameter),
                            style = Stroke(width = lunkStroke * 0.7f)
                        )
                        // Темная тень снизу-справа
                        drawArc(
                            color = Color.Black.copy(alpha = 0.22f),
                            startAngle = 40f,
                            sweepAngle = 80f,
                            useCenter = false,
                            topLeft = Offset(x - lunkDiameter / 2f, y - lunkDiameter / 2f),
                            size = Size(lunkDiameter, lunkDiameter),
                            style = Stroke(width = lunkStroke * 0.7f)
                        )
                        // Внутренний градиент (имитация глубины)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(x, y),
                                radius = lunkDiameter * 0.45f
                            ),
                            radius = lunkDiameter * 0.45f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }

        // Рисуем BeadRoadItem только если есть результат
        visibleResults.forEachIndexed { index, r ->
            if (hideLastVisible && index == visibleResults.lastIndex) return@forEachIndexed

            val col = index / rows
            val row = index % rows

            // ✅ позиция внутри ячейки (RETRO: с inset)
            val x = left + col * cellSize + insetPx
            val y = top + row * cellSize + insetPx

            val beadResult = when (r.winner) {
                Winner.BANKER -> BeadResult.BANKER
                Winner.PLAYER -> BeadResult.PLAYER
                Winner.TIE -> BeadResult.TIE
            }

            val score: Int? = when (r.winner) {
                Winner.BANKER -> r.bankerScore
                Winner.PLAYER -> r.playerScore
                Winner.TIE -> null
            }

            BeadRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(itemSizePx)), // ✅ RETRO: уменьшенный item
                result = beadResult,
                isBankerPair = r.pair.banker,
                isPlayerPair = r.pair.player,
                isNatural = r.natural,
                resultScore = score,
                showPairs = true,
                showNatural = showNatural,
                showScore = showScore,
                useChineseSymbols = useChineseSymbols,
                cellBackgroundColor = cellBackgroundColor,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )
        }
    }
}