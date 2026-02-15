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
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@OptIn(ExperimentalTextApi::class)
@Composable
fun BigRoadItem(
    modifier: Modifier = Modifier,

    cellColor: Color = BaccaratTheme.colors.roadBackground,

    circleRadius: Float = 10f,
    circleStrokeWidth: Float = 4f,
    pairOffset: Float = 13f,

    ringRadius: Float = 18f,
    ringStrokeWidth: Float = 6f,

    naturalColor: Color = BaccaratTheme.colors.naturalColor,
    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,

    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    // TIE overlay
    tieCount: Int = 4,
    tieColor: Color = BaccaratTheme.colors.tieColor,

    // tie slashes
    tieShift2Dx: Float = 2f,
    tieShift2Dy: Float = 9f,

    // tie badge (when tieCount >= 3)
    tieBadgeFillColor: Color = Color(0xFF0B6B3A), // зелёный
    tieBadgeTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(
        fontSize = 8.sp,
        textAlign = TextAlign.Center
    )
) {
    // забираем из темы в composable-контексте (чтобы внутри Canvas не было @Composable обращений)
    val _cellColor = cellColor
    val _naturalColor = naturalColor
    val _bankerColor = bankerColor
    val _playerColor = playerColor
    val _strokeColor = strokeColor
    val _tieColor = tieColor
    val _tieBadgeFill = tieBadgeFillColor
    val _tieBadgeTextStyle = tieBadgeTextStyle

    val tm = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        clipRect {
            // 1) клетка
            drawRect(_cellColor, Offset.Zero, size)

            val center = Offset(size.width / 2f, size.height / 2f)

            // 2) кольцо (под всем)
            drawCircle(
                color = _bankerColor,
                radius = ringRadius,
                center = center,
                style = Stroke(width = ringStrokeWidth)
            )

            // 3) TIE slashes (над кольцом, под кружками)
            if (tieCount > 0) {

                fun drawTieSlash(atCenter: Offset) {
                    val len = circleRadius * 2f
                    val half = len / 2f
                    val comp = half / 1.41421356f // half / sqrt(2)

                    // наклон "/" (как у пары в top-right)
                    val d = Offset(comp, -comp)
                    val p1 = atCenter - d
                    val p2 = atCenter + d

                    // обводка как у пар: сначала "ободок" цветом фона дороги
                    drawLine(
                        color = _strokeColor,
                        start = p1,
                        end = p2,
                        strokeWidth = circleStrokeWidth + 2f * circleStrokeWidth
                    )
                    // затем сама линия
                    drawLine(
                        color = _tieColor,
                        start = p1,
                        end = p2,
                        strokeWidth = circleStrokeWidth
                    )
                }

                val tieCenter1 = Offset(center.x + pairOffset, center.y - pairOffset) // top-right как пара
                drawTieSlash(tieCenter1)

                if (tieCount >= 2) {
                    val tieCenter2 = Offset(
                        tieCenter1.x + tieShift2Dx,
                        tieCenter1.y + tieShift2Dy
                    )
                    drawTieSlash(tieCenter2)
                }
            }

            fun drawChip(c: Offset, color: Color) {
                drawCircle(color, circleRadius, c)
                drawCircle(
                    color = _strokeColor,
                    radius = circleRadius,
                    center = c,
                    style = Stroke(width = circleStrokeWidth)
                )
            }

            fun drawTieBadgeIfNeeded() {
                if (tieCount < 3) return

                // badge bottom-left (как пара)
                val badgeCenter = Offset(center.x - pairOffset, center.y + pairOffset)

                // заливка
                drawCircle(
                    color = _tieBadgeFill,
                    radius = circleRadius,
                    center = badgeCenter
                )
                // обводка как у пар
                drawCircle(
                    color = _strokeColor,
                    radius = circleRadius,
                    center = badgeCenter,
                    style = Stroke(width = circleStrokeWidth)
                )

                // если > 9 — пишем X
                val text = if (tieCount > 9) "X" else tieCount.toString()

                val layout = tm.measure(
                    text = text,
                    style = _tieBadgeTextStyle.copy(color = _strokeColor)
                )

                val x = badgeCenter.x - layout.size.width / 2f

                // оптическое центрирование по baseline
                val ascent = layout.firstBaseline
                val descent = layout.size.height - layout.firstBaseline
                val baselineY = badgeCenter.y + (ascent - descent) / 2f
                val y = baselineY - layout.firstBaseline

                drawText(layout, topLeft = Offset(x, y))
            }

            // 4) кружки (важен порядок слоёв!)
            // центральный natural
            drawChip(center, _naturalColor)

            // ✅ tie badge поверх natural, но под парами
            drawTieBadgeIfNeeded()

            // пары поверх всего этого
            drawChip(
                Offset(center.x - pairOffset, center.y - pairOffset),
                _bankerColor
            )

            drawChip(
                Offset(center.x + pairOffset, center.y + pairOffset),
                _playerColor
            )
        }
    }
}
