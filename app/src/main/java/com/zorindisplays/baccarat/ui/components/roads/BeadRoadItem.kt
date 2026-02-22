package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.symbolFor
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min

enum class BeadResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun BeadRoadItem(
    modifier: Modifier = Modifier,

    // “дизайн-значения” (в px под base cellSize)
    cellSize: Float = 73f,
    resultRadius: Float = 34f,
    pairRadius: Float = 10f,
    pairStrokeWidth: Float = 5f,
    centerTextYOffset: Float = 2f,
    inset: Float = 1f,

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

    pairStrokeColor: Color = BaccaratTheme.colors.roadBackground,
    cellBackgroundColor: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),
) {
    val tm = rememberTextMeasurer()
    val str = LocalStrings.current

    Canvas(modifier = modifier) {

        // фактический квадрат, в который рисуем (по меньшей стороне)
        val actual = min(size.width, size.height).coerceAtLeast(1f)

        // scale относительно “дизайн” cellSize
        val scale = (actual / cellSize).coerceAtLeast(0f)

        fun S(px: Float) = px * scale

        val insetPx = S(inset)

        clipRect(
            left = insetPx,
            top = insetPx,
            right = actual - insetPx,
            bottom = actual - insetPx
        ) {
            val cellCenter = Offset(actual / 2f, actual / 2f)

            // фон, если надо дебажить
            /*
            drawRect(
                color = cellBackgroundColor,
                topLeft = Offset.Zero,
                size = Size(actual, actual)
            )
            */

            val fill = when (result) {
                BeadResult.BANKER -> bankerColor
                BeadResult.PLAYER -> playerColor
                BeadResult.TIE -> tieColor
            }

            drawCircle(
                color = fill,
                radius = S(resultRadius),
                center = cellCenter
            )

            val pairStroke = S(pairStrokeWidth)
            val pairR = S(pairRadius)

            val cornerInset = pairStroke / 2f
            val cornerCenter = pairR + cornerInset

            if (showPairs && isBankerPair) {
                val p = Offset(cornerCenter, cornerCenter)
                drawCircle(color = bankerColor, radius = pairR, center = p)
                drawCircle(
                    color = pairStrokeColor,
                    radius = pairR,
                    center = p,
                    style = Stroke(width = pairStroke)
                )
            }

            if (showPairs && isPlayerPair) {
                val p = Offset(actual - cornerCenter, actual - cornerCenter)
                drawCircle(color = playerColor, radius = pairR, center = p)
                drawCircle(
                    color = pairStrokeColor,
                    radius = pairR,
                    center = p,
                    style = Stroke(width = pairStroke)
                )
            }

            val symbol = str.symbolFor(result, useChineseSymbols)

            val centerText = if (showScore) {
                resultScore?.coerceIn(0, 9)?.toString() ?: symbol
            } else {
                symbol
            }

            val textColor = if (showNatural && isNatural) naturalColor else Color.White

            // ✅ масштабируем и шрифт тоже (если sp)
            val scaledTextStyle =
                if (centerTextStyle.fontSize.isSp) {
                    centerTextStyle.copy(
                        color = textColor,
                        fontSize = centerTextStyle.fontSize * scale
                    )
                } else {
                    centerTextStyle.copy(color = textColor)
                }

            val layout = tm.measure(
                text = centerText,
                style = scaledTextStyle
            )

            val x = cellCenter.x - layout.size.width / 2f

            val ascent = layout.firstBaseline
            val descent = layout.size.height - layout.firstBaseline
            val baselineY = cellCenter.y + (ascent - descent) / 2f

            val y = baselineY - layout.firstBaseline + S(centerTextYOffset)

            drawText(layout, topLeft = Offset(x, y))
        }
    }
}