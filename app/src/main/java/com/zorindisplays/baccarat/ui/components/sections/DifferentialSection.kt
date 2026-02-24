package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun DifferentialSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    amountText: String = "100000€",
    label: String = LocalStrings.current.maximumTableDifferentialLabel,
    color: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },

    // для classic: насколько можно ужаться
    classicMinScale: Float = 0.65f
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    // базовые стили как было
    val baseLabelStyle = BaccaratTheme.typography.resultTitle.copy(
        color = color,
        fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
    )
    val baseValueStyle = BaccaratTheme.typography.resultValue.copy(
        color = BaccaratTheme.colors.textPrimaryColor,
        fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
    )

    // MODERN — просто рисуем как раньше
    if (layout == UiLayout.MODERN) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(text = label, style = baseLabelStyle)
                Spacer(Modifier.width(pxToDp(12f)))
                BasicText(text = amountText, style = baseValueStyle)
            }
        }
        return
    }

    // CLASSIC — auto-fit
    // Идея: меряем тексты в базовом размере и подбираем scale, чтобы:
    // 1) суммарная ширина (label + gap + value) <= доступная ширина
    // 2) высота строк <= доступной высоты
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()

    @Composable
    fun fitScaleClassic(
        label: String,
        value: String,
        labelStyle: TextStyle,
        valueStyle: TextStyle,
        maxWidthPx: Float,
        maxHeightPx: Float,
        gapPx: Float,
        minScale: Float
    ): Float {
        fun measure(scale: Float): Pair<Int, Int> {
            val ls = if (labelStyle.fontSize.isSp) labelStyle.copy(fontSize = labelStyle.fontSize * scale) else labelStyle
            val vs = if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * scale) else valueStyle
            val l = measurer.measure(label, style = ls)
            val v = measurer.measure(value, style = vs)
            val w = l.size.width + gapPx.toInt() + v.size.width
            val h = maxOf(l.size.height, v.size.height)
            return w to h
        }

        // если и так влезает
        val base = measure(1f)
        if (base.first <= maxWidthPx && base.second <= maxHeightPx) return 1f

        var lo = minScale.coerceIn(0.1f, 1f)
        var hi = 1f
        var best = lo

        repeat(12) {
            val mid = (lo + hi) / 2f
            val (w, h) = measure(mid)
            val ok = w <= maxWidthPx && h <= maxHeightPx
            if (ok) {
                best = mid
                lo = mid
            } else {
                hi = mid
            }
        }
        return best
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
        // Получаем размеры контейнера в px через constraints трюк не нужен —
        // проще использовать BoxWithConstraints, но чтобы не раздувать,
        // применим "известный" подход: берём dp из constraints нельзя тут.
        // Поэтому используем layout-замер через LocalDensity и fixed gap.
    }

    // Более надёжно: BoxWithConstraints даст maxWidth/maxHeight в dp.
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.BottomStart
    ) {
        val gap = 12f // px логика у тебя была такая
        val gapPx = gap

        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        val scale = fitScaleClassic(
            label = label,
            value = amountText,
            labelStyle = baseLabelStyle,
            valueStyle = baseValueStyle,
            maxWidthPx = maxWidthPx,
            maxHeightPx = maxHeightPx,
            gapPx = gapPx,
            minScale = classicMinScale
        )

        val labelStyleScaled =
            if (baseLabelStyle.fontSize.isSp) baseLabelStyle.copy(fontSize = baseLabelStyle.fontSize * scale)
            else baseLabelStyle
        val valueStyleScaled =
            if (baseValueStyle.fontSize.isSp) baseValueStyle.copy(fontSize = baseValueStyle.fontSize * scale)
            else baseValueStyle

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = label,
                style = labelStyleScaled,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )

            Spacer(Modifier.width(with(density) { gapPx.toDp() }))

            // ✅ толкаем amount вправо
            Spacer(Modifier.weight(1f))

            BasicText(
                text = amountText,
                style = valueStyleScaled,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}