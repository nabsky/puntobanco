package com.zorindisplays.baccarat.ui.components.sections

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun LogoSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    @DrawableRes logoResId: Int?,
    tint: Color = BaccaratTheme.colors.logoPrimaryColor,
) {
    if (logoResId == null) return

    Box(
        modifier = modifier,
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