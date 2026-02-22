package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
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
fun DisclaimerSection(
    startX: Float = 40f,
    startY: Float = 1000f,
    width: Float = 876f,
    height: Float = 68f,
    text: String = LocalStrings.current.disclaimerMalfunctionsVoidAllResults,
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
        BasicText(
            text = text,
            style = BaccaratTheme.typography.resultTitle.copy(
                color = color,
                fontSize = BaccaratTheme.typography.resultTitle.fontSize * 0.8f
            )
        )
    }
}