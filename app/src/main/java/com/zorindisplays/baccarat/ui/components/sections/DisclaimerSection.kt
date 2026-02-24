package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min

@Composable
fun DisclaimerSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    text: String = LocalStrings.current.disclaimerMalfunctionsVoidAllResults,
    color: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },

    classicMinScale: Float = 0.55f
) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()

    val baseStyle = BaccaratTheme.typography.resultTitle.copy(
        color = color,
        fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
    )

    // MODERN — вообще ничего не меняем
    if (layout == UiLayout.MODERN) {
        androidx.compose.foundation.layout.Box(
            modifier = modifier,
            contentAlignment = Alignment.CenterStart
        ) {
            BasicText(text = text, style = baseStyle)
        }
        return
    }

    // CLASSIC — auto-fit
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        fun measure(scale: Float): Pair<Float, Float> {
            val style =
                if (baseStyle.fontSize.isSp) baseStyle.copy(fontSize = baseStyle.fontSize * scale)
                else baseStyle

            val layout = measurer.measure(text = text, style = style)
            return layout.size.width.toFloat() to layout.size.height.toFloat()
        }

        val base = measure(1f)
        val scale =
            if (base.first <= maxWidthPx && base.second <= maxHeightPx) {
                1f
            } else {
                var lo = classicMinScale.coerceIn(0.1f, 1f)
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
                best
            }

        val scaledStyle =
            if (baseStyle.fontSize.isSp) baseStyle.copy(fontSize = baseStyle.fontSize * scale)
            else baseStyle

        BasicText(
            text = text,
            style = scaledStyle,
            modifier = Modifier.padding(horizontal = with(density) { 4f.toDp() })
        )
    }
}