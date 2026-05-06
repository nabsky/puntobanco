package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas as UiCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.isUnspecified
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.components.roads.DerivedColor
import com.zorindisplays.baccarat.ui.components.roads.DerivedRoadShape
import com.zorindisplays.baccarat.ui.components.roads.predictAllLogical
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.bankerGlyph
import com.zorindisplays.baccarat.ui.i18n.playerGlyph
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min
import kotlin.random.Random

/**
 * Идея: на тёмных темах делаем “островок света” —
 * плитки предсказаний + круг/подложка под буквы всегда светлые (фарфор/эмаль),
 * а цвет остаётся в лентах и символах.
 */
data class PredictionPanelColors(
    val tileBackground: Color,
    val tileInner: Color,           // чуть светлее/темнее для градиента
    val tileBorder: Color,
    val tileShadow: Color,
    val badgeCircleBackground: Color
)

/** Материалы/настройки рендера */
data class PredictionSectionStyle(
    // Ribbon (fabric)
    val ribbonTopHighlight: Float = 0.12f,
    val ribbonBottomShade: Float = 0.16f,
    val ribbonWeaveAlpha: Float = 0.055f,
    val ribbonWeaveBlend: BlendMode = BlendMode.Overlay,
    val ribbonSweepAlpha: Float = 0.05f,
    val ribbonStitchAlpha: Float = 0.14f,

    // Tile
    val tileCornerRadiusDpDesign: Float = 14f,
    val tileShadowOffsetX: Float = 1.2f,
    val tileShadowOffsetY: Float = 2.0f,
    val tileBorderStroke: Float = 1.1f,
    val tileHighlightAlpha: Float = 0.16f,
    val tileGrainAlpha: Float = 0.018f, // на “фарфоре” зерно должно быть очень слабым

    // Symbols
    val derivedSymbolScale: Float = 0.64f,
    val derivedStrokeScale: Float = 0.82f,

    // ✅ Glyph fitting (tuned to look like the screenshot)
    // How much of the circle diameter the glyph is allowed to occupy.
    val glyphFitPadding: Float = 0.82f,
    // Vertical optical adjustment inside the circle (design px, scaled by S()).
    val glyphBaselineYOffsetDesignPx: Float = 1.8f
)

private fun shade(c: Color, to: Color, t: Float) = lerp(c, to, t.coerceIn(0f, 1f))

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
    val canvas = UiCanvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val (minV, maxV) = when (mode) {
        NoiseMode.LIGHT -> 185 to 255
        NoiseMode.MID -> 160 to 235
        NoiseMode.DARK -> 120 to 210
    }

    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    for (y in 0 until height) {
        for (x in 0 until width) {
            val v = r.nextInt(minV, maxV)
            paint.color = Color(v, v, v, a)
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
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
    val canvas = UiCanvas(bmp)
    val paint = Paint().apply { isAntiAlias = false }

    val a = (alpha * 255f).toInt().coerceIn(0, 255)

    for (y in 0 until height) {
        for (x in 0 until width) {
            val diag = (x + y) % 11
            val band = when {
                diag == 0 -> 235
                diag == 1 -> 222
                diag == 2 -> 210
                diag == 3 -> 198
                else -> 185
            }
            val jitter = r.nextInt(-10, 11)
            val v = (band + jitter).coerceIn(140, 245)
            paint.color = Color(v, v, v, a)
            canvas.drawRect(Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f), paint)
        }
    }
    return bmp
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun PredictionSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    // data
    results: List<GameResult> = emptyList(),

    // absolute position mapping
    sectionTopAbsPx: Float,
    derivedTopYsAbs: List<Float>,

    derivedCellSizePx: Float = 23f,
    derivedRows: Int = 6,

    // geometry
    squareSize: Float = 90f,
    leftSquareTopLeft: Offset = Offset(35f, 11f),
    rightSquareTopLeft: Offset = Offset(149f, 11f),
    circleRadius: Float = 36f,

    ribbonSize: Size = Size(66f, 506f),
    leftRibbonTopLeft: Offset = Offset(47f, 101f),
    rightRibbonTopLeft: Offset = Offset(161f, 101f),
    ribbonNotchHeight: Float = 28f,

    predictionSquareSize: Float = 90f,

    // theme colors
    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    roadBackground: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),
    centerTextYOffset: Float = 2f, // kept for API compatibility (we use style.glyphBaselineYOffsetDesignPx instead)
    glyphMinScale: Float = 0.70f,  // kept for API compatibility
    useChineseSymbols: Boolean = false,

    // enable premium rendering
    premium: Boolean = true,

    // ✅ главная фича: делать панели/плитки светлыми даже на тёмных темах
    forceLightPanels: Boolean = true,

    // ✅ можно подтюнить отдельно per-theme (лучше потом вынести в BaccaratTheme.tokens.predictionPanel)
    panelColors: PredictionPanelColors = PredictionPanelColors(
        // универсальный “фарфор”
        tileBackground = Color(0xFFF3F4F6),
        tileInner = Color(0xFFFFFFFF),
        tileBorder = Color(0xFF9CA3AF).copy(alpha = 0.35f),
        tileShadow = Color(0xFF000000).copy(alpha = 0.30f),
        badgeCircleBackground = Color(0xFFF8FAFC)
    ),

    style: PredictionSectionStyle = PredictionSectionStyle()
) {
    val s = LocalStrings.current
    val density = LocalDensity.current
    val tm = rememberTextMeasurer()

    val predictions = remember(results) {
        val forPlayer = predictAllLogical(results, Winner.PLAYER)
        val forBanker = predictAllLogical(results, Winner.BANKER)
        forPlayer to forBanker
    }

    // design canvas size
    val baseW = 274f
    val baseH = 619f

    BoxWithConstraints(modifier = modifier) {
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }

        val scale = min(wPx / baseW, hPx / baseH)
        val dx = (wPx - baseW * scale) / 2f
        val dy = (hPx - baseH * scale) / 2f

        fun S(x: Float) = x * scale
        fun P(p: Offset) = Offset(dx + S(p.x), dy + S(p.y))

        // ✅ Если у centerTextStyle нет fontSize — задаём разумную базу (она потом будет “fit-to-circle”)
        fun defaultGlyphStyle(): TextStyle {
            val basePxDesign = squareSize * 0.50f // tuned: nice starting size for P/B in 90px tile
            val baseSp = with(density) { basePxDesign.toSp() }
            return centerTextStyle.copy(
                fontSize = if (centerTextStyle.fontSize.isUnspecified) baseSp else centerTextStyle.fontSize,
                textAlign = TextAlign.Center
            )
        }

        // ✅ Подгоняем fontSize так, чтобы текст влез в box (px). Это и делает глифы масштабируемыми.
        fun fitTextStyleToBoxPx(
            text: String,
            base: TextStyle,
            maxW: Float,
            maxH: Float,
            padding: Float
        ): TextStyle {
            val m0 = tm.measure(text = text, style = base)
            val w0 = m0.size.width.toFloat().coerceAtLeast(1f)
            val h0 = m0.size.height.toFloat().coerceAtLeast(1f)
            val k = min((maxW * padding) / w0, (maxH * padding) / h0).coerceIn(0.2f, 6f)

            val fs = base.fontSize
            val newFs = if (fs.isUnspecified) {
                with(density) { (maxH * 0.60f).toSp() }
            } else {
                fs * k
            }
            return base.copy(fontSize = newFs)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {

            fun ribbonPath(topLeft: Offset): Path {
                val tl = P(topLeft)
                val w = S(ribbonSize.width)
                val h = S(ribbonSize.height)

                val l = tl.x
                val t = tl.y
                val r = l + w
                val b = t + h

                val cx = (l + r) / 2f
                val apexY = b - S(ribbonNotchHeight)

                return Path().apply {
                    moveTo(l, t)
                    lineTo(r, t)
                    lineTo(r, b)
                    lineTo(cx, apexY)
                    lineTo(l, b)
                    close()
                }
            }

            fun drawPremiumTopSquareWithCircleAndLetter(
                topLeft: Offset,
                baseColor: Color,
                letter: String
            ) {
                val tl = P(topLeft)
                val sq = S(squareSize)

                val rect = Rect(tl, Size(sq, sq))
                val radius = S(14f)
                val cr = CornerRadius(radius, radius)
                val path = Path().apply { addRoundRect(RoundRect(rect, cr)) }

                // shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.16f),
                    topLeft = Offset(tl.x + S(1.2f), tl.y + S(2.0f)),
                    size = Size(sq, sq),
                    cornerRadius = cr
                )

                // material (subtle)
                val hi = shade(baseColor, Color.White, 0.14f)
                val mid = baseColor
                val sh = shade(baseColor, Color.Black, 0.22f)
                val fill = Brush.linearGradient(
                    colors = listOf(hi, mid, sh),
                    start = Offset(rect.left, rect.top),
                    end = Offset(rect.right, rect.bottom)
                )
                drawRoundRect(brush = fill, topLeft = tl, size = Size(sq, sq), cornerRadius = cr)

                // border
                drawRoundRect(
                    color = shade(baseColor, Color.Black, 0.55f).copy(alpha = 0.18f),
                    topLeft = tl,
                    size = Size(sq, sq),
                    cornerRadius = cr,
                    style = Stroke(width = S(1.1f))
                )

                // top highlight strip
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.12f),
                    topLeft = Offset(tl.x + S(2.0f), tl.y + S(2.0f)),
                    size = Size(sq - S(4.0f), S(12f)),
                    cornerRadius = CornerRadius(S(10f), S(10f))
                )

                // micro grain (очень слабо)
                val grain = generateNoiseBitmap(
                    width = 96,
                    height = 96,
                    alpha = 0.020f,
                    seed = (baseColor.hashCode() xor 0xBADC0DE),
                    mode = NoiseMode.MID
                )
                clipPath(path) {
                    drawImage(
                        image = grain,
                        dstSize = IntSize(sq.toInt().coerceAtLeast(1), sq.toInt().coerceAtLeast(1)),
                        blendMode = BlendMode.Softlight,
                        alpha = 1f
                    )
                }

                // circle (forced light optional)
                val c = rect.center
                val circleR = S(circleRadius)

                val circleBase = if (forceLightPanels) {
                    panelColors.badgeCircleBackground
                } else {
                    shade(roadBackground, Color.Black, 0.02f)
                }
                val circleBrush = Brush.radialGradient(
                    colors = listOf(
                        shade(circleBase, Color.White, 0.20f),
                        circleBase,
                        shade(circleBase, Color.Black, 0.06f)
                    ),
                    center = Offset(c.x - circleR * 0.25f, c.y - circleR * 0.25f),
                    radius = circleR * 1.25f
                )
                drawCircle(brush = circleBrush, radius = circleR, center = c)
                drawCircle(
                    color = Color.Black.copy(alpha = 0.10f),
                    radius = circleR,
                    center = c,
                    style = Stroke(width = S(1.0f))
                )

                // ✅ Glyph (P/B) — fit-to-circle in px => always scales correctly
                val baseGlyph = defaultGlyphStyle().copy(color = baseColor)
                val fitted = fitTextStyleToBoxPx(
                    text = letter,
                    base = baseGlyph,
                    maxW = circleR * 2f,
                    maxH = circleR * 2f,
                    padding = style.glyphFitPadding
                )

                val layoutText = tm.measure(text = letter, style = fitted)
                val x = c.x - layoutText.size.width / 2f
                val ascent = layoutText.firstBaseline
                val descent = layoutText.size.height - layoutText.firstBaseline
                val baselineY = c.y + (ascent - descent) / 2f
                val y = baselineY - layoutText.firstBaseline + S(style.glyphBaselineYOffsetDesignPx)
                drawText(layoutText, topLeft = Offset(x, y))
            }

            fun drawFabricRibbon(topLeft: Offset, baseColor: Color, seed: Int) {
                val path = ribbonPath(topLeft)

                val tl = P(topLeft)
                val h = S(ribbonSize.height)
                val t = tl.y
                val b = t + h

                val topHi = shade(baseColor, Color.White, style.ribbonTopHighlight)
                val mid = baseColor
                val bot = shade(baseColor, Color.Black, style.ribbonBottomShade)

                val fill = Brush.verticalGradient(
                    colors = listOf(topHi, mid, bot),
                    startY = t,
                    endY = b
                )
                drawPath(path = path, brush = fill)

                val weave = generateWeaveBitmap(
                    width = 160,
                    height = 160,
                    alpha = style.ribbonWeaveAlpha,
                    seed = seed
                )
                clipPath(path) {
                    drawImage(
                        image = weave,
                        dstSize = IntSize(
                            size.width.toInt().coerceAtLeast(1),
                            size.height.toInt().coerceAtLeast(1)
                        ),
                        blendMode = style.ribbonWeaveBlend,
                        alpha = 1f
                    )
                }

                // satin sweep (матовый)
                val w = S(ribbonSize.width)
                val l = tl.x
                val r = l + w
                val sweep = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = style.ribbonSweepAlpha),
                        Color.Transparent
                    ),
                    start = Offset(l, t + h * 0.18f),
                    end = Offset(r, t + h * 0.40f)
                )
                clipPath(path) { drawRect(sweep, blendMode = BlendMode.Softlight) }

                // edge stitching
                val stitch = shade(baseColor, Color.Black, 0.55f).copy(alpha = style.ribbonStitchAlpha)
                drawPath(path = path, color = stitch, style = Stroke(width = S(1.0f)))

                // bottom weight
                val bottomVignette = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.14f)),
                    startY = t + h * 0.25f,
                    endY = b
                )
                clipPath(path) { drawRect(bottomVignette, blendMode = BlendMode.Multiply) }
            }

            fun drawDerivedSymbol(
                center: Offset,
                boxSize: Float,
                shape: DerivedRoadShape,
                symbolColor: Color
            ) {
                val base = 23f
                val localScale = (boxSize / base) * style.derivedSymbolScale

                val ringRadius = 8f * localScale
                val ringStrokeWidth = 4.2f * localScale * style.derivedStrokeScale

                when (shape) {
                    DerivedRoadShape.SMALL -> {
                        drawCircle(
                            color = symbolColor,
                            radius = ringRadius,
                            center = center,
                            style = Stroke(width = ringStrokeWidth)
                        )
                    }
                    DerivedRoadShape.BIG_EYE_BOY -> {
                        drawCircle(
                            color = symbolColor,
                            radius = ringRadius + 2.2f * localScale,
                            center = center
                        )
                    }
                    DerivedRoadShape.COCKROACH -> {
                        val comp = ringRadius
                        drawLine(
                            color = symbolColor,
                            start = Offset(center.x - comp, center.y + comp),
                            end = Offset(center.x + comp, center.y - comp),
                            strokeWidth = ringStrokeWidth * 1.10f
                        )
                    }
                }
            }

            fun drawPremiumPredictionTile(
                ribbonTopLeft: Offset,
                centerYLocal: Float,
                prediction: DerivedColor,
                shape: DerivedRoadShape
            ) {
                val box = S(predictionSquareSize)
                val ribbonTL = P(ribbonTopLeft)
                val ribbonW = S(ribbonSize.width)

                val x = ribbonTL.x + (ribbonW - box) / 2f
                val y = dy + S(centerYLocal) - box / 2f

                val radius = S(style.tileCornerRadiusDpDesign)
                val cr = CornerRadius(radius, radius)

                // ✅ “островок света” — всегда светлая плитка, если forceLightPanels
                val base = if (forceLightPanels) panelColors.tileBackground else roadBackground
                val inner = if (forceLightPanels) panelColors.tileInner else shade(roadBackground, Color.White, 0.03f)
                val borderColor = if (forceLightPanels) panelColors.tileBorder else Color.Black.copy(alpha = 0.18f)
                val shadowColor = if (forceLightPanels) panelColors.tileShadow else Color.Black.copy(alpha = 0.14f)

                // shadow
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(x + S(style.tileShadowOffsetX), y + S(style.tileShadowOffsetY)),
                    size = Size(box, box),
                    cornerRadius = cr
                )

                // fill (porcelain/enamel)
                val glass = Brush.linearGradient(
                    colors = listOf(
                        shade(inner, Color.White, 0.10f),
                        base,
                        shade(base, Color.Black, 0.06f)
                    ),
                    start = Offset(x, y),
                    end = Offset(x + box, y + box)
                )
                drawRoundRect(
                    brush = glass,
                    topLeft = Offset(x, y),
                    size = Size(box, box),
                    cornerRadius = cr
                )

                // border
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(x, y),
                    size = Size(box, box),
                    cornerRadius = cr,
                    style = Stroke(width = S(style.tileBorderStroke))
                )

                // top highlight
                drawRoundRect(
                    color = Color.White.copy(alpha = style.tileHighlightAlpha),
                    topLeft = Offset(x + S(1.2f), y + S(1.2f)),
                    size = Size(box - S(2.4f), S(10f)),
                    cornerRadius = CornerRadius(S(10f), S(10f))
                )

                // micro grain (на светлой эмали очень subtle)
                val grain = generateNoiseBitmap(
                    width = 96,
                    height = 96,
                    alpha = style.tileGrainAlpha,
                    seed = (x.toInt() * 31 + y.toInt() * 17) xor 1337,
                    mode = NoiseMode.LIGHT
                )
                val tilePath = Path().apply {
                    addRoundRect(RoundRect(Rect(x, y, x + box, y + box), cr))
                }
                clipPath(tilePath) {
                    drawImage(
                        image = grain,
                        dstSize = IntSize(box.toInt().coerceAtLeast(1), box.toInt().coerceAtLeast(1)),
                        blendMode = BlendMode.Softlight,
                        alpha = 1f
                    )
                }

                // symbol
                val symbolColor = when (prediction) {
                    DerivedColor.RED -> bankerColor
                    DerivedColor.BLUE -> playerColor
                }
                val c = Offset(x + box / 2f, y + box / 2f)
                drawDerivedSymbol(center = c, boxSize = box, shape = shape, symbolColor = symbolColor)
            }

            fun drawFlatPredictionSquare(
                ribbonTopLeft: Offset,
                centerYLocal: Float,
                prediction: DerivedColor,
                shape: DerivedRoadShape
            ) {
                val box = S(predictionSquareSize)
                val ribbonTL = P(ribbonTopLeft)
                val ribbonW = S(ribbonSize.width)

                val x = ribbonTL.x + (ribbonW - box) / 2f
                val y = dy + S(centerYLocal) - box / 2f

                drawRect(color = roadBackground, topLeft = Offset(x, y), size = Size(box, box))

                val symbolColor = when (prediction) {
                    DerivedColor.RED -> bankerColor
                    DerivedColor.BLUE -> playerColor
                }
                val c = Offset(x + box / 2f, y + box / 2f)
                drawDerivedSymbol(center = c, boxSize = box, shape = shape, symbolColor = symbolColor)
            }

            // ===== Draw =====
            val playerLetter = s.playerGlyph(useChineseSymbols)
            val bankerLetter = s.bankerGlyph(useChineseSymbols)

            if (premium) {
                drawPremiumTopSquareWithCircleAndLetter(leftSquareTopLeft, playerColor, playerLetter)
                drawPremiumTopSquareWithCircleAndLetter(rightSquareTopLeft, bankerColor, bankerLetter)
                drawFabricRibbon(leftRibbonTopLeft, playerColor, seed = 9001)
                drawFabricRibbon(rightRibbonTopLeft, bankerColor, seed = 9002)
            } else {
                drawPath(ribbonPath(leftRibbonTopLeft), color = playerColor)
                drawPath(ribbonPath(rightRibbonTopLeft), color = bankerColor)
            }

            // derived centers
            val derivedHeight = derivedRows * derivedCellSizePx
            val centersYLocal: List<Float> = derivedTopYsAbs.map { topAbs ->
                val centerAbs = topAbs + derivedHeight / 2f
                (centerAbs - sectionTopAbsPx)
            }

            val shapes = listOf(
                DerivedRoadShape.BIG_EYE_BOY,
                DerivedRoadShape.SMALL,
                DerivedRoadShape.COCKROACH
            )

            val (playerPred, bankerPred) = predictions
            val playerList = listOf(playerPred.bigEyeBoy, playerPred.smallRoad, playerPred.cockroach)
            val bankerList = listOf(bankerPred.bigEyeBoy, bankerPred.smallRoad, bankerPred.cockroach)

            for (i in 0..2) {
                val cy = centersYLocal.getOrNull(i) ?: continue
                val shape = shapes[i]

                playerList.getOrNull(i)?.let { col ->
                    if (premium) drawPremiumPredictionTile(leftRibbonTopLeft, cy, col, shape)
                    else drawFlatPredictionSquare(leftRibbonTopLeft, cy, col, shape)
                }

                bankerList.getOrNull(i)?.let { col ->
                    if (premium) drawPremiumPredictionTile(rightRibbonTopLeft, cy, col, shape)
                    else drawFlatPredictionSquare(rightRibbonTopLeft, cy, col, shape)
                }
            }
        }
    }
}
