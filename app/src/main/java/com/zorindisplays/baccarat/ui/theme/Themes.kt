package com.zorindisplays.baccarat.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.R
import com.zorindisplays.baccarat.model.ColorScheme

val AppFontFamily = FontFamily(
    Font(R.font.montserrat_bold),
    // fallback для CJK:
    Font(R.font.noto_sans_sc_bold)
)

val BaseTextStyle = TextStyle(
    fontFamily = AppFontFamily
)

fun classicTheme(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground    = Color(0xFF0F172A),
        roadBackground      = Color(0xFFFFFFFF),
        bankerColor         = Color(0xFFC1121F),
        playerColor         = Color(0xFF005aa7),
        tieColor            = Color(0xFF2E7D32),
        naturalColor        = Color(0xFFFFD54F),
        textPrimaryColor    = Color(0xFFFFFFFF),
        textSecondaryColor  = Color(0xFFCCCCCC),
        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF)
    ),
    typography = BaccaratTypography(
        minMaxLabel     = BaseTextStyle.copy(fontSize = 20.sp),
        minMaxValue     = BaseTextStyle.copy(fontSize = 40.sp),
        tableLabel      = BaseTextStyle.copy(fontSize = 20.sp),
        tableValue      = BaseTextStyle.copy(fontSize = 80.sp),
        resultTitle     = BaseTextStyle.copy(fontSize = 20.sp),
        resultValue     = BaseTextStyle.copy(fontSize = 40.sp),
        pairTitle       = BaseTextStyle.copy(fontSize = 20.sp),
        pairValue       = BaseTextStyle.copy(fontSize = 40.sp),
        beadRoadItem    = BaseTextStyle.copy(fontSize = 30.sp),
    )
)

fun themeIvory(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // ✅ совсем другая база: светлая «слоновая кость»
        screenBackground    = Color(0xFFF4F1EA),
        roadBackground      = Color(0xFFFFFFFF),

        // ✅ более мягкие, «премиальные» оттенки
        bankerColor         = Color(0xFFB23A48), // винный / кармин
        playerColor         = Color(0xFF2F5D8C), // стальной синий
        tieColor            = Color(0xFF2F6F5E), // петроль / зелёный-teal
        naturalColor        = Color(0xFFD4AF37), // матовое золото

        // ✅ текст под светлый фон
        textPrimaryColor    = Color(0xFF1F2937), // графит
        textSecondaryColor  = Color(0xFF6B7280), // серый

        // ✅ логотип под светлую тему
        logoPrimaryColor    = Color(0xFF1F2937), // графит
        logoSecondaryColor  = Color(0xFFD4AF37)  // тёплое золото
    ),
    typography = BaccaratTypography(
        minMaxLabel     = BaseTextStyle.copy(fontSize = 20.sp),
        minMaxValue     = BaseTextStyle.copy(fontSize = 40.sp),
        tableLabel      = BaseTextStyle.copy(fontSize = 20.sp),
        tableValue      = BaseTextStyle.copy(fontSize = 80.sp),
        resultTitle     = BaseTextStyle.copy(fontSize = 20.sp),
        resultValue     = BaseTextStyle.copy(fontSize = 40.sp),
        pairTitle       = BaseTextStyle.copy(fontSize = 20.sp),
        pairValue       = BaseTextStyle.copy(fontSize = 40.sp),
        beadRoadItem    = BaseTextStyle.copy(fontSize = 30.sp),
    )
)

fun themeRuby(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // ✅ глубокий рубиновый фон
        screenBackground    = Color(0xFF7A0C2E),
        roadBackground      = Color(0xFFFFFFFF),

        // ✅ насыщенные, но читаемые акценты
        bankerColor         = Color(0xFFC1121F), // красный
        playerColor         = Color(0xFF0A4FA3), // синий
        tieColor            = Color(0xFF1F7A63), // изумрудный teal
        naturalColor        = Color(0xFFFFD54F), // золото

        // ✅ текст на тёмном фоне
        textPrimaryColor    = Color(0xFFFFFFFF),
        textSecondaryColor  = Color(0xFFE5E7EB),

        // ✅ логотип в «золото + белый»
        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF)
    ),
    typography = BaccaratTypography(
        minMaxLabel     = BaseTextStyle.copy(fontSize = 20.sp),
        minMaxValue     = BaseTextStyle.copy(fontSize = 40.sp),
        tableLabel      = BaseTextStyle.copy(fontSize = 20.sp),
        tableValue      = BaseTextStyle.copy(fontSize = 80.sp),
        resultTitle     = BaseTextStyle.copy(fontSize = 20.sp),
        resultValue     = BaseTextStyle.copy(fontSize = 40.sp),
        pairTitle       = BaseTextStyle.copy(fontSize = 20.sp),
        pairValue       = BaseTextStyle.copy(fontSize = 40.sp),
        beadRoadItem    = BaseTextStyle.copy(fontSize = 30.sp),
    )
)

fun themeEmerald(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground    = Color(0xFF0B3D2E), // глубокий изумруд
        roadBackground      = Color(0xFFFFFFFF),

        bankerColor         = Color(0xFFC1121F),
        playerColor         = Color(0xFF0A4FA3),
        tieColor            = Color(0xFF2E7D32),
        naturalColor        = Color(0xFFFFD54F),

        textPrimaryColor    = Color(0xFFFFFFFF),
        textSecondaryColor  = Color(0xFFD1D5DB),

        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF)
    ),
    typography = BaccaratTypography(
        minMaxLabel  = BaseTextStyle.copy(fontSize = 20.sp),
        minMaxValue  = BaseTextStyle.copy(fontSize = 40.sp),
        tableLabel   = BaseTextStyle.copy(fontSize = 20.sp),
        tableValue   = BaseTextStyle.copy(fontSize = 80.sp),
        resultTitle  = BaseTextStyle.copy(fontSize = 20.sp),
        resultValue  = BaseTextStyle.copy(fontSize = 40.sp),
        pairTitle    = BaseTextStyle.copy(fontSize = 20.sp),
        pairValue    = BaseTextStyle.copy(fontSize = 40.sp),
        beadRoadItem = BaseTextStyle.copy(fontSize = 30.sp),
    )
)

fun tokensForScheme(scheme: ColorScheme): BaccaratThemeTokens = when (scheme) {
    ColorScheme.CLASSIC  -> classicTheme()
    ColorScheme.IVORY    -> themeIvory()
    ColorScheme.RUBY     -> themeRuby()
    ColorScheme.EMERALD  -> themeEmerald()
}