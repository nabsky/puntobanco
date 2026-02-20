package com.zorindisplays.baccarat.ui.components.sections


import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun LogoSection(
    @DrawableRes logoResId: Int?,
    tint: Color = BaccaratTheme.colors.logoPrimaryColor,
    leftX: Float = 844f,
    topY: Float = 0f,
    widthPx: Float = 418f,
    heightPx: Float = 185f
) {
    if (logoResId == null) return

    val density = LocalDensity.current
    val widthDp: Dp
    val heightDp: Dp
    val offsetXDp: Dp
    val offsetYDp: Dp

    with(density) {
        widthDp = widthPx.toDp()
        heightDp = heightPx.toDp()
        offsetXDp = leftX.toDp()
        offsetYDp = topY.toDp()
    }

    Box(
        modifier = Modifier
            .size(widthDp, heightDp)
            // абсолютное позиционирование от (leftX, topY)
            .absoluteOffsetDp(offsetXDp, offsetYDp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = logoResId),
            colorFilter = ColorFilter.tint(tint),
            contentDescription = null,
            contentScale = ContentScale.Fit
        )
    }
}

/**
 * Мини-хелпер, чтобы не тащить androidx.compose.foundation.layout.absoluteOffset
 * и при этом удобно работать с Dp.
 */
private fun Modifier.absoluteOffsetDp(x: Dp, y: Dp): Modifier =
    this.then(
        androidx.compose.ui.Modifier.offset(x = x, y = y)
    )