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

    // ✅ NEW: метрики для бесшовного соответствия прилетающему GameResultItem
    markDiameterRatio: Float = 1f,
    markStrokeRatio: Float = 25f / 690f,
    markTextRatio: Float = 240f / 690f,
    markTextYOffsetRatio: Float = 20f / 690f,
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

    Box(modifier = Modifier.fillMaxSize()) {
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
        }

        visibleResults.forEachIndexed { index, r ->
            if (hideLastVisible && index == visibleResults.lastIndex) return@forEachIndexed

            val col = index / rows
            val row = index % rows

            val x = left + col * cellSize
            val y = top + row * cellSize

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
                    .size(pxToDp(cellSize)),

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

                // ✅ NEW: метрики
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )
        }
    }
}