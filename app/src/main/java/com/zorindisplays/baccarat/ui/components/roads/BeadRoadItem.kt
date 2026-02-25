package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalDensity
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.symbolFor
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min
import kotlin.math.sqrt

enum class BeadResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun BeadRoadItem(
    modifier: Modifier = Modifier,

    result: BeadResult,
    isBankerPair: Boolean,
    isPlayerPair: Boolean,
    isNatural: Boolean,
    resultScore: Int?,
    showPairs: Boolean = true,
    showNatural: Boolean = true,
    showScore: Boolean = false,

    useChineseSymbols: Boolean = false,

    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    tieColor: Color = BaccaratTheme.colors.tieColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,

    // обводка у маленькой должна совпасть с прилетевшей (обычно roadBackground)
    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    // оставлено для совместимости/отладки
    cellBackgroundColor: Color = BaccaratTheme.colors.roadBackground,

    // базовый стиль — размер мы всё равно перезапишем по ratio
    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),

    // ✅ NEW: метрики бесшовности (должны совпадать с flySpec-derived)
    markDiameterRatio: Float = 1f,
    markStrokeRatio: Float = 25f / 690f,
    markTextRatio: Float = 240f / 690f,
    markTextYOffsetRatio: Float = 20f / 690f,

    // стиль пар (оставим здесь, если потом захочешь тюнить в теме)
    pairRadiusRatio: Float = 0.30f
) {
    val tm = rememberTextMeasurer()
    val str = LocalStrings.current
    val density = LocalDensity.current

    val symbol = str.symbolFor(result, useChineseSymbols)

    val centerText = if (showScore) {
        resultScore?.coerceIn(0, 9)?.toString() ?: symbol
    } else {
        symbol
    }

    Canvas(modifier = modifier) {
        val actual = min(size.width, size.height).coerceAtLeast(1f)
        val center = Offset(actual / 2f, actual / 2f)

        // ✅ КЛЮЧ: диаметр круга как у большого после scale, а не "на всю клетку"
        val circleD = (actual * markDiameterRatio).coerceAtMost(actual)
        val bigR = circleD / 2f

        val strokeW = (circleD * markStrokeRatio).coerceAtLeast(1f)

        // (опционально) если circleD меньше actual — можно представить что "внутри клетки есть паддинг"
        // но так как центр тот же, нам не нужен origin/translate — рисуем просто вокруг center.

        val fill = when (result) {
            BeadResult.BANKER -> bankerColor
            BeadResult.PLAYER -> playerColor
            BeadResult.TIE -> tieColor
        }

        // большой круг + обводка
        drawCircle(color = fill, radius = bigR, center = center)
        drawCircle(
            color = strokeColor,
            radius = bigR,
            center = center,
            style = Stroke(width = strokeW)
        )

        // пары: центры фикс по диагонали, радиус по ratio, clamp только если тесно (как у big)
        if (showPairs) {
            val diag = bigR / sqrt(2f)
            val desiredPairR = bigR * pairRadiusRatio

            val halfMin = actual / 2f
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

        // текст: размер и y-offset строго из ratio (чтобы совпало с прилётом)
        val fontPx = (circleD * markTextRatio).coerceAtLeast(1f)
        val fontSp = with(density) { fontPx.toSp() }

        val textColor = if (showNatural && isNatural) naturalColor else Color.White

        val layout = tm.measure(
            text = centerText,
            style = centerTextStyle.copy(
                color = textColor,
                fontSize = fontSp,
                textAlign = TextAlign.Center
            )
        )

        val x = center.x - layout.size.width / 2f

        val ascent = layout.firstBaseline
        val descent = layout.size.height - layout.firstBaseline
        val baselineY = center.y + (ascent - descent) / 2f

        val yOffsetPx = circleD * markTextYOffsetRatio
        val y = baselineY - layout.firstBaseline + yOffsetPx

        drawText(layout, topLeft = Offset(x, y))
    }
}