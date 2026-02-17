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
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.sqrt

enum class GameResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun GameResultItem(
    modifier: Modifier = Modifier,

    // где рисовать (внутри Canvas-координат родителя)
    origin: Offset = Offset(695f, 200f),

    // размер "ячейки" этого виджета
    itemSize: Size = Size(716f, 724f),

    // большой круг
    bigCircleDiameter: Float = 690f,
    bigCircleStrokeWidth: Float = 25f,

    // результат
    result: GameResult,
    isBankerPair: Boolean,
    isPlayerPair: Boolean,
    isNatural: Boolean,
    resultScore: Int? = null,
    showPairs: Boolean = true,
    showNatural: Boolean = true,

    // цвета
    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    tieColor: Color = BaccaratTheme.colors.tieColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,

    // фон и "ободки" (как в BeadRoadItem)
    backgroundColor: Color = BaccaratTheme.colors.roadBackground,
    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    // текст
    centerTextYOffset: Float = 20f,
    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(
        textAlign = TextAlign.Center,
        fontSize = 240.sp
    )
) {
    val tm = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        // --- фон "ячейки" ---
/*
        drawRect(
            color = backgroundColor,
            topLeft = origin,
            size = itemSize
        )
*/

        val fill = when (result) {
            GameResult.BANKER -> bankerColor
            GameResult.PLAYER -> playerColor
            GameResult.TIE -> tieColor
        }

        val center = origin + Offset(itemSize.width / 2f, itemSize.height / 2f)

        // --- большой круг: fill + stroke ---
        val bigR = bigCircleDiameter / 2f
        drawCircle(
            color = fill,
            radius = bigR,
            center = center
        )
        drawCircle(
            color = strokeColor,
            radius = bigR,
            center = center,
            style = Stroke(width = bigCircleStrokeWidth)
        )

        // --- пары: stroke такой же толщины, как у большого круга ---
        val pairStrokeWidth = bigCircleStrokeWidth

        // Нужно подобрать размер пары так, чтобы:
        // 1) внешний край обводки совпал с краями itemSize
        // 2) центр пары лежал на границе большого круга "по середине обводки" => расстояние до центра = bigR
        //
        // Для top-left: centerPair = (outerR, outerR) от origin, где outerR = pairRadius + pairStrokeWidth/2
        // Решаем: (cx - outerR)^2 + (cy - outerR)^2 = bigR^2, где cx=itemW/2, cy=itemH/2
        val cx = itemSize.width / 2f
        val cy = itemSize.height / 2f

        val a = cx - cy
        val under = 2f * bigR * bigR - a * a
        // берем "малый" корень (чтобы outerR был адекватным и попал в угол)
        val outerR = ((cx + cy) - sqrt(under.coerceAtLeast(0f))) / 2f

        // радиус заливки (как в bead): сначала fill круг, потом stroke по той же окружности
        val pairRadius = outerR - pairStrokeWidth / 2f

        fun drawPair(centerPair: Offset, color: Color) {
            drawCircle(color = color, radius = pairRadius, center = centerPair)
            drawCircle(
                color = strokeColor,
                radius = pairRadius,
                center = centerPair,
                style = Stroke(width = pairStrokeWidth)
            )
        }

        if (showPairs && isBankerPair) {
            val p = origin + Offset(outerR, outerR) // top-left
            drawPair(p, bankerColor)
        }
        if (showPairs && isPlayerPair) {
            val p = origin + Offset(itemSize.width - outerR, itemSize.height - outerR) // bottom-right
            drawPair(p, playerColor)
        }

        // --- центральный текст ---
        val symbol = when (result) {
            GameResult.BANKER -> "B"
            GameResult.PLAYER -> "P"
            GameResult.TIE -> "T"
        }
        val centerText = resultScore?.coerceIn(0, 9)?.toString() ?: symbol
        val textColor = if (showNatural && isNatural) naturalColor else Color.White

        // Подбираем fontSize пропорционально диаметру круга (в px -> sp через density)
        val targetTextHeightPx = bigCircleDiameter * 0.42f
        val autoFontSizeSp = (targetTextHeightPx / density).sp

        val layout = tm.measure(
            text = centerText,
            style = centerTextStyle.copy(
                color = textColor,
                fontSize = centerTextStyle.fontSize.takeIf { it.value > 0f } ?: autoFontSizeSp
            )
        )

        val x = center.x - layout.size.width / 2f

        val ascent = layout.firstBaseline
        val descent = layout.size.height - layout.firstBaseline
        val baselineY = center.y + (ascent - descent) / 2f
        val y = baselineY - layout.firstBaseline + centerTextYOffset

        drawText(layout, topLeft = Offset(x, y))
    }
}
