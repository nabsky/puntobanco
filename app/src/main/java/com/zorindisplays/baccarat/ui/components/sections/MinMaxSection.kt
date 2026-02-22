package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalTextApi::class)
@Composable
fun MinMaxSection(
    startX: Float = 40f,
    startY: Float = 12f,
    width: Float = 804f,
    height: Float = 161f,

    leftColWidth: Float = 120f,
    cellInnerHPadding: Float = 12f,
    topBottomRowInset: Float = 6f,

    // Заголовки
    minLabel: String = LocalStrings.current.min,
    maxLabel: String = LocalStrings.current.max,
    bankerPlayerLabel: String = LocalStrings.current.bankerPlayer,
    tieLabel: String = LocalStrings.current.tie,
    pairLabel: String = LocalStrings.current.pair,

    // Значения (уже отформатированы с валютой и разделителями)
    minRowValues: List<String> = listOf("10€", "10€", "10€"),
    maxRowValues: List<String> = listOf("5000€", "1000€", "500€"),

    valueRectWidthFraction: Float = 0.72f,

    // ✅ минимальный масштаб для auto-fit заголовков (строка 0)
    headerMinScale: Float = 0.72f,

    // Стили
    labelStyle: TextStyle = BaccaratTheme.typography.minMaxLabel,
    valueStyle: TextStyle = BaccaratTheme.typography.minMaxValue,

    // Цвета
    labelColor: Color = BaccaratTheme.colors.textSecondaryColor,
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    // фон секции (если нужен)
    backgroundColor: Color = Color.Red
) {
    val tm = rememberTextMeasurer()

    Canvas(modifier = Modifier.fillMaxSize()) {

        /*
        drawRect(
            color = backgroundColor,
            topLeft = Offset(startX, startY),
            size = Size(width, height)
        )
        */

        val table = Rect(startX, startY, startX + width, startY + height)

        val col0W = leftColWidth.coerceIn(0f, width)
        val dynW = max(0f, width - col0W)
        val colW = dynW / 3f
        val rowH = height / 3f

        fun cellRect(row: Int, col: Int): Rect {
            val top = table.top + row * rowH
            val bottom = top + rowH
            val (l, r) = when (col) {
                0 -> table.left to (table.left + col0W)
                1 -> (table.left + col0W) to (table.left + col0W + colW)
                2 -> (table.left + col0W + colW) to (table.left + col0W + 2f * colW)
                else -> (table.left + col0W + 2f * colW) to table.right
            }
            return Rect(l, top, r, bottom)
        }

        fun rowTextArea(rect: Rect, row: Int): Rect =
            when (row) {
                0, 2 -> Rect(rect.left, rect.top + topBottomRowInset, rect.right, rect.bottom - topBottomRowInset)
                else -> rect
            }

        fun drawLeft(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val layout = tm.measure(text = text, style = style)
            val x = area.left
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        fun drawCenteredWithStyle(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val layout = tm.measure(text = text, style = style)
            val x = area.left + (area.width - layout.size.width) / 2f
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        /**
         * ✅ Подбираем scale, чтобы text влезал в area (по width/height), бинарным поиском.
         */
        fun fitScale(text: String, area: Rect, baseStyle: TextStyle, minScale: Float): Float {
            if (text.isEmpty()) return 1f

            val baseSize = baseStyle.fontSize
            if (!baseSize.isSp) return 1f

            val maxW = area.width
            val maxH = area.height

            fun measure(scale: Float) =
                tm.measure(text = text, style = baseStyle.copy(fontSize = baseSize * scale))

            // уже влезает
            val baseLayout = measure(1f)
            if (baseLayout.size.width <= maxW && baseLayout.size.height <= maxH) return 1f

            var lo = minScale.coerceIn(0.1f, 1f)
            var hi = 1f
            var best = lo

            repeat(12) {
                val mid = (lo + hi) / 2f
                val l = measure(mid)
                val ok = l.size.width <= maxW && l.size.height <= maxH
                if (ok) {
                    best = mid
                    lo = mid
                } else {
                    hi = mid
                }
            }
            return best
        }

        /**
         * ✅ value уже готовая строка (например "1 000 €")
         * Выравниваем по ПРАВОМУ краю большого прямоугольника,
         * а большой прямоугольник центрируем в ячейке.
         */
        fun drawValue(value: String, cell: Rect) {
            if (value.isEmpty()) return

            val area = cell
            val bigW = area.width * valueRectWidthFraction
            val bigLeft = area.left + (area.width - bigW) / 2f
            val bigRect = Rect(bigLeft, area.top, bigLeft + bigW, area.bottom)

            val layout = tm.measure(text = value, style = valueStyle)
            val x = bigRect.right - layout.size.width
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = valueColor)
        }

        // ---------- Row 0 (headers) with ONE unified font size ----------
        val headerAreaBP = rowTextArea(cellRect(0, 1), 0)
        val headerAreaTie = rowTextArea(cellRect(0, 2), 0)
        val headerAreaPair = rowTextArea(cellRect(0, 3), 0)

        val s1 = fitScale(bankerPlayerLabel, headerAreaBP, labelStyle, headerMinScale)
        val s2 = fitScale(tieLabel, headerAreaTie, labelStyle, headerMinScale)
        val s3 = fitScale(pairLabel, headerAreaPair, labelStyle, headerMinScale)

        val unifiedScale = min(1f, min(s1, min(s2, s3)))
        val unifiedHeaderStyle =
            if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * unifiedScale)
            else labelStyle

        drawCenteredWithStyle(bankerPlayerLabel, headerAreaBP, unifiedHeaderStyle, labelColor)
        drawCenteredWithStyle(tieLabel, headerAreaTie, unifiedHeaderStyle, labelColor)
        drawCenteredWithStyle(pairLabel, headerAreaPair, unifiedHeaderStyle, labelColor)

        // ---------- Row 1 (MIN) ----------
        run {
            drawLeft(minLabel, rowTextArea(cellRect(1, 0), 1), labelStyle, labelColor)
            drawValue(minRowValues.getOrNull(0).orEmpty(), rowTextArea(cellRect(1, 1), 1))
            drawValue(minRowValues.getOrNull(1).orEmpty(), rowTextArea(cellRect(1, 2), 1))
            drawValue(minRowValues.getOrNull(2).orEmpty(), rowTextArea(cellRect(1, 3), 1))
        }

        // ---------- Row 2 (MAX) ----------
        run {
            drawLeft(maxLabel, rowTextArea(cellRect(2, 0), 2), labelStyle, labelColor)
            drawValue(maxRowValues.getOrNull(0).orEmpty(), rowTextArea(cellRect(2, 1), 2))
            drawValue(maxRowValues.getOrNull(1).orEmpty(), rowTextArea(cellRect(2, 2), 2))
            drawValue(maxRowValues.getOrNull(2).orEmpty(), rowTextArea(cellRect(2, 3), 2))
        }
    }
}