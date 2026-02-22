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

enum class BigRoadResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun BigRoadItem(
    modifier: Modifier = Modifier,

    // фон ячейки
    cellColor: Color = BaccaratTheme.colors.roadBackground,

    // геометрия “пары/натурала”
    circleRadius: Float = 10f,
    circleStrokeWidth: Float = 4f,
    pairOffset: Float = 13f,

    // геометрия кольца
    ringRadius: Float = 18f,
    ringStrokeWidth: Float = 6f,

    // данные
    result: BigRoadResult = BigRoadResult.BANKER,
    isBankerPair: Boolean = false,
    isNatural: Boolean = false,
    isPlayerPair: Boolean = false,
    showNatural: Boolean = true,

    // связи [top, right, bottom, left]
    links: List<Boolean> = listOf(false, false, false, false),

    // цвета (из темы)
    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,

    // stroke кружков (ободки) — фон дороги
    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    // TIE overlay
    tieCount: Int = 0,
    tieColor: Color = BaccaratTheme.colors.tieColor,

    // tie slashes
    tieShift2Dx: Float = 2f,
    tieShift2Dy: Float = 9f,

    inset: Float = 1f,

    // tie badge text style
    tieBadgeTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(
        fontSize = 8.sp,
        textAlign = TextAlign.Center
    )
) {
    // захватываем всё в composable-контексте, чтобы внутри Canvas не вызывать @Composable геттеры
    val _cellColor = cellColor
    val _bankerColor = bankerColor
    val _playerColor = playerColor
    val _naturalColor = naturalColor
    val _strokeColor = strokeColor
    val _tieColor = tieColor
    val _tieBadgeTextStyle = tieBadgeTextStyle

    val ringColor = when (result) {
        BigRoadResult.BANKER -> _bankerColor
        BigRoadResult.PLAYER -> _playerColor
        BigRoadResult.TIE -> _tieColor
    }

    val tm = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        clipRect(
            left = inset,
            top = inset,
            right = size.width - inset,
            bottom = size.height - inset
        ) {
            // 1) клетка
            //drawRect(_cellColor, Offset.Zero, size)

            val center = Offset(size.width / 2f, size.height / 2f)

            if(result != BigRoadResult.TIE) {
                // 3) кольцо (над связями)
                drawCircle(
                    color = ringColor,
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = ringStrokeWidth)
                )
            }

            // 4) TIE slashes (над кольцом, под кружками)
            if (tieCount > 0) {
                fun drawTieSlash(atCenter: Offset) {
                    val len = circleRadius * 2f
                    val half = len / 2f
                    val comp = half / 1.41421356f // half / sqrt(2)

                    // наклон "/" (как у пары в top-right)
                    val d = Offset(comp, -comp)
                    val p1 = atCenter - d
                    val p2 = atCenter + d

                    // обводка как у кружков: сначала "ободок" цветом фона дороги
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

                // ✅ зелёный = tieColor
                drawCircle(
                    color = _tieColor,
                    radius = circleRadius,
                    center = badgeCenter
                )
                drawCircle(
                    color = _strokeColor,
                    radius = circleRadius,
                    center = badgeCenter,
                    style = Stroke(width = circleStrokeWidth)
                )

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

            // 5) кружки (важен порядок слоёв!)
            // центральный natural — только если isNatural
            if (showNatural && isNatural) {
                drawChip(center, _naturalColor)
            }

            // tie badge поверх natural, но под парами
            drawTieBadgeIfNeeded()

            // пары — по флагам
            if (isBankerPair) {
                drawChip(
                    Offset(center.x - pairOffset, center.y - pairOffset),
                    _bankerColor
                )
            }
            if (isPlayerPair) {
                drawChip(
                    Offset(center.x + pairOffset, center.y + pairOffset),
                    _playerColor
                )
            }
        }

        // 2) связи (под всем, чтобы не перекрывать пары/тай)
        val linkStroke = ringStrokeWidth
        val top = links.getOrNull(0) == true
        val right = links.getOrNull(1) == true
        val bottom = links.getOrNull(2) == true
        val left = links.getOrNull(3) == true
        if(result != BigRoadResult.TIE) {

            if (top) {
                drawLine(
                    color = ringColor,
                    start = Offset(center.x, center.y - ringRadius + 3f),
                    end = Offset(center.x, 0f),
                    strokeWidth = linkStroke
                )
            }
            if (right) {
                drawLine(
                    color = ringColor,
                    start = Offset(center.x + ringRadius, center.y),
                    end = Offset(size.width, center.y),
                    strokeWidth = linkStroke
                )
            }
            if (bottom) {
                drawLine(
                    color = ringColor,
                    start = Offset(center.x, center.y + ringRadius - 3f),
                    end = Offset(center.x, size.height),
                    strokeWidth = linkStroke
                )
            }
            if (left) {
                drawLine(
                    color = ringColor,
                    start = Offset(center.x - ringRadius, center.y),
                    end = Offset(0f, center.y),
                    strokeWidth = linkStroke
                )
            }
        }
    }
}
