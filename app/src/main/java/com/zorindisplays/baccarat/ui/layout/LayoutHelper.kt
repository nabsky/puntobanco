package com.zorindisplays.baccarat.ui.layout

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer

fun Modifier.placeIn(rect: Rect): Modifier =
    this.graphicsLayer {
        translationX = rect.left
        translationY = rect.top
    }

// Если секция умеет принимать размер снаружи:
fun Modifier.sizeIn(rect: Rect): Modifier =
    this.then(placeIn(rect))

fun logoCenterForLayout(layout: UiLayout): Offset {
    val rect = layoutSpec(layout).slots.logo
    return rect.center
}