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

@Composable
fun BeadRoad(
    centerX: Float,
    topY: Float,
    cellSize: Float,
    colCount: Int,

    results: List<GameResult>,

    rows: Int = 6,
    backgroundColor: Color = BaccaratTheme.colors.roadBackground,
    cellBackgroundColor: Color = BaccaratTheme.colors.roadBackground
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    val width = colCount * cellSize
    val height = rows * cellSize
    val left = centerX - width / 2f
    val top = topY

    val capacity = rows * colCount

    // overflow -> показываем последние capacity, чтобы "новая игра всегда была в конце"
    val visibleResults = remember(results, capacity) {
        if (results.size > capacity) results.takeLast(capacity) else results
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // фон дороги
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = backgroundColor,
                topLeft = Offset(left, top),
                size = Size(width, height)
            )
        }

        // элементы: колонками сверху вниз
        visibleResults.forEachIndexed { index, r ->
            val col = index / rows
            val row = index % rows

            val x = left + col * cellSize
            val y = top + row * cellSize

            val beadResult = when (r.winner) {
                Winner.BANKER -> BeadResult.BANKER
                Winner.PLAYER -> BeadResult.PLAYER
                Winner.TIE -> BeadResult.TIE
            }

            // Если хочешь показывать цифру, можно вот так:
            // banker -> bankerScore, player -> playerScore, tie -> null (будет "T")
            val score: Int? = when (r.winner) {
                Winner.BANKER -> r.bankerScore
                Winner.PLAYER -> r.playerScore
                Winner.TIE -> null
            }

            BeadRoadItem(
                modifier = Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(pxToDp(cellSize)),
                cellSize = cellSize,
                result = beadResult,
                isBankerPair = r.pair.banker,
                isPlayerPair = r.pair.player,
                isNatural = r.natural,
                resultScore = score,
                cellBackgroundColor = cellBackgroundColor
            )
        }
    }
}
