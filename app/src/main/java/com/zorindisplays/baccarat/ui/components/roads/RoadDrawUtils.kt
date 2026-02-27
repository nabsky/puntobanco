package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal fun DrawScope.drawPanelRect(
    topLeft: Offset,
    size: Size,
    color: Color,
    brush: Brush?
) {
    if (brush != null) {
        drawRect(brush = brush, topLeft = topLeft, size = size)
    } else {
        drawRect(color = color, topLeft = topLeft, size = size)
    }
}