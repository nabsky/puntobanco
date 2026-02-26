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
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalTextApi::class)
@Composable
fun MinMaxSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    topBottomRowInset: Float = 6f,

    // Заголовки
    minLabel: String = LocalStrings.current.min,
    maxLabel: String = LocalStrings.current.max,
    bankerPlayerLabel: String = LocalStrings.current.bankerPlayer,
    tieLabel: String = LocalStrings.current.tie,
    pairLabel: String = LocalStrings.current.pair,

    // Значения
    minRowValues: List<String>,
    maxRowValues: List<String>,

    valueRectWidthFraction: Float = 0.72f,

    // auto-fit
    headerMinScale: Float = 0.72f,
    valueMinScale: Float = 0.70f,

    // Стили
    labelStyle: TextStyle = BaccaratTheme.typography.minMaxLabel,
    valueStyle: TextStyle = BaccaratTheme.typography.minMaxValue,

    // Цвета
    labelColor: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    debugBackgroundColor: Color? = null
) {
    val tm = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        if (debugBackgroundColor != null) {
            drawRect(color = debugBackgroundColor, topLeft = Offset.Zero, size = size)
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
            val x = area.left
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        fun drawRight(text: String, area: Rect, style: TextStyle, color: Color) {
            if (text.isEmpty()) return
            val layout = tm.measure(text = text, style = style)
            val x = area.right - layout.size.width
            val y = area.top + (area.height - layout.size.height) / 2f
            drawText(layout, topLeft = Offset(x, y), color = color)
        }

        fun rowTextArea(rect: Rect, row: Int): Rect =
            when (row) {
                0, 2 -> Rect(rect.left, rect.top + topBottomRowInset, rect.right, rect.bottom - topBottomRowInset)
                else -> rect
            }

        /**
         * scale чтобы влезло (width/height), бинарный поиск.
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
         * MODERN: твоя старая таблица (MIN/MAX слева + 3 колонки значений)
         */
        fun drawModern() {
            val table = Rect(0f, 0f, size.width, size.height)

            // сохраняем поведение: левый узкий столбец + 3 колонки
            // (раньше leftColWidth=120 по дефолту) — теперь делаем пропорцией, чтобы работало при любом rect
            val leftColWidth = (table.width * 0.15f).coerceIn(80f, table.width * 0.30f)

            val col0W = leftColWidth.coerceIn(0f, table.width)
            val dynW = max(0f, table.width - col0W)
            val colW = dynW / 3f
            val rowH = table.height / 3f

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

            // headers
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

            drawCentered(bankerPlayerLabel, areaBP, unifiedHeaderStyle, labelColor)
            drawCentered(tieLabel, areaTie, unifiedHeaderStyle, labelColor)
            drawCentered(pairLabel, areaPair, unifiedHeaderStyle, labelColor)
            drawLeft(minLabel, areaMin, unifiedHeaderStyle, labelColor)
            drawLeft(maxLabel, areaMax, unifiedHeaderStyle, labelColor)

            // values
            fun valueCellArea(row: Int, col: Int): Rect = rowTextArea(cellRect(row, col), row)

            val v11 = minRowValues.getOrNull(0).orEmpty()
            val v12 = minRowValues.getOrNull(1).orEmpty()
            val v13 = minRowValues.getOrNull(2).orEmpty()
            val v21 = maxRowValues.getOrNull(0).orEmpty()
            val v22 = maxRowValues.getOrNull(1).orEmpty()
            val v23 = maxRowValues.getOrNull(2).orEmpty()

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

            drawValue(v11, valueCellArea(1, 1), unifiedValueStyle)
            drawValue(v12, valueCellArea(1, 2), unifiedValueStyle)
            drawValue(v13, valueCellArea(1, 3), unifiedValueStyle)
            drawValue(v21, valueCellArea(2, 1), unifiedValueStyle)
            drawValue(v22, valueCellArea(2, 2), unifiedValueStyle)
            drawValue(v23, valueCellArea(2, 3), unifiedValueStyle)
        }

        /**
         * CLASSIC: 2 колонки, 6 строк:
         * - левый столбец: MIN / BP (2 строки), MAX / BP (2 строки), TIE (1), PAIR (1) — итого 6
         * - правый столбец: значения по правому краю (6 строк)
         */
        fun drawClassic() {
            val table = Rect(0f, 0f, size.width, size.height)

            // 3 блока: BP / TIE / PAIR
            val blocks = 3
            val blockH = table.height / blocks.toFloat()

            // ширина левого столбца
            val leftW = (table.width * 0.58f).coerceIn(table.width * 0.45f, table.width * 0.75f)

            fun blockRect(i: Int): Rect {
                val top = table.top + i * blockH
                return Rect(table.left, top, table.right, top + blockH)
            }

            fun leftBlock(i: Int): Rect {
                val b = blockRect(i)
                return Rect(b.left, b.top, b.left + leftW, b.bottom)
            }

            fun rightBlock(i: Int): Rect {
                val b = blockRect(i)
                return Rect(b.left + leftW, b.top, b.right, b.bottom)
            }

            fun splitRows(area: Rect, rows: Int): List<Rect> {
                val h = area.height / rows.toFloat()
                return List(rows) { idx ->
                    val top = area.top + idx * h
                    Rect(area.left, top, area.right, top + h)
                }
            }

            fun inset(rect: Rect, isEdge: Boolean): Rect =
                if (!isEdge) rect else Rect(rect.left, rect.top + topBottomRowInset, rect.right, rect.bottom - topBottomRowInset)

            // values
            val vMinBP = minRowValues.getOrNull(0).orEmpty()
            val vMinTie = minRowValues.getOrNull(1).orEmpty()
            val vMinPair = minRowValues.getOrNull(2).orEmpty()

            val vMaxBP = maxRowValues.getOrNull(0).orEmpty()
            val vMaxTie = maxRowValues.getOrNull(1).orEmpty()
            val vMaxPair = maxRowValues.getOrNull(2).orEmpty()

            // --- areas ---
            // block 0: BP
            val l0 = splitRows(leftBlock(0), 3)   // title/min/max
            val r0 = splitRows(rightBlock(0), 2)  // min/max

            // block 1: TIE
            val l1 = splitRows(leftBlock(1), 3)
            val r1 = splitRows(rightBlock(1), 2)

            // block 2: PAIR
            val l2 = splitRows(leftBlock(2), 3)
            val r2 = splitRows(rightBlock(2), 2)

            // inset только у самых верхних/нижних строк секции (чтобы не “липло” к краям)
            fun iLeft(blockIdx: Int, rowIdx: Int, rect: Rect): Rect {
                val isTopEdge = blockIdx == 0 && rowIdx == 0
                val isBottomEdge = blockIdx == 2 && rowIdx == 2
                return inset(rect, isTopEdge || isBottomEdge)
            }
            fun iRight(blockIdx: Int, rowIdx: Int, rect: Rect): Rect {
                val isTopEdge = blockIdx == 0 && rowIdx == 0
                val isBottomEdge = blockIdx == 2 && rowIdx == 1
                return inset(rect, isTopEdge || isBottomEdge)
            }

            val lBpTitle = iLeft(0, 0, l0[0]); val lBpMin = iLeft(0, 1, l0[1]); val lBpMax = iLeft(0, 2, l0[2])
            val lTieTitle = iLeft(1, 0, l1[0]); val lTieMin = iLeft(1, 1, l1[1]); val lTieMax = iLeft(1, 2, l1[2])
            val lPairTitle = iLeft(2, 0, l2[0]); val lPairMin = iLeft(2, 1, l2[1]); val lPairMax = iLeft(2, 2, l2[2])

            val rBpMin = iRight(0, 0, r0[0]); val rBpMax = iRight(0, 1, r0[1])
            val rTieMin = iRight(1, 0, r1[0]); val rTieMax = iRight(1, 1, r1[1])
            val rPairMin = iRight(2, 0, r2[0]); val rPairMax = iRight(2, 1, r2[1])

            // unified header scale across all left texts
            val hs1 = fitScale(bankerPlayerLabel, lBpTitle, labelStyle, headerMinScale)
            val hs2 = fitScale(minLabel,          lBpMin,   labelStyle, headerMinScale)
            val hs3 = fitScale(maxLabel,          lBpMax,   labelStyle, headerMinScale)

            val hs4 = fitScale(tieLabel,          lTieTitle, labelStyle, headerMinScale)
            val hs5 = fitScale(minLabel,          lTieMin,   labelStyle, headerMinScale)
            val hs6 = fitScale(maxLabel,          lTieMax,   labelStyle, headerMinScale)

            val hs7 = fitScale(pairLabel,         lPairTitle, labelStyle, headerMinScale)
            val hs8 = fitScale(minLabel,          lPairMin,   labelStyle, headerMinScale)
            val hs9 = fitScale(maxLabel,          lPairMax,   labelStyle, headerMinScale)

            val unifiedHeaderScale = min(
                1f,
                min(hs1, min(hs2, min(hs3, min(hs4, min(hs5, min(hs6, min(hs7, min(hs8, hs9))))))))
            )
            val unifiedHeaderStyle =
                if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * unifiedHeaderScale)
                else labelStyle

            drawLeft(bankerPlayerLabel, lBpTitle, unifiedHeaderStyle, labelColor)
            drawLeft(minLabel,          lBpMin,   unifiedHeaderStyle, labelColor)
            drawLeft(maxLabel,          lBpMax,   unifiedHeaderStyle, labelColor)

            drawLeft(tieLabel,          lTieTitle, unifiedHeaderStyle, labelColor)
            drawLeft(minLabel,          lTieMin,   unifiedHeaderStyle, labelColor)
            drawLeft(maxLabel,          lTieMax,   unifiedHeaderStyle, labelColor)

            drawLeft(pairLabel,         lPairTitle, unifiedHeaderStyle, labelColor)
            drawLeft(minLabel,          lPairMin,   unifiedHeaderStyle, labelColor)
            drawLeft(maxLabel,          lPairMax,   unifiedHeaderStyle, labelColor)

            // unified value scale across all right values
            val vs1 = fitScale(vMinBP,   rBpMin,   valueStyle, valueMinScale)
            val vs2 = fitScale(vMaxBP,   rBpMax,   valueStyle, valueMinScale)
            val vs3 = fitScale(vMinTie,  rTieMin,  valueStyle, valueMinScale)
            val vs4 = fitScale(vMaxTie,  rTieMax,  valueStyle, valueMinScale)
            val vs5 = fitScale(vMinPair, rPairMin, valueStyle, valueMinScale)
            val vs6 = fitScale(vMaxPair, rPairMax, valueStyle, valueMinScale)

            val unifiedValueScale = min(1f, min(vs1, min(vs2, min(vs3, min(vs4, min(vs5, vs6))))))
            val unifiedValueStyle =
                if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * unifiedValueScale)
                else valueStyle

            drawRight(vMinBP,   rBpMin,   unifiedValueStyle, valueColor)
            drawRight(vMaxBP,   rBpMax,   unifiedValueStyle, valueColor)
            drawRight(vMinTie,  rTieMin,  unifiedValueStyle, valueColor)
            drawRight(vMaxTie,  rTieMax,  unifiedValueStyle, valueColor)
            drawRight(vMinPair, rPairMin, unifiedValueStyle, valueColor)
            drawRight(vMaxPair, rPairMax, unifiedValueStyle, valueColor)
        }

        when (layout) {
            UiLayout.MODERN -> drawModern()
            UiLayout.CLASSIC -> drawClassic()
            UiLayout.RETRO -> drawModern()
        }
    }
}