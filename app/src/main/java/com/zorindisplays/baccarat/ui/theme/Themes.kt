package com.zorindisplays.baccarat.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.R
import com.zorindisplays.baccarat.model.ColorScheme
import kotlin.random.Random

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
        roadBackground      = Color(0xFFFDFDFD),
        bankerColor         = Color(0xFFC1121F),
        playerColor         = Color(0xFF005aa7),
        tieColor            = Color(0xFF2E7D32),
        naturalColor        = Color(0xFFFFD54F),
        textPrimaryColor    = Color(0xFFFFFFFF),
        textSecondaryColor = Color(0xFF9FA8B5),
        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF),
        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F172A),  // верх
                Color(0xFF0B1220),  // низ чуть темнее
            )
        ),
        backgroundEffect = BackgroundEffect.CLASSIC_LUXURY,
        gridLineColor = Color(0xFF1B2433)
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeIvory(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // 👇 холоднее и чище, без “мёда”
        screenBackground    = Color(0xFFF6F5F0),
        roadBackground      = Color(0xFFFFFEFA),

        // 👇 отличаемся от Beech (у Beech: wine + ink navy)
        bankerColor         = Color(0xFFB01F2E), // enamel crimson
        playerColor         = Color(0xFF1E4E9A), // cobalt ink
        tieColor            = Color(0xFF1F6A52), // cool teal-green

        // 👇 латунь холоднее/светлее
        naturalColor        = Color(0xFFC7A24A),

        // 👇 “печать” более графитовая, не коричневая
        textPrimaryColor    = Color(0xFF111827),
        textSecondaryColor  = Color(0xFF4B5563),

        logoPrimaryColor    = Color(0xFF111827),
        logoSecondaryColor  = Color(0xFFC7A24A),

        // 👇 не тёплая бумага, а “museum white”
        screenBackgroundBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFEFA),
                Color(0xFFF6F5F0),
                Color(0xFFEFEDE6)
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),

        // 👇 сетка более холодная (у Beech она коричневатая)
        gridLineColor = Color(0xFFD8D5CD),
        gridStrokePx = 1f,

        // 👇 новый эффект
        backgroundEffect = BackgroundEffect.IVORY_PAPER,
        labelColor = Color(0xFF2F3A46)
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeRuby(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // ✅ глубокий рубиновый фон
        screenBackground = Color(0xFF5E0B26),
        roadBackground = Color(0xFFFFF7F7),

        // ✅ насыщенные, но читаемые акценты
        bankerColor         = Color(0xFFC1121F), // красный
        playerColor         = Color(0xFF0A4FA3), // синий
        tieColor            = Color(0xFF1F7A63), // изумрудный teal
        naturalColor        = Color(0xFFFFD54F), // золото

        // ✅ текст на тёмном фоне
        textPrimaryColor   = Color(0xFFFFF4F6),
        textSecondaryColor = Color(0xFFFFD6DE),

        // ✅ логотип в «золото + белый»
        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF),

        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF7A0C2E),   // верх — насыщенный рубин
                Color(0xFF5A0A24),   // низ — темнее, винный
            )
        ),
        backgroundEffect = BackgroundEffect.RUBY_VELVET,
        gridLineColor = Color(0xFFFFE4EC).copy(alpha = 0.08f),
        gridStrokePx = 1f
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeEmerald(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground    = Color(0xFF0B3D2E), // глубокий изумруд
        roadBackground      = Color(0xFFF3F6F3),

        bankerColor         = Color(0xFFC1121F),
        playerColor         = Color(0xFF0A4FA3),
        tieColor            = Color(0xFF2E7D32),
        naturalColor        = Color(0xFFFFD54F),

        textPrimaryColor    = Color(0xFFFFFFFF),
        textSecondaryColor = Color(0xFFB7C2BE),

        logoPrimaryColor    = Color(0xFFFFD54F),
        logoSecondaryColor  = Color(0xFFFFFFFF),

        screenBackgroundBrush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF145C46),
                Color(0xFF0B3D2E),
                Color(0xFF072A20)
            )
        ),
        backgroundEffect = BackgroundEffect.EMERALD_FELT,
        gridLineColor = Color(0xFFE6F4EA).copy(alpha = 0.05f),
        gridStrokePx = 1f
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeGold(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground    = Color(0xFF0A0A0B), // premium black
        roadBackground = Color(0xFF121212),
        roadBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF171717),
                Color(0xFF101010)
            )
        ),

        bankerColor         = Color(0xFFC1121F),
        playerColor         = Color(0xFF3B82F6),

        tieColor            = Color(0xFF2E7D32),

        // ✅ главное золото
        naturalColor        = Color(0xFFE6C27A), // matte luxury gold

        textPrimaryColor    = Color(0xFFFFFBEB), // тёплый почти белый
        textSecondaryColor  = Color(0xFFBFA76A), // gold-muted

        logoPrimaryColor    = Color(0xFFE6C27A),
        logoSecondaryColor  = Color(0xFFFFFBEB),

        screenBackgroundBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF000000),
                Color(0xFF0A0A0B),
                Color(0xFF141414)
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),

        backgroundEffect = BackgroundEffect.GOLD_LUXURY,
        gridLineColor = Color(0xFF1F2937), // или близко к screenBackground но не в ноль
        gridStrokePx = 1f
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
    ),
    prediction = PredictionSectionStyleDefaults.dark()
)

fun themeObsidian(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground = Color(0xFF050507),

        roadBackground = Color(0xFF14161A),
        roadBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1A1D22),
                Color(0xFF121419)
            )
        ),

        bankerColor  = Color(0xFFC1121F),
        playerColor  = Color(0xFF3B82F6),
        tieColor     = Color(0xFF2E7D32),

        naturalColor = Color(0xFFE2C17C),  // чуть теплее и светлее

        textPrimaryColor   = Color(0xFFF4F6FA),
        textSecondaryColor = Color(0xFF9AA3AF), // было 7C8796 → чуть чище


        logoPrimaryColor = Color(0xFFE2C17C),
        logoSecondaryColor = Color(0xFFF4F6FA),

        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0C0F14), // верхний “студийный”
                Color(0xFF050507),
                Color(0xFF000000)
            )
        ),

        backgroundEffect = BackgroundEffect.OBSIDIAN_GLASS,

        // 👇 сетка сейчас чуть “плоская”, делаем мягче
        gridLineColor = Color(0xFF2A2F36).copy(alpha = 0.55f),
        gridStrokePx = 1f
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
    ),
    prediction = PredictionSectionStyleDefaults.dark()
)

fun themePorcelain(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // Фарфор (слегка холодный, но не больничный)
        screenBackground = Color(0xFFF4F6FA),
        roadBackground   = Color(0xFFFBFCFE),

        // Акценты “эмаль/чернила” (чуть менее кричащие)
        bankerColor  = Color(0xFF8F1D2D), // deep wine
        playerColor  = Color(0xFF1E3E73), // ink navy
        tieColor     = Color(0xFF1F5B4D), // muted teal/green
        naturalColor = Color(0xFFB8943A), // champagne brass

        // Текст (дороже, чем #000 / #111 на белом)
        textPrimaryColor   = Color(0xFF1F2937), // charcoal
        textSecondaryColor = Color(0xFF6B7280), // slate

        logoPrimaryColor   = Color(0xFF111827),
        logoSecondaryColor = Color(0xFFB8943A),

        // Небольшая тональная глубина фона
        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF4F6FA),
                Color(0xFFEEF2F7)
            )
        ),

        backgroundEffect = BackgroundEffect.PEARL_GLASS,

        // Сетка: чуть заметнее, но мягкая (иначе выглядит “Excel”)
        gridLineColor = Color(0xFFCBD5E1).copy(alpha = 0.55f),
        gridStrokePx = 1f,

        // Лейблы в шапке/панелях
        labelColor = Color(0xFF334155)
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeTitan(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // фон "титан": холодный, но не синий
        screenBackground = Color(0xFFE3E7EE),
        roadBackground   = Color(0xFFFAFBFD), // почти белый "лед"

        // акценты: ink, без неона
        bankerColor = Color(0xFF9F2432),  // deep crimson ink
        playerColor = Color(0xFF1D4F91),  // steel/sapphire
        tieColor    = Color(0xFF1E6B5B),  // cool teal
        naturalColor= Color(0xFFC7A24A),  // champagne (чуть холоднее твоего)

        textPrimaryColor   = Color(0xFF0B1220), // graphite
        textSecondaryColor = Color(0xFF334155),

        logoPrimaryColor   = Color(0xFF0B1220),
        logoSecondaryColor = Color(0xFFC7A24A),

        // лёгкий титан-градиент (без "бумаги")
        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF1F3F7),
                Color(0xFFE3E7EE),
                Color(0xFFD7DDE6)
            )
        ),

        // СЕТКА: приглушаем, иначе "Excel"
        gridLineColor = Color(0xFF64748B).copy(alpha = 0.11f),
        gridStrokePx = 1f,

        backgroundEffect = BackgroundEffect.TITANIUM_BRUSHED,

        // если используется в шапках/лейблах
        labelColor = Color(0xFF223043),

        // (если у тебя есть panel/background token для плашек — см. пункт 3)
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeBeech(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        screenBackground = Color(0xFFF3E6D3),
        roadBackground   = Color(0xFFFFFCF6),

        bankerColor  = Color(0xFF8F1D2D),
        playerColor  = Color(0xFF244F76),
        tieColor     = Color(0xFF275F53),
        naturalColor = Color(0xFFB8943A),

        // ✅ ТЕПЛЕЕ (но не “коричневый текст” в лоб)
        textPrimaryColor   = Color(0xFF2B241B), // warm charcoal
        textSecondaryColor = Color(0xFF5B4A3A), // warm brown-gray

        logoPrimaryColor   = Color(0xFF2B241B),
        logoSecondaryColor = Color(0xFFB8943A),

        screenBackgroundBrush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF7EA),
                Color(0xFFF3E6D3),
                Color(0xFFE9D8C1)
            )
        ),

        gridLineColor = Color(0xFF8B6B4F).copy(alpha = 0.18f),
        gridStrokePx = 1f,

        backgroundEffect = BackgroundEffect.BEECH_WOOD,

        // ✅ лейблы тоже теплее
        labelColor = Color(0xFF3F3327)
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
    ),
    prediction = PredictionSectionStyleDefaults.light()
)

fun themeSilk(): BaccaratThemeTokens = BaccaratThemeTokens(
    colors = BaccaratColors(
        // ✅ розовый шелк: светлый, не “барби”, без кислотности
        screenBackground = Color(0xFFF7EEF3),  // blush porcelain
        roadBackground   = Color(0xFFFFFBFD),  // почти белый

        // акценты (оставляем baccarat-коды читаемыми)
        bankerColor  = Color(0xFFC1121F),
        playerColor  = Color(0xFF0A4FA3),
        tieColor     = Color(0xFF1F7A63),

        // “шампань” под розовый (чуть теплее чем Ivory)
        naturalColor = Color(0xFFD6B26A),

        // текст — графит, чтобы не спорил с розовым
        textPrimaryColor   = Color(0xFF111827),
        textSecondaryColor = Color(0xFF6B7280),

        logoPrimaryColor   = Color(0xFFB01F2E),
        logoSecondaryColor = Color(0xFF111827),

        // ✅ шелковый фон: мягкая диагональная “ткань”
        screenBackgroundBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFF7FB), // холодный хайлайт
                Color(0xFFF7EEF3), // тело
                Color(0xFFEFE1EA)  // низ/угол чуть глубже
            ),
            start = Offset.Zero, // если ругнётся — можно Offset.Zero
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),

        // сетка — очень subtle, иначе будет “таблица”
        gridLineColor = Color(0xFF6B7280).copy(alpha = 0.08f),
        gridStrokePx = 1f,

        backgroundEffect = BackgroundEffect.SILK,

        // лейблы чуть темнее secondary
        labelColor = Color(0xFF374151)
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
    ),
    prediction = PredictionSectionStyleDefaults.silk()
)

fun tokensForScheme(scheme: ColorScheme): BaccaratThemeTokens = when (scheme) {
    ColorScheme.CLASSIC  -> classicTheme()
    ColorScheme.IVORY    -> themeIvory()
    ColorScheme.RUBY     -> themeRuby()
    ColorScheme.EMERALD  -> themeEmerald()
    ColorScheme.GOLD     -> themeGold()
    ColorScheme.OBSIDIAN -> themeObsidian()
    ColorScheme.PORCELAIN -> themePorcelain()
    ColorScheme.TITAN     -> themeTitan()
    ColorScheme.BEECH     -> themeBeech()
    ColorScheme.SILK      -> themeSilk()
}

private enum class NoiseMode { LIGHT, MID, DARK }

private fun generateNoiseBitmap(
    width: Int,
    height: Int,
    alpha: Float,
    seed: Int,
    mode: NoiseMode
): ImageBitmap {
    val r = Random(seed)
    val bmp = ImageBitmap(width, height, ImageBitmapConfig.Argb8888)
    val canvas = Canvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val (minV, maxV) = when (mode) {
        NoiseMode.LIGHT -> 185 to 255
        NoiseMode.MID   -> 160 to 235
        NoiseMode.DARK  -> 120 to 210
    }

    for (y in 0 until height) {
        for (x in 0 until width) {
            val v = r.nextInt(minV, maxV)
            paint.color = Color(v, v, v, (alpha * 255f).toInt().coerceIn(0, 255))
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
        }
    }
    return bmp
}

private fun generateSparkleBitmap(
    width: Int,
    height: Int,
    alpha: Float,
    seed: Int,
    density: Float
): ImageBitmap {
    val r = Random(seed)
    val bmp = ImageBitmap(width, height, ImageBitmapConfig.Argb8888)
    val canvas = Canvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val total = width * height
    val points = (total * density).toInt().coerceAtLeast(1)

    // фон прозрачный (по умолчанию нули)
    repeat(points) {
        val x = r.nextInt(0, width)
        val y = r.nextInt(0, height)

        // часть точек ярче (как “искры”)
        val bright = if (r.nextFloat() < 0.15f) 255 else r.nextInt(210, 250)
        val a = ((alpha * 255f) * if (bright == 255) 1.0f else 0.6f).toInt().coerceIn(0, 255)

        paint.color = Color(bright, bright, bright, a)
        canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)

        // иногда маленький “крестик” 3px
        if (bright == 255 && r.nextFloat() < 0.35f) {
            paint.color = Color(255, 255, 255, (a * 0.7f).toInt())
            if (x + 1 < width) canvas.drawRect(Rect((x + 1).toFloat(), y.toFloat(), x + 2f, y + 1f), paint)
            if (x - 1 >= 0)    canvas.drawRect(Rect((x - 1).toFloat(), y.toFloat(), x.toFloat(), y + 1f), paint)
            if (y + 1 < height) canvas.drawRect(Rect(x.toFloat(), (y + 1).toFloat(), x + 1f, y + 2f), paint)
            if (y - 1 >= 0)    canvas.drawRect(Rect(x.toFloat(), (y - 1).toFloat(), x + 1f, y.toFloat()), paint)
        }
    }
    return bmp
}

private fun generateWeaveBitmap(
    width: Int,
    height: Int,
    alpha: Float,
    seed: Int
): ImageBitmap {
    val r = Random(seed)
    val bmp = ImageBitmap(width, height, ImageBitmapConfig.Argb8888)
    val canvas = Canvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    // “ткань”: диагональные полосы + лёгкий микрошум
    val a = (alpha * 255f).toInt().coerceIn(0, 255)

    for (y in 0 until height) {
        for (x in 0 until width) {
            val diag = (x + y) % 10
            val band = when {
                diag == 0 -> 225
                diag == 1 -> 210
                diag == 2 -> 195
                else -> 180
            }
            val jitter = r.nextInt(-10, 11)
            val v = (band + jitter).coerceIn(140, 240)

            paint.color = Color(v, v, v, a)
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
        }
    }
    return bmp
}

private fun generateBrushedMetalBitmap(
    width: Int,
    height: Int,
    alpha: Float,
    seed: Int
): ImageBitmap {
    val r = Random(seed)
    val bmp = ImageBitmap(width, height, ImageBitmapConfig.Argb8888)
    val canvas = Canvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val a = (alpha * 255f).toInt().coerceIn(0, 255)

    for (y in 0 until height) {
        for (x in 0 until width) {

            // "Brushed" полосы вдоль оси X + небольшой диагональный сдвиг
            val stripe = ((x + (y / 6)) % 24)
            val base = when {
                stripe == 0 -> 235
                stripe == 1 -> 226
                stripe == 2 -> 218
                stripe == 3 -> 212
                else -> 205
            }

            val jitter = r.nextInt(-10, 11)
            val v = (base + jitter).coerceIn(160, 245)

            paint.color = Color(v, v, v, a)
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
        }
    }
    return bmp
}

private fun generateWoodGrainBitmap(
    width: Int,
    height: Int,
    alpha: Float,
    seed: Int
): ImageBitmap {
    val r = Random(seed)
    val bmp = ImageBitmap(width, height, ImageBitmapConfig.Argb8888)
    val canvas = Canvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val a = (alpha * 255f).toInt().coerceIn(0, 255)

    // базовая палитра "бук": тёплый светлый коричневый (в серых значениях делаем текстуру)
    for (y in 0 until height) {
        for (x in 0 until width) {

            // волокна: плавная синусоида + "неровность" от seed
            val t = (x / 18f) + (kotlin.math.sin(y / 22f) * 0.9f)
            val wave = kotlin.math.sin(t) * 18f

            // редкие "кольца"
            val ring = kotlin.math.sin((x + y * 0.35f) / 52f) * 10f

            val jitter = r.nextInt(-6, 7)
            val v = (200 + wave + ring + jitter).toInt().coerceIn(160, 235)

            paint.color = Color(v, v, v, a)
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
        }
    }
    return bmp
}

fun Modifier.classicLuxuryOverlay(
    anchorPx: Offset,
    spotlightAlpha: Float = 0.18f,
    noiseAlpha: Float = 0.040f,
    seed: Int = 1337
): Modifier = this.drawWithCache {
    val spotlight = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = spotlightAlpha),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.95f
    )

    val noiseBmp = generateNoiseBitmap(
        width = 96,
        height = 96,
        alpha = noiseAlpha,
        seed = seed,
        mode = NoiseMode.LIGHT
    )

    onDrawWithContent {
        drawContent()
        drawRect(brush = spotlight)
        drawImage(
            image = noiseBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Overlay,
            alpha = 1f
        )
    }
}

fun Modifier.ivoryMuseumPaperOverlay(
    anchorPx: Offset,
    vignetteAlpha: Float = 0.055f,
    grainAlpha: Float = 0.018f,
    fiberAlpha: Float = 0.020f,
    dustAlpha: Float = 0.010f,
    seed: Int = 2024
): Modifier = this.drawWithCache {

    // 1) холодная виньетка (бумага, не дерево)
    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF111827).copy(alpha = vignetteAlpha) // 👈 graphite edge
        ),
        center = Offset(size.width * 0.55f, size.height * 0.40f),
        radius = size.maxDimension * 0.92f
    )

    // 2) мягкое зерно бумаги (светлое)
    val grainBmp = generateNoiseBitmap(
        width = 160,
        height = 160,
        alpha = grainAlpha,
        seed = seed,
        mode = NoiseMode.LIGHT
    )

    // 3) волокна (очень subtle, почти не видно, но “материал” появляется)
    val fiberBmp = generateWeaveBitmap(
        width = 220,
        height = 220,
        alpha = fiberAlpha,
        seed = seed + 17
    )

    // 4) пыль/крап (чуть затемняет микроточки)
    val dustBmp = generateNoiseBitmap(
        width = 180,
        height = 180,
        alpha = dustAlpha,
        seed = seed + 99,
        mode = NoiseMode.DARK
    )

    // 5) лёгкий “тиснёный” блик (бумага чуть играет)
    val emboss = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.030f),
            Color.Transparent,
            Color(0xFF0F172A).copy(alpha = 0.018f)
        ),
        start = Offset(size.width * -0.2f, size.height * 0.15f),
        end   = Offset(size.width * 1.2f,  size.height * 0.85f)
    )

    onDrawWithContent {
        drawContent()

        drawRect(emboss, blendMode = BlendMode.Softlight)

        drawImage(
            image = fiberBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawImage(
            image = grainBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        // “пыль” лучше работает через Multiply
        drawImage(
            image = dustBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Multiply,
            alpha = 1f
        )

        drawRect(vignette, blendMode = BlendMode.Multiply)
    }
}

fun Modifier.rubyVelvetOverlay(
    anchorPx: Offset,
    glowAlpha: Float = 0.20f,
    sparkleAlpha: Float = 0.10f,
    seed: Int = 777
): Modifier = this.drawWithCache {
    val glowCenter = Offset(anchorPx.x, anchorPx.y + size.height * 0.08f)

    val glow = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFE7EB).copy(alpha = 0.12f), // мягкий розово-белый
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.85f
    )

    val sparkBmp = generateSparkleBitmap(
        width = 128,
        height = 128,
        alpha = sparkleAlpha,
        seed = seed,
        density = 0.006f
    )

    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = 0.18f)
        ),
        center = anchorPx,
        radius = size.maxDimension * 0.9f
    )

    onDrawWithContent {
        drawContent()
        drawRect(brush = glow)
        drawImage(
            image = sparkBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Screen,
            alpha = 1f
        )
        drawRect(vignette)
    }
}

fun Modifier.emeraldFeltOverlay(
    anchorPx: Offset,
    feltAlpha: Float = 0.12f,
    weaveAlpha: Float = 0.055f,
    seed: Int = 31415
): Modifier = this.drawWithCache {
    val feltGlow = Brush.radialGradient(
        colors = listOf(
            Color(0xFF7FE0B8).copy(alpha = feltAlpha),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.95f
    )

    val weaveBmp = generateWeaveBitmap(
        width = 160,
        height = 160,
        alpha = weaveAlpha,
        seed = seed
    )

    onDrawWithContent {
        drawContent()
        drawRect(brush = feltGlow)
        drawImage(
            image = weaveBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Overlay,
            alpha = 1f
        )
    }
}

fun Modifier.goldLuxuryOverlay(
    anchorPx: Offset,
    ambientAlpha: Float = 0.20f,   // общий залив “зала”
    haloAlpha: Float = 0.18f,      // ореол вокруг логотипа
    coreAlpha: Float = 0.16f,      // белое ядро (самое важное)
    topSoftboxAlpha: Float = 0.12f,
    shimmerAlpha: Float = 0.045f,
    seed: Int = 999
): Modifier = this.drawWithCache {

    val c = anchorPx

    // 1) большой тёплый ambient (чтобы не было плоского #000)
    val ambient = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFD48A).copy(alpha = ambientAlpha),
            Color.Transparent
        ),
        center = c,
        radius = size.minDimension * 2.2f   // 👈 ключ: ОЧЕНЬ большой
    )

    // 2) ореол золота
    val halo = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFE6A3).copy(alpha = haloAlpha),
            Color.Transparent
        ),
        center = c,
        radius = size.minDimension * 0.95f
    )

    // 3) белое ядро — даёт “сияние”, а не “желтизну”
    val core = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFFFFF).copy(alpha = coreAlpha),
            Color.Transparent
        ),
        center = c,
        radius = size.minDimension * 0.45f
    )

    // 4) верхний софтбокс (как студийный свет)
    val topSoftbox = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFE6A3).copy(alpha = topSoftboxAlpha),
            Color.Transparent
        ),
        center = Offset(size.width * 0.55f, -size.height * 0.35f),
        radius = size.maxDimension * 1.4f
    )

    val shimmerBmp = generateNoiseBitmap(
        width = 200,
        height = 200,
        alpha = shimmerAlpha,
        seed = seed,
        mode = NoiseMode.LIGHT
    )

    onDrawWithContent {
        // свет под UI
        drawRect(topSoftbox, blendMode = BlendMode.Screen)
        drawRect(ambient, blendMode = BlendMode.Screen)

        drawContent()

        // свет поверх UI (чтобы логотип реально “светил”)
        drawRect(halo, blendMode = BlendMode.Screen)
        drawRect(core, blendMode = BlendMode.Screen)

        drawImage(
            image = shimmerBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )
    }
}

fun Modifier.obsidianGlassOverlay(
    anchorPx: Offset,
    topGlowAlpha: Float = 0.085f,     // чуть сильнее
    sweepAlpha: Float = 0.045f,       // NEW: диагональный отражатель
    noiseAlpha: Float = 0.016f,       // было 0.028f → меньше “грязи”
    vignetteAlpha: Float = 0.16f,     // чуть мягче
    seed: Int = 4242
): Modifier = this.drawWithCache {

    // 1) базовая “глубина”
    val base = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF12151A), // верх чуть светлее
            Color(0xFF06070A),
            Color(0xFF000000)
        )
    )

    // 2) верхний студийный софтбокс (главный блик “стекла”)
    val topGlow = Brush.radialGradient(
        colors = listOf(
            Color(0xFFFFE6B0).copy(alpha = topGlowAlpha),
            Color.Transparent
        ),
        center = Offset(size.width * 0.55f, -size.height * 0.55f),
        radius = size.maxDimension * 1.55f
    )

    // 3) диагональный отражатель (даёт “премиум”)
    val sweep = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = sweepAlpha),
            Color.Transparent
        ),
        start = Offset(size.width * -0.2f, size.height * 0.15f),
        end   = Offset(size.width * 1.2f,  size.height * 0.85f)
    )

    // 4) “лак” — мелкое, тёмное, очень subtle
    val noiseBmp = generateNoiseBitmap(
        width = 200,
        height = 200,
        alpha = noiseAlpha,
        seed = seed,
        mode = NoiseMode.DARK
    )

    // 5) виньетка — собираем края
    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color.Black.copy(alpha = vignetteAlpha)
        ),
        center = Offset(size.width * 0.55f, size.height * 0.45f),
        radius = size.maxDimension * 0.95f
    )

    // 6) локальный блик у логотипа/якоря (очень лёгкий)
    val anchorGlow = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.03f),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.85f
    )

    // 7) тонкий верхний edge (как у лака)
    val topEdge = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.10f),
            Color.Transparent
        ),
        startY = 0f,
        endY = size.height * 0.08f
    )

    onDrawWithContent {
        // фон под контентом
        drawRect(base)
        drawRect(topGlow)
        drawRect(anchorGlow)
        drawRect(topEdge, blendMode = BlendMode.Softlight)

        // UI
        drawContent()

        // отражатель поверх UI (как стекло)
        drawRect(sweep, blendMode = BlendMode.Softlight)

        // микрофактура лака
        drawImage(
            image = noiseBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        // сборка краёв
        drawRect(vignette, blendMode = BlendMode.Multiply)
    }
}

fun Modifier.pearlGlassOverlay(
    anchorPx: Offset,
    bloomAlpha: Float = 0.12f,
    sweepAlpha: Float = 0.045f,
    grainAlpha: Float = 0.020f,
    vignetteAlpha: Float = 0.06f,
    seed: Int = 5150
): Modifier = this.drawWithCache {

    // 1) “студийный” блик около логотипа/якоря
    val bloom = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = bloomAlpha),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.95f
    )

    // 2) мягкий диагональный свет (даёт премиум-объём)
    val sweep = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = sweepAlpha),
            Color.Transparent
        ),
        start = Offset(size.width * -0.1f, size.height * 0.15f),
        end   = Offset(size.width * 1.1f,  size.height * 0.85f)
    )

    // 3) микро-зерно (материал, не “шум”)
    val grainBmp = generateNoiseBitmap(
        width = 160,
        height = 160,
        alpha = grainAlpha,
        seed = seed,
        mode = NoiseMode.LIGHT
    )

    // 4) очень лёгкая виньетка (края “собирает”, выглядит дороже)
    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF0F172A).copy(alpha = vignetteAlpha)
        ),
        center = Offset(size.width * 0.55f, size.height * 0.35f),
        radius = size.maxDimension * 0.95f
    )

    onDrawWithContent {
        drawContent()

        drawRect(bloom)
        drawRect(sweep, blendMode = BlendMode.Softlight)

        drawImage(
            image = grainBmp,
            dstSize = IntSize(
                size.width.toInt().coerceAtLeast(1),
                size.height.toInt().coerceAtLeast(1)
            ),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawRect(vignette, blendMode = BlendMode.Multiply)
    }
}

fun Modifier.titaniumBrushedOverlay(
    anchorPx: Offset,
    topGlowAlpha: Float = 0.15f,   // было 0.10
    sweepAlpha: Float = 0.035f,    // было 0.05 (вниз!)
    metalAlpha: Float = 0.038f,    // было 0.045 (чуть вниз)
    vignetteAlpha: Float = 0.12f,  // было 0.10 (чуть вверх)
    seed: Int = 6060
): Modifier = this.drawWithCache {

    val base = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFEEF1F5),
            Color(0xFFDCE1E8)
        )
    )

    val topGlow = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = topGlowAlpha),
            Color.Transparent
        ),
        center = Offset(size.width * 0.52f, -size.height * 0.45f),
        radius = size.maxDimension * 1.35f
    )

    val sweep = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = sweepAlpha),
            Color.Transparent
        ),
        start = Offset(size.width * -0.2f, size.height * 0.1f),
        end   = Offset(size.width * 1.2f,  size.height * 0.9f)
    )

    val metalBmp = generateBrushedMetalBitmap(
        width = 180,
        height = 180,
        alpha = metalAlpha,
        seed = seed
    )

    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF0F172A).copy(alpha = vignetteAlpha)
        ),
        center = Offset(size.width * 0.55f, size.height * 0.40f),
        radius = size.maxDimension * 0.95f
    )

    val anchorBloom = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.06f),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.85f
    )

    val topEdge = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.12f),
            Color.Transparent
        ),
        startY = 0f,
        endY = size.height * 0.08f
    )

    onDrawWithContent {
        drawRect(base)
        drawRect(topGlow)
        drawRect(anchorBloom)

        drawRect(topEdge, blendMode = BlendMode.Softlight)

        drawContent()

        drawRect(sweep, blendMode = BlendMode.Softlight)

        drawImage(
            image = metalBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawRect(vignette, blendMode = BlendMode.Multiply)
    }
}

fun Modifier.beechWoodOverlay(
    anchorPx: Offset,
    bloomAlpha: Float = 0.10f,
    sweepAlpha: Float = 0.035f,
    grainAlpha: Float = 0.070f,   // было 0.060f
    vignetteAlpha: Float = 0.09f,  // было 0.07f
    seed: Int = 7070
): Modifier = this.drawWithCache {

    val base = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFFBF3),
            Color(0xFFF2E6D3)
        )
    )

    val bloom = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = bloomAlpha),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.95f
    )

    val sweep = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color.White.copy(alpha = sweepAlpha),
            Color.Transparent
        ),
        start = Offset(size.width * -0.1f, size.height * 0.2f),
        end   = Offset(size.width * 1.1f,  size.height * 0.85f)
    )

    val woodBmp = generateWoodGrainBitmap(
        width = 220,
        height = 220,
        alpha = grainAlpha,
        seed = seed
    )

    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF3B2F25).copy(alpha = vignetteAlpha)
        ),
        center = Offset(size.width * 0.55f, size.height * 0.40f),
        radius = size.maxDimension * 0.95f
    )

    val topEdge = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.10f),
            Color.Transparent
        ),
        startY = 0f,
        endY = size.height * 0.07f
    )

    val bottomShade = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF3B2F25).copy(alpha = 0.06f)
        ),
        startY = size.height * 0.8f,
        endY = size.height
    )

    onDrawWithContent {
        drawRect(base)

        drawRect(topEdge, blendMode = BlendMode.Softlight)

        drawContent()

        drawRect(bloom)
        drawRect(sweep, blendMode = BlendMode.Softlight)

        drawImage(
            image = woodBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawRect(vignette, blendMode = BlendMode.Multiply)
        drawRect(bottomShade)
    }
}
fun Modifier.silkOverlay(
    anchorPx: Offset,
    bloomAlpha: Float = 0.12f,     // мягкий блик около anchor
    sweepAlpha: Float = 0.070f,    // “шелковый перелив”
    weaveAlpha: Float = 0.050f,    // ткань
    grainAlpha: Float = 0.010f,    // микро-зерно
    vignetteAlpha: Float = 0.045f,  // сборка краёв
    seed: Int = 9090
): Modifier = this.drawWithCache {

    val bloom = Brush.radialGradient(
        colors = listOf(
            Color.White.copy(alpha = bloomAlpha),
            Color.Transparent
        ),
        center = anchorPx,
        radius = size.minDimension * 0.95f
    )

    val silkSweep = Brush.linearGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFFFFF7FB).copy(alpha = sweepAlpha), // холодный шелковый хайлайт
            Color.Transparent
        ),
        start = Offset(size.width * -0.15f, size.height * 0.20f),
        end   = Offset(size.width * 1.15f,  size.height * 0.85f)
    )

    val weaveBmp = generateWeaveBitmap(
        width = 220,
        height = 220,
        alpha = weaveAlpha,
        seed = seed
    )

    val grainBmp = generateNoiseBitmap(
        width = 160,
        height = 160,
        alpha = grainAlpha,
        seed = seed + 13,
        mode = NoiseMode.LIGHT
    )

    val vignette = Brush.radialGradient(
        colors = listOf(
            Color.Transparent,
            Color(0xFF111827).copy(alpha = vignetteAlpha)
        ),
        center = Offset(size.width * 0.55f, size.height * 0.40f),
        radius = size.maxDimension * 0.95f
    )

    onDrawWithContent {
        drawContent()

        drawRect(bloom)
        drawRect(silkSweep, blendMode = BlendMode.Softlight)

        drawImage(
            image = weaveBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawImage(
            image = grainBmp,
            dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
            blendMode = BlendMode.Softlight,
            alpha = 1f
        )

        drawRect(vignette, blendMode = BlendMode.Multiply)
    }
}

fun Modifier.themeBackgroundOverlay(
    colors: BaccaratColors,
    anchorPx: Offset
): Modifier {
    return when (colors.backgroundEffect) {
        BackgroundEffect.NONE -> this
        BackgroundEffect.CLASSIC_LUXURY -> this.classicLuxuryOverlay(anchorPx)
        BackgroundEffect.IVORY_PAPER -> this.ivoryMuseumPaperOverlay(anchorPx)
        BackgroundEffect.RUBY_VELVET -> this.rubyVelvetOverlay(anchorPx)
        BackgroundEffect.EMERALD_FELT -> this.emeraldFeltOverlay(anchorPx)
        BackgroundEffect.GOLD_LUXURY -> this.goldLuxuryOverlay(anchorPx)
        BackgroundEffect.OBSIDIAN_GLASS -> this.obsidianGlassOverlay(anchorPx)
        BackgroundEffect.PEARL_GLASS -> this.pearlGlassOverlay(anchorPx)
        BackgroundEffect.TITANIUM_BRUSHED -> this.titaniumBrushedOverlay(anchorPx)
        BackgroundEffect.BEECH_WOOD -> this.beechWoodOverlay(anchorPx)
        BackgroundEffect.SILK -> this.silkOverlay(anchorPx)
    }
}


object PredictionSectionStyleDefaults {

    fun light() = PredictionSectionStyle(
        ribbonTopHighlight = 0.12f,
        ribbonBottomShade = 0.14f,
        ribbonWeaveAlpha = 0.060f,
        ribbonWeaveBlend = BlendMode.Overlay,
        ribbonSweepAlpha = 0.05f,
        ribbonStitchAlpha = 0.16f,

        tileShadowAlpha = 0.12f,
        tileBaseLift = -0.02f,          // на светлом можно чуть “приглушить”
        tileHighlightAlpha = 0.14f,
        tileBorderAlpha = 0.18f,
        tileGrainAlpha = 0.026f,

        derivedSymbolScale = 0.72f,
        derivedStrokeScale = 1.00f
    )

    fun dark() = PredictionSectionStyle(
        // На тёмном: меньше “грязной ткани”, больше чистого света
        ribbonTopHighlight = 0.18f,
        ribbonBottomShade = 0.20f,
        ribbonWeaveAlpha = 0.035f,       // 👈 ключ: weave слабее
        ribbonWeaveBlend = BlendMode.Softlight, // 👈 ключ: не Overlay
        ribbonSweepAlpha = 0.08f,
        ribbonStitchAlpha = 0.10f,

        // Плитка должна быть светлее фона + ярче кант
        tileShadowAlpha = 0.18f,
        tileBaseLift = +0.06f,           // 👈 ключ: плитку “поднять” вверх по яркости
        tileHighlightAlpha = 0.20f,
        tileBorderAlpha = 0.22f,
        tileGrainAlpha = 0.018f,         // 👈 меньше зерна, иначе грязь

        derivedSymbolScale = 0.70f,
        derivedStrokeScale = 1.08f       // 👈 на тёмном чуть толще линии
    )

    fun silk() = PredictionSectionStyle(

        // 🎀 RIBBON — сатин + микро-blush
        ribbonTopHighlight = 0.24f,     // было 0.22
        ribbonBottomShade  = 0.11f,     // было 0.12
        ribbonWeaveAlpha   = 0.018f,    // чуть чище
        ribbonWeaveBlend   = BlendMode.Softlight,
        ribbonSweepAlpha   = 0.095f,    // было 0.11 — мягче
        ribbonStitchAlpha  = 0.07f,

        // 🧊 TILE — без изменений
        tileShadowAlpha    = 0.10f,
        tileBaseLift       = +0.04f,
        tileHighlightAlpha = 0.22f,
        tileBorderAlpha    = 0.14f,
        tileGrainAlpha     = 0.008f,

        derivedSymbolScale = 0.72f,
        derivedStrokeScale = 1.02f
    )
}