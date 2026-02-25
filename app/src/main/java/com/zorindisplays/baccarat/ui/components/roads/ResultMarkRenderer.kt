package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Единый стиль (пропорции) для большого и малого результата.
 * Все значения задаются относительно bigCircleDiameter.
 */
data class ResultMarkStyle(
    val pairRadiusRatio: Float = 0.30f,      // размер пары относительно bigR
    val pairCenterDiagRatio: Float = 1f / sqrt(2f), // диагональ центра пары: bigR * ratio
    val textYOffsetRatio: Float = 0.058f,    // y-offset относительно bigCircleDiameter
)

@OptIn(ExperimentalTextApi::class)
fun DrawScope.drawResultMark(
    origin: Offset,
    itemSize: Size,
    bigCircleDiameter: Float,
    bigCircleStrokeWidth: Float,

    result: GameResult,
    isBankerPair: Boolean,
    isPlayerPair: Boolean,
    isNatural: Boolean,
    centerText: String,

    bankerColor: Color,
    playerColor: Color,
    tieColor: Color,
    naturalColor: Color,
    strokeColor: Color,

    centerTextStyle: TextStyle,
    measurer: androidx.compose.ui.text.TextMeasurer,

    showPairs: Boolean,
    showNatural: Boolean,

    style: ResultMarkStyle = ResultMarkStyle()
) {
    val center = origin + Offset(itemSize.width / 2f, itemSize.height / 2f)

    val fill = when (result) {
        GameResult.BANKER -> bankerColor
        GameResult.PLAYER -> playerColor
        GameResult.TIE -> tieColor
    }

    val bigR = bigCircleDiameter / 2f
    val strokeW = bigCircleStrokeWidth.coerceAtLeast(1f)

    // big circle
    drawCircle(color = fill, radius = bigR, center = center)
    drawCircle(
        color = strokeColor,
        radius = bigR,
        center = center,
        style = Stroke(width = strokeW)
    )

    if (showPairs) {
        // центры пар фикс (как у большого)
        val diag = bigR * style.pairCenterDiagRatio

        // радиус пары: стараемся держать ratio, но если itemSize тесный — режем радиус (не двигаем центры)
        val desiredPairR = bigR * style.pairRadiusRatio
        val halfMin = min(itemSize.width / 2f, itemSize.height / 2f)
        val maxPairR = (halfMin - diag - strokeW * 0.5f).coerceAtLeast(0f)
        val pairR = min(desiredPairR, maxPairR).coerceAtLeast(0f)

        fun drawPair(centerPair: Offset, color: Color) {
            drawCircle(color = color, radius = pairR, center = centerPair)
            drawCircle(
                color = strokeColor,
                radius = pairR,
                center = centerPair,
                style = Stroke(width = strokeW)
            )
        }

        if (isBankerPair && pairR > 0f) drawPair(center + Offset(-diag, -diag), bankerColor)
        if (isPlayerPair && pairR > 0f) drawPair(center + Offset(+diag, +diag), playerColor)
    }

    val textColor = if (showNatural && isNatural) naturalColor else Color.White
    val layout = measurer.measure(
        text = centerText,
        style = centerTextStyle.copy(color = textColor, textAlign = TextAlign.Center)
    )

    val x = center.x - layout.size.width / 2f
    val ascent = layout.firstBaseline
    val descent = layout.size.height - layout.firstBaseline
    val baselineY = center.y + (ascent - descent) / 2f

    val yOffset = bigCircleDiameter * style.textYOffsetRatio
    val y = baselineY - layout.firstBaseline + yOffset

    drawText(layout, topLeft = Offset(x, y))
}