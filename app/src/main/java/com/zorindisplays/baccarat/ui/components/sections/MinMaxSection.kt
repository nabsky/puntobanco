package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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

    // ✅ минимальный масштаб для auto-fit заголовков (включая MIN/MAX слева)
    headerMinScale: Float = 0.72f,

    // ✅ минимальный масштаб для auto-fit значений
    valueMinScale: Float = 0.70f,

    // Стили
    labelStyle: TextStyle = BaccaratTheme.typography.minMaxLabel,
    valueStyle: TextStyle = BaccaratTheme.typography.minMaxValue,

    // Цвета
    labelColor: Color = BaccaratTheme.colors.textSecondaryColor,
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,
) {
    val tm = rememberTextMeasurer()

    Canvas(modifier = Modifier.fillMaxSize()) {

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

        fun drawCentered(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val layout = tm.measure(text = text, style = style)
            val x = area.left + (area.width - layout.size.width) / 2f
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        fun drawLeft(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return

            val layout = tm.measure(text = text, style = style)

            val x = area.left               // ← ключевой момент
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

            val base = measure(1f)
            if (base.size.width <= maxW && base.size.height <= maxH) return 1f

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
         * ✅ value строка (например "1 000 €")
         * Выравниваем по ПРАВОМУ краю bigRect, bigRect центрируем в ячейке.
         */
        fun drawValue(text: String, cellArea: Rect, style: TextStyle) {
            if (text.isEmpty()) return

            val bigW = cellArea.width * valueRectWidthFraction
            val bigLeft = cellArea.left + (cellArea.width - bigW) / 2f
            val bigRect = Rect(bigLeft, cellArea.top, bigLeft + bigW, cellArea.bottom)

            val layout = tm.measure(text = text, style = style)
            val x = bigRect.right - layout.size.width
            val y = cellArea.top + (cellArea.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = valueColor)
        }

        // ---------- Unified headers INCLUDING MIN / MAX ----------
        val areaMin = rowTextArea(cellRect(1, 0), 1)
        val areaMax = rowTextArea(cellRect(2, 0), 2)
        val areaBP = rowTextArea(cellRect(0, 1), 0)
        val areaTie = rowTextArea(cellRect(0, 2), 0)
        val areaPair = rowTextArea(cellRect(0, 3), 0)

        val sMin = fitScale(minLabel, areaMin, labelStyle, headerMinScale)
        val sMax = fitScale(maxLabel, areaMax, labelStyle, headerMinScale)
        val sBP = fitScale(bankerPlayerLabel, areaBP, labelStyle, headerMinScale)
        val sTie = fitScale(tieLabel, areaTie, labelStyle, headerMinScale)
        val sPair = fitScale(pairLabel, areaPair, labelStyle, headerMinScale)

        val unifiedHeaderScale = min(1f, min(sMin, min(sMax, min(sBP, min(sTie, sPair)))))
        val unifiedHeaderStyle =
            if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * unifiedHeaderScale)
            else labelStyle

        // Row 0 headers
        drawCentered(bankerPlayerLabel, areaBP, unifiedHeaderStyle, labelColor)
        drawCentered(tieLabel, areaTie, unifiedHeaderStyle, labelColor)
        drawCentered(pairLabel, areaPair, unifiedHeaderStyle, labelColor)

        // Left column labels (MIN/MAX) styled like headers
        drawLeft(minLabel, areaMin, unifiedHeaderStyle, labelColor)
        drawLeft(maxLabel, areaMax, unifiedHeaderStyle, labelColor)

        // ---------- Unified values across all 6 cells ----------
        fun valueCellArea(row: Int, col: Int): Rect = rowTextArea(cellRect(row, col), row)

        val v11 = minRowValues.getOrNull(0).orEmpty()
        val v12 = minRowValues.getOrNull(1).orEmpty()
        val v13 = minRowValues.getOrNull(2).orEmpty()
        val v21 = maxRowValues.getOrNull(0).orEmpty()
        val v22 = maxRowValues.getOrNull(1).orEmpty()
        val v23 = maxRowValues.getOrNull(2).orEmpty()

        // scale считаем по bigRect внутри ячейки, иначе будет промах
        fun bigRectForValue(cellArea: Rect): Rect {
            val bigW = cellArea.width * valueRectWidthFraction
            val bigLeft = cellArea.left + (cellArea.width - bigW) / 2f
            return Rect(bigLeft, cellArea.top, bigLeft + bigW, cellArea.bottom)
        }

        val a11 = bigRectForValue(valueCellArea(1, 1))
        val a12 = bigRectForValue(valueCellArea(1, 2))
        val a13 = bigRectForValue(valueCellArea(1, 3))
        val a21 = bigRectForValue(valueCellArea(2, 1))
        val a22 = bigRectForValue(valueCellArea(2, 2))
        val a23 = bigRectForValue(valueCellArea(2, 3))

        val vs1 = fitScale(v11, a11, valueStyle, valueMinScale)
        val vs2 = fitScale(v12, a12, valueStyle, valueMinScale)
        val vs3 = fitScale(v13, a13, valueStyle, valueMinScale)
        val vs4 = fitScale(v21, a21, valueStyle, valueMinScale)
        val vs5 = fitScale(v22, a22, valueStyle, valueMinScale)
        val vs6 = fitScale(v23, a23, valueStyle, valueMinScale)

        val unifiedValueScale = min(1f, min(vs1, min(vs2, min(vs3, min(vs4, min(vs5, vs6))))))
        val unifiedValueStyle =
            if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * unifiedValueScale)
            else valueStyle

        // Row 1 values (MIN)
        drawValue(v11, valueCellArea(1, 1), unifiedValueStyle)
        drawValue(v12, valueCellArea(1, 2), unifiedValueStyle)
        drawValue(v13, valueCellArea(1, 3), unifiedValueStyle)

        // Row 2 values (MAX)
        drawValue(v21, valueCellArea(2, 1), unifiedValueStyle)
        drawValue(v22, valueCellArea(2, 2), unifiedValueStyle)
        drawValue(v23, valueCellArea(2, 3), unifiedValueStyle)
    }
}