package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Color
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.roundToInt

@Composable
fun DifferentialSection(
    startX: Float = 1190f,
    startY: Float = 1000f,
    width: Float = 690f,
    height: Float = 68f,

    amountText: String = "100000€",
    label: String = LocalStrings.current.maximumTableDifferentialLabel,
    color: Color = BaccaratTheme.colors.textSecondaryColor
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    Box(
        modifier = Modifier
            .offset { IntOffset(startX.roundToInt(), startY.roundToInt()) }
            .requiredSize(pxToDp(width), pxToDp(height)),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            BasicText(
                text = label,
                style = BaccaratTheme.typography.resultTitle.copy(
                    color = color,
                    fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
                )
            )

            Spacer(Modifier.width(pxToDp(12f)))

            BasicText(
                text = amountText,
                style = BaccaratTheme.typography.resultValue.copy(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
                )
            )
        }
    }
}