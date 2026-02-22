package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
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

@OptIn(ExperimentalTextApi::class)
@Composable
fun PredictionSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    // входные данные
    results: List<GameResult> = emptyList(),

    // top секции в абсолютных px (slot.top), чтобы перевести derivedTopYsAbs -> local Y
    sectionTopAbsPx: Float,

    // derived-дороги: абсолютные topY на экране (из спеки/вызова)
    derivedTopYsAbs: List<Float>,

    derivedCellSizePx: Float = 23f,
    derivedRows: Int = 6,

    // базовая геометрия (как было)
    squareSize: Float = 90f,
    leftSquareTopLeft: Offset = Offset(35f, 11f),
    rightSquareTopLeft: Offset = Offset(149f, 11f),
    circleRadius: Float = 36f,

    ribbonSize: Size = Size(66f, 506f),
    leftRibbonTopLeft: Offset = Offset(47f, 101f),
    rightRibbonTopLeft: Offset = Offset(161f, 101f),
    ribbonNotchHeight: Float = 28f,

    predictionSquareSize: Float = 90f,

    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    circleColor: Color = BaccaratTheme.colors.roadBackground,
    roadBackground: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),
    centerTextYOffset: Float = 2f,

    // ✅ масштаб шрифта для букв в верхних квадратах
    glyphMinScale: Float = 0.70f,

    useChineseSymbols: Boolean = false
) {
    val s = LocalStrings.current
    val density = LocalDensity.current
    val tm = rememberTextMeasurer()

    // предсказания (B / P) для 3 derived дорог
    val predictions = remember(results) {
        val forBanker = predictAllLogical(results, Winner.BANKER)
        val forPlayer = predictAllLogical(results, Winner.PLAYER)
        forBanker to forPlayer
    }

    // Базовый “дизайн-канвас” (как в старом файле)
    val baseW = 274f
    val baseH = 619f

    BoxWithConstraints(modifier = modifier) {
        val wPx = with(density) { maxWidth.toPx() }
        val hPx = with(density) { maxHeight.toPx() }

        // uniform scale + центрирование
        val scale = min(wPx / baseW, hPx / baseH)
        val dx = (wPx - baseW * scale) / 2f
        val dy = (hPx - baseH * scale) / 2f

        fun S(x: Float) = x * scale
        fun P(p: Offset) = Offset(dx + S(p.x), dy + S(p.y))

        // ✅ стиль букв в верхних квадратах — масштабируем fontSize
        val glyphScale = maxOf(glyphMinScale, scale)
        val glyphStyle =
            if (centerTextStyle.fontSize.isSp) centerTextStyle.copy(fontSize = centerTextStyle.fontSize * glyphScale)
            else centerTextStyle

        Canvas(modifier = Modifier) {

            fun drawSquareWithCircleAndLetter(
                topLeft: Offset,
                squareColor: Color,
                letter: String,
                letterColor: Color
            ) {
                val tl = P(topLeft)
                val sq = S(squareSize)

                drawRect(
                    color = squareColor,
                    topLeft = tl,
                    size = Size(sq, sq)
                )

                val c = Offset(
                    x = tl.x + sq / 2f,
                    y = tl.y + sq / 2f
                )

                drawCircle(
                    color = circleColor,
                    radius = S(circleRadius),
                    center = c
                )

                val layout = tm.measure(
                    text = letter,
                    style = glyphStyle.copy(color = letterColor)
                )

                val x = c.x - layout.size.width / 2f

                val ascent = layout.firstBaseline
                val descent = layout.size.height - layout.firstBaseline
                val baselineY = c.y + (ascent - descent) / 2f
                val y = baselineY - layout.firstBaseline + S(centerTextYOffset)

                drawText(layout, topLeft = Offset(x, y))
            }

            fun drawRibbonWithVBottom(topLeft: Offset, color: Color) {
                val tl = P(topLeft)
                val w = S(ribbonSize.width)
                val h = S(ribbonSize.height)

                val l = tl.x
                val t = tl.y
                val r = l + w
                val b = t + h

                val cx = (l + r) / 2f
                val apexY = b - S(ribbonNotchHeight)

                val path = Path().apply {
                    moveTo(l, t)
                    lineTo(r, t)
                    lineTo(r, b)
                    lineTo(cx, apexY)
                    lineTo(l, b)
                    close()
                }

                drawPath(path = path, color = color)
            }

            fun drawDerivedSymbol(
                center: Offset,
                boxSize: Float,
                shape: DerivedRoadShape,
                symbolColor: Color
            ) {
                // масштаб от 23px (как у derived items)
                val base = 23f
                val localScale = boxSize / base

                val ringRadius = 8f * localScale
                val ringStrokeWidth = 4f * localScale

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
                            radius = ringRadius + 2.5f * localScale,
                            center = center
                        )
                    }

                    DerivedRoadShape.COCKROACH -> {
                        val comp = ringRadius
                        val p1 = Offset(center.x - comp, center.y + comp)
                        val p2 = Offset(center.x + comp, center.y - comp)
                        drawLine(
                            color = symbolColor,
                            start = p1,
                            end = p2,
                            strokeWidth = ringStrokeWidth * 1.2f
                        )
                    }
                }
            }

            fun drawPredictionSquare(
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

                drawRect(
                    color = roadBackground,
                    topLeft = Offset(x, y),
                    size = Size(box, box)
                )

                val symbolColor = when (prediction) {
                    DerivedColor.RED -> bankerColor
                    DerivedColor.BLUE -> playerColor
                }

                val c = Offset(x + box / 2f, y + box / 2f)
                drawDerivedSymbol(center = c, boxSize = box, shape = shape, symbolColor = symbolColor)
            }

            // верхние квадраты: первый символ лейбла (или 庄/闲)
            val bankerLetter = s.bankerGlyph(useChineseSymbols)
            val playerLetter = s.playerGlyph(useChineseSymbols)

            drawSquareWithCircleAndLetter(
                topLeft = leftSquareTopLeft,
                squareColor = bankerColor,
                letter = bankerLetter,
                letterColor = bankerColor
            )
            drawSquareWithCircleAndLetter(
                topLeft = rightSquareTopLeft,
                squareColor = playerColor,
                letter = playerLetter,
                letterColor = playerColor
            )

            // ленты
            drawRibbonWithVBottom(topLeft = leftRibbonTopLeft, color = bankerColor)
            drawRibbonWithVBottom(topLeft = rightRibbonTopLeft, color = playerColor)

            // центры квадратов напротив derived-дорог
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

            val (bankerPred, playerPred) = predictions
            val bankerList = listOf(bankerPred.bigEyeBoy, bankerPred.smallRoad, bankerPred.cockroach)
            val playerList = listOf(playerPred.bigEyeBoy, playerPred.smallRoad, playerPred.cockroach)

            for (i in 0..2) {
                val cy = centersYLocal.getOrNull(i) ?: continue
                val shape = shapes[i]

                bankerList.getOrNull(i)?.let { col ->
                    drawPredictionSquare(
                        ribbonTopLeft = leftRibbonTopLeft,
                        centerYLocal = cy,
                        prediction = col,
                        shape = shape
                    )
                }

                playerList.getOrNull(i)?.let { col ->
                    drawPredictionSquare(
                        ribbonTopLeft = rightRibbonTopLeft,
                        centerYLocal = cy,
                        prediction = col,
                        shape = shape
                    )
                }
            }
        }
    }
}