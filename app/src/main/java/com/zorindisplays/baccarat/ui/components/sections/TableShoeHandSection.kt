package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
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
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min

@OptIn(ExperimentalTextApi::class)
@Composable
fun TableShoeHandSection(
    modifier: Modifier = Modifier,

    // чтобы иногда рисовать по-разному
    layout: UiLayout,

    topBottomRowInset: Float = 6f,

    tableLabel: String = LocalStrings.current.table,
    shoeLabel: String = LocalStrings.current.shoe,
    handLabel: String = LocalStrings.current.hand,

    tableValue: String = "1",
    shoeValue: String = "0",
    handValue: String = "0",

    labelStyle: TextStyle = BaccaratTheme.typography.tableLabel,
    valueStyle: TextStyle = BaccaratTheme.typography.tableValue,

    labelColor: Color = BaccaratTheme.colors.textSecondaryColor,
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    // ✅ минимальный масштаб заголовков
    headerMinScale: Float = 0.72f,
    // ✅ минимальный масштаб значений
    valueMinScale: Float = 0.70f,

    debugBackgroundColor: Color? = null
) {
    val tm = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (debugBackgroundColor != null) {
            drawRect(color = debugBackgroundColor, topLeft = Offset.Zero, size = size)
        }

        val tableRect = Rect(0f, 0f, w, h)

        // пока одинаково для обоих режимов, но "крючок" оставим
        val topH = when (layout) {
            UiLayout.MODERN -> h / 3f
            UiLayout.CLASSIC -> h / 3f
        }

        val colW = w / 3f

        fun topCell(col: Int): Rect {
            val l = tableRect.left + col * colW
            return Rect(l, tableRect.top, l + colW, tableRect.top + topH)
        }

        fun bottomCell(col: Int): Rect {
            val l = tableRect.left + col * colW
            return Rect(l, tableRect.top + topH, l + colW, tableRect.bottom)
        }

        fun insetTopRow(rect: Rect): Rect =
            Rect(rect.left, rect.top + topBottomRowInset, rect.right, rect.bottom - topBottomRowInset)

        fun drawCentered(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val layout = tm.measure(text = text, style = style)
            val x = area.left + (area.width - layout.size.width) / 2f
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        /**
         * ✅ Подбираем scale, чтобы text влезал в area (по width/height), бинарным поиском.
         * Работает только если fontSize в Sp.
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

        // ---------- HEADERS: unified scale for 3 titles ----------
        val areaTable = insetTopRow(topCell(0))
        val areaShoe = insetTopRow(topCell(1))
        val areaHand = insetTopRow(topCell(2))

        val hs1 = fitScale(tableLabel, areaTable, labelStyle, headerMinScale)
        val hs2 = fitScale(shoeLabel, areaShoe, labelStyle, headerMinScale)
        val hs3 = fitScale(handLabel, areaHand, labelStyle, headerMinScale)

        val unifiedHeaderScale = min(1f, min(hs1, min(hs2, hs3)))
        val unifiedHeaderStyle =
            if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * unifiedHeaderScale)
            else labelStyle

        drawCentered(tableLabel, areaTable, unifiedHeaderStyle, labelColor)
        drawCentered(shoeLabel, areaShoe, unifiedHeaderStyle, labelColor)
        drawCentered(handLabel, areaHand, unifiedHeaderStyle, labelColor)

        // ---------- VALUES: unified scale for 3 values ----------
        val vAreaTable = bottomCell(0)
        val vAreaShoe = bottomCell(1)
        val vAreaHand = bottomCell(2)

        val vs1 = fitScale(tableValue, vAreaTable, valueStyle, valueMinScale)
        val vs2 = fitScale(shoeValue, vAreaShoe, valueStyle, valueMinScale)
        val vs3 = fitScale(handValue, vAreaHand, valueStyle, valueMinScale)

        val unifiedValueScale = min(1f, min(vs1, min(vs2, vs3)))
        val unifiedValueStyle =
            if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * unifiedValueScale)
            else valueStyle

        drawCentered(tableValue, vAreaTable, unifiedValueStyle, valueColor)
        drawCentered(shoeValue, vAreaShoe, unifiedValueStyle, valueColor)
        drawCentered(handValue, vAreaHand, unifiedValueStyle, valueColor)
    }
}