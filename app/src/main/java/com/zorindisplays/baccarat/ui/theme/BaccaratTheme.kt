package com.zorindisplays.baccarat.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntSize

private val LocalBaccaratTheme = staticCompositionLocalOf<BaccaratThemeTokens> {
    error("BaccaratThemeTokens is not provided")
}

object BaccaratTheme {
    val tokens: BaccaratThemeTokens
        @Composable get() = LocalBaccaratTheme.current

    val colors: BaccaratColors
        @Composable get() = tokens.colors

    val typography: BaccaratTypography
        @Composable get() = tokens.typography

    val prediction: PredictionSectionStyle
        @Composable get() = tokens.prediction
}

@Composable
fun BaccaratThemeProvider(
    tokens: BaccaratThemeTokens = classicTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalBaccaratTheme provides tokens,
        content = content
    )
}

enum class BackgroundEffect {
    NONE,
    CLASSIC_LUXURY,
    IVORY_PAPER,
    RUBY_VELVET,
    EMERALD_FELT,
    GOLD_LUXURY,
    OBSIDIAN_GLASS,
    PEARL_GLASS,
    TITANIUM_BRUSHED,
    BEECH_WOOD,
    SILK
}

@Immutable
data class BaccaratColors(
    val screenBackground: Color,
    val roadBackground: Color,

    val bankerColor: Color,
    val playerColor: Color,
    val tieColor: Color,
    val naturalColor: Color,

    val textPrimaryColor: Color,
    val textSecondaryColor: Color,

    val logoPrimaryColor: Color,
    val logoSecondaryColor: Color,

    val screenBackgroundBrush: Brush?,
    val roadBackgroundBrush: Brush? = null,

    val backgroundEffect: BackgroundEffect = BackgroundEffect.NONE,
    val effectAnchorDesignPx: Offset = Offset(1053f, 93f),
    val effectDesignSize: IntSize = IntSize(1920, 1080),

    val gridLineColor: Color = Color.Unspecified,
    val gridStrokePx: Float = 1f,

    val labelColor: Color = Color.Unspecified
)

@Immutable
data class BaccaratTypography(
    val minMaxLabel: TextStyle,
    val minMaxValue: TextStyle,

    val tableLabel: TextStyle,
    val tableValue: TextStyle,

    val resultTitle: TextStyle,
    val resultValue: TextStyle,

    val pairTitle: TextStyle,
    val pairValue: TextStyle,

    val beadRoadItem: TextStyle,
)

@Immutable
data class BaccaratThemeTokens(
    val colors: BaccaratColors,
    val typography: BaccaratTypography,
    val prediction: PredictionSectionStyle = PredictionSectionStyleDefaults.light()
)
@Immutable
data class PredictionSectionStyle(
    // Лента (ткань)
    val ribbonTopHighlight: Float,
    val ribbonBottomShade: Float,
    val ribbonWeaveAlpha: Float,
    val ribbonWeaveBlend: BlendMode,
    val ribbonSweepAlpha: Float,
    val ribbonStitchAlpha: Float,

    // Плитка предсказаний (эмаль/стекло)
    val tileShadowAlpha: Float,
    val tileBaseLift: Float,     // насколько “поднять” плитку относительно roadBackground (для тёмных +)
    val tileHighlightAlpha: Float,
    val tileBorderAlpha: Float,
    val tileGrainAlpha: Float,

    // Размер/толщина символов
    val derivedSymbolScale: Float,
    val derivedStrokeScale: Float
)