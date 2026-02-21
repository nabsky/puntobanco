package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min

enum class DerivedRoadShape { SMALL, BIG_EYE_BOY, COCKROACH }

@Composable
fun DerivedRoadItem(
    modifier: Modifier = Modifier,

    // фон ячейки
    cellColor: Color = BaccaratTheme.colors.roadBackground,

    // данные
    color: Color, // красный или синий
    shape: DerivedRoadShape = DerivedRoadShape.SMALL,

    // связи [top, right, bottom, left]
    links: List<Boolean> = listOf(false, false, false, false),
) {
    val _cellColor = cellColor
    val _color = color

    Canvas(modifier = modifier) {
        clipRect {
            // 1) клетка
            //drawRect(_cellColor, Offset.Zero, size)

            val center = Offset(size.width / 2f, size.height / 2f)

            // базовая геометрия под 23x23, но масштабируем от реального size
            val base = 23f
            val scale = min(size.width, size.height) / base

            val ringRadius = 8f * scale
            val ringStrokeWidth = 4f * scale
            val linkStroke = ringStrokeWidth

            // 2) связи (под всем)
            val top = links.getOrNull(0) == true
            val right = links.getOrNull(1) == true
            val bottom = links.getOrNull(2) == true
            val left = links.getOrNull(3) == true

            if (top) {
                drawLine(
                    color = _color,
                    start = Offset(center.x, center.y - ringRadius),
                    end = Offset(center.x, 0f),
                    strokeWidth = linkStroke
                )
            }
            if (right) {
                drawLine(
                    color = _color,
                    start = Offset(center.x + ringRadius, center.y),
                    end = Offset(size.width, center.y),
                    strokeWidth = linkStroke
                )
            }
            if (bottom) {
                drawLine(
                    color = _color,
                    start = Offset(center.x, center.y + ringRadius),
                    end = Offset(center.x, size.height),
                    strokeWidth = linkStroke
                )
            }
            if (left) {
                drawLine(
                    color = _color,
                    start = Offset(center.x - ringRadius, center.y),
                    end = Offset(0f, center.y),
                    strokeWidth = linkStroke
                )
            }

            // 3) форма
            when (shape) {
                DerivedRoadShape.SMALL -> {
                    // кольцо
                    drawCircle(
                        color = _color,
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = ringStrokeWidth)
                    )
                }

                DerivedRoadShape.BIG_EYE_BOY -> {
                    // закрашенный круг
                    drawCircle(
                        color = _color,
                        radius = ringRadius + 2.5f, // чуть больше, чтобы не было видно фона внутри
                        center = center
                    )
                }

                DerivedRoadShape.COCKROACH -> {
                    // диагональ в "воображаемом" круге: от левого нижнего к правому верхнему
                    // берём точки на окружности под 45°
                    val comp = ringRadius

                    val p1 = Offset(center.x - comp, center.y + comp) // bottom-left
                    val p2 = Offset(center.x + comp, center.y - comp) // top-right

                    drawLine(
                        color = _color,
                        start = p1,
                        end = p2,
                        strokeWidth = ringStrokeWidth * 1.2f // чуть толще, чтобы не было видно фона внутри
                    )
                }
            }
        }
    }
}
