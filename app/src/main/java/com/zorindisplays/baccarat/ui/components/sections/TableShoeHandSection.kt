package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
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

    labelColor: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    headerMinScale: Float = 0.72f,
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

        val topH = when (layout) {
            UiLayout.MODERN -> h / 3f
            UiLayout.CLASSIC -> h / 3f
            UiLayout.RETRO -> h / 3f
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

        /**
         * scale-to-fit (width & height) if fontSize is Sp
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

        // ---------- areas ----------
        val areaTableTop = insetTopRow(topCell(0))
        val areaShoeTop = insetTopRow(topCell(1))
        val areaHandTop = insetTopRow(topCell(2))

        val areaTableBottom = bottomCell(0)
        val areaShoeBottom = bottomCell(1)
        val areaHandBottom = bottomCell(2)

        // ---------- unified styles ----------
        val hs1 = fitScale(tableLabel, areaTableTop, labelStyle, headerMinScale)
        val hs2 = fitScale(shoeLabel, areaShoeTop, labelStyle, headerMinScale)
        val hs3 = fitScale(handLabel, areaHandTop, labelStyle, headerMinScale)

        val unifiedHeaderScale = min(1f, min(hs1, min(hs2, hs3)))
        val unifiedHeaderStyle =
            if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * unifiedHeaderScale)
            else labelStyle

        val vs1 = fitScale(tableValue, areaTableBottom, valueStyle, valueMinScale)
        val vs2 = fitScale(shoeValue, areaShoeBottom, valueStyle, valueMinScale)
        val vs3 = fitScale(handValue, areaHandBottom, valueStyle, valueMinScale)

        val unifiedValueScale = min(1f, min(vs1, min(vs2, vs3)))
        val unifiedValueStyle =
            if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * unifiedValueScale)
            else valueStyle

        // ---------- helpers ----------
        fun yCentered(area: Rect, layout: androidx.compose.ui.text.TextLayoutResult): Float =
            area.top + (area.height - layout.size.height) / 2f

        fun drawAt(text: String, x: Float, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val l = tm.measure(text = text, style = style)
            val y = yCentered(area, l)
            drawText(l, topLeft = Offset(x, y), color = color)
        }

        fun drawCentered(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val l = tm.measure(text = text, style = style)
            val x = area.left + (area.width - l.size.width) / 2f
            val y = yCentered(area, l)
            drawText(l, topLeft = Offset(x, y), color = color)
        }

        // anchor-left: left edge fixed, return centerX of the text box
        fun anchorLeft(text: String, area: Rect, style: TextStyle, color: Color): Float {
            if (text.isEmpty()) return area.left
            val l = tm.measure(text = text, style = style)
            val x = area.left
            val y = yCentered(area, l)
            drawText(l, topLeft = Offset(x, y), color = color)
            return x + l.size.width / 2f
        }

        // anchor-right: right edge fixed, return centerX of the text box
        fun anchorRight(text: String, area: Rect, style: TextStyle, color: Color): Float {
            if (text.isEmpty()) return area.right
            val l = tm.measure(text = text, style = style)
            val x = area.right - l.size.width
            val y = yCentered(area, l)
            drawText(l, topLeft = Offset(x, y), color = color)
            return x + l.size.width / 2f
        }

        fun centerOnX(text: String, centerX: Float, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val l = tm.measure(text = text, style = style)
            val x = (centerX - l.size.width / 2f)
                .coerceIn(area.left, area.right - l.size.width)
            val y = yCentered(area, l)
            drawText(l, topLeft = Offset(x, y), color = color)
        }

        // ---------- TABLE column (left): dynamic anchor rule ----------
        run {
            val labelL = tm.measure(tableLabel, style = unifiedHeaderStyle)
            val valueL = tm.measure(tableValue, style = unifiedValueStyle)

            if (valueL.size.width > labelL.size.width) {
                // value anchored left; label centered on value
                val valueCenterX = anchorLeft(tableValue, areaTableBottom, unifiedValueStyle, valueColor)
                centerOnX(tableLabel, valueCenterX, areaTableTop, unifiedHeaderStyle, labelColor)
            } else {
                // label anchored left; value centered on label
                val labelCenterX = anchorLeft(tableLabel, areaTableTop, unifiedHeaderStyle, labelColor)
                centerOnX(tableValue, labelCenterX, areaTableBottom, unifiedValueStyle, valueColor)
            }
        }

        // ---------- SHOE column (middle): keep centered ----------
        drawCentered(shoeLabel, areaShoeTop, unifiedHeaderStyle, labelColor)
        drawCentered(shoeValue, areaShoeBottom, unifiedValueStyle, valueColor)

        // ---------- HAND column (right): dynamic anchor rule ----------
        run {
            val labelL = tm.measure(handLabel, style = unifiedHeaderStyle)
            val valueL = tm.measure(handValue, style = unifiedValueStyle)

            if (valueL.size.width > labelL.size.width) {
                // value anchored right; label centered on value
                val valueCenterX = anchorRight(handValue, areaHandBottom, unifiedValueStyle, valueColor)
                centerOnX(handLabel, valueCenterX, areaHandTop, unifiedHeaderStyle, labelColor)
            } else {
                // label anchored right; value centered on label
                val labelCenterX = anchorRight(handLabel, areaHandTop, unifiedHeaderStyle, labelColor)
                centerOnX(handValue, labelCenterX, areaHandBottom, unifiedValueStyle, valueColor)
            }
        }
    }
}