package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.sqrt

enum class GameResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun GameResultItem(
    modifier: Modifier = Modifier,

    origin: Offset = Offset(695f, 200f),
    itemSize: Size = Size(716f, 724f),

    bigCircleDiameter: Float = 690f,
    bigCircleStrokeWidth: Float = 25f,

    result: GameResult,
    isBankerPair: Boolean,
    isPlayerPair: Boolean,
    isNatural: Boolean,
    resultScore: Int? = null,
    showPairs: Boolean = true,
    showNatural: Boolean = true,
    showScore: Boolean = false,

    // ✅ NEW: китайские символы для Baccarat (庄/闲/和)
    useChineseSymbols: Boolean = false,

    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    tieColor: Color = BaccaratTheme.colors.tieColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,

    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    centerTextYOffset: Float = 20f,
    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(
        textAlign = TextAlign.Center,
        fontSize = 240.sp
    )
) {
    val tm = rememberTextMeasurer()

    // геометрия пар — считаем один раз на набор параметров
    val pairGeom = remember(itemSize, bigCircleDiameter, bigCircleStrokeWidth) {
        val bigR = bigCircleDiameter / 2f
        val pairStrokeWidth = bigCircleStrokeWidth

        val cx = itemSize.width / 2f
        val cy = itemSize.height / 2f

        val a = cx - cy
        val under = 2f * bigR * bigR - a * a
        val outerR = ((cx + cy) - sqrt(under.coerceAtLeast(0f))) / 2f

        val pairRadiusRaw = outerR - pairStrokeWidth / 2f
        val pairRadius = pairRadiusRaw.coerceAtLeast(0f)

        Pair(outerR, pairRadius)
    }

    val outerR = pairGeom.first
    val pairRadius = pairGeom.second

    Canvas(modifier = modifier) {
        val fill = when (result) {
            GameResult.BANKER -> bankerColor
            GameResult.PLAYER -> playerColor
            GameResult.TIE -> tieColor
        }

        val center = origin + Offset(itemSize.width / 2f, itemSize.height / 2f)

        // большой круг
        val bigR = bigCircleDiameter / 2f
        drawCircle(color = fill, radius = bigR, center = center)
        drawCircle(
            color = strokeColor,
            radius = bigR,
            center = center,
            style = Stroke(width = bigCircleStrokeWidth)
        )

        // пары
        fun drawPair(centerPair: Offset, color: Color) {
            drawCircle(color = color, radius = pairRadius, center = centerPair)
            drawCircle(
                color = strokeColor,
                radius = pairRadius,
                center = centerPair,
                style = Stroke(width = bigCircleStrokeWidth)
            )
        }

        if (showPairs && isBankerPair && pairRadius > 0f) {
            drawPair(origin + Offset(outerR, outerR), bankerColor)
        }
        if (showPairs && isPlayerPair && pairRadius > 0f) {
            drawPair(
                origin + Offset(itemSize.width - outerR, itemSize.height - outerR),
                playerColor
            )
        }

        // текст
        val symbol = when (result) {
            GameResult.BANKER -> if (useChineseSymbols) "庄" else "B"
            GameResult.PLAYER -> if (useChineseSymbols) "闲" else "P"
            GameResult.TIE -> if (useChineseSymbols) "和" else "T"
        }

        val centerText = if (showScore) {
            resultScore?.coerceIn(0, 9)?.toString() ?: symbol
        } else {
            symbol
        }

        val textColor = if (showNatural && isNatural) naturalColor else Color.White

        val layout = tm.measure(
            text = centerText,
            style = centerTextStyle.copy(color = textColor)
        )

        val x = center.x - layout.size.width / 2f

        val ascent = layout.firstBaseline
        val descent = layout.size.height - layout.firstBaseline
        val baselineY = center.y + (ascent - descent) / 2f
        val y = baselineY - layout.firstBaseline + centerTextYOffset

        drawText(layout, topLeft = Offset(x, y))
    }
}