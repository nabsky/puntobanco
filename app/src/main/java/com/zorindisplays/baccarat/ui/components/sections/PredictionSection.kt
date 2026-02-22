package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.components.roads.DerivedColor
import com.zorindisplays.baccarat.ui.components.roads.DerivedRoadShape
import com.zorindisplays.baccarat.ui.components.roads.predictAllLogical
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.bankerGlyph
import com.zorindisplays.baccarat.ui.i18n.playerGlyph
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalTextApi::class)
@Composable
fun PredictionSection(
    startX: Float = 916f,
    startY: Float = 461f,
    width: Float = 274f,
    height: Float = 619f,

    // входные данные
    results: List<GameResult> = emptyList(),

    // квадраты сверху
    squareSize: Float = 90f,
    leftSquareTopLeft: Offset = Offset(35f, 11f),
    rightSquareTopLeft: Offset = Offset(149f, 11f),
    circleRadius: Float = 36f,

    // ленты
    ribbonSize: Size = Size(66f, 506f),
    leftRibbonTopLeft: Offset = Offset(47f, 101f),
    rightRibbonTopLeft: Offset = Offset(161f, 101f),
    ribbonNotchHeight: Float = 28f,

    // квадраты предсказаний на ленте
    predictionSquareSize: Float = 90f,

    // где находятся derived-дороги (абсолютные topY из MainScreen) + их высота (rows*cellSize)
    derivedTopYs: List<Float> = listOf(562f, 712f, 862f),
    derivedCellSizePx: Float = 23f,
    derivedRows: Int = 6,

    bankerColor: Color = BaccaratTheme.colors.bankerColor, // RED
    playerColor: Color = BaccaratTheme.colors.playerColor, // BLUE
    circleColor: Color = BaccaratTheme.colors.roadBackground,
    roadBackground: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(textAlign = TextAlign.Center),
    centerTextYOffset: Float = 2f,

    // ✅ NEW: китайские символы для Baccarat (庄/闲/和)
    useChineseSymbols: Boolean = false
) {
    val s = LocalStrings.current
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    val tm = rememberTextMeasurer()

    // предсказания (B / P) для 3 derived дорог
    val predictions = remember(results) {
        val forBanker = predictAllLogical(results, Winner.BANKER)
        val forPlayer = predictAllLogical(results, Winner.PLAYER)
        forBanker to forPlayer
    }

    Canvas(
        modifier = Modifier
            .offset { IntOffset(startX.roundToInt(), startY.roundToInt()) }
            .requiredSize(pxToDp(width), pxToDp(height))
    ) {

        fun drawSquareWithCircleAndLetter(
            topLeft: Offset,
            squareColor: Color,
            letter: String,
            letterColor: Color
        ) {
            drawRect(
                color = squareColor,
                topLeft = topLeft,
                size = Size(squareSize, squareSize)
            )

            val c = Offset(
                x = topLeft.x + squareSize / 2f,
                y = topLeft.y + squareSize / 2f
            )

            drawCircle(
                color = circleColor,
                radius = circleRadius,
                center = c
            )

            val layout = tm.measure(
                text = letter,
                style = centerTextStyle.copy(color = letterColor)
            )

            val x = c.x - layout.size.width / 2f

            val ascent = layout.firstBaseline
            val descent = layout.size.height - layout.firstBaseline
            val baselineY = c.y + (ascent - descent) / 2f
            val y = baselineY - layout.firstBaseline + centerTextYOffset

            drawText(layout, topLeft = Offset(x, y))
        }

        fun drawRibbonWithVBottom(topLeft: Offset, color: Color) {
            val l = topLeft.x
            val t = topLeft.y
            val r = l + ribbonSize.width
            val b = t + ribbonSize.height

            val cx = (l + r) / 2f
            val apexY = b - ribbonNotchHeight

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
            val scale = boxSize / base

            val ringRadius = 8f * scale
            val ringStrokeWidth = 4f * scale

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
                        radius = ringRadius + 2.5f * scale,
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
            centerY: Float,
            prediction: DerivedColor,
            shape: DerivedRoadShape
        ) {
            val box = predictionSquareSize

            val x = ribbonTopLeft.x + (ribbonSize.width - box) / 2f
            val y = centerY - box / 2f

            // квадрат фоном дороги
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

        // ✅ верхние квадраты: первый символ лейбла (или 庄/闲)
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
        val centersYLocal: List<Float> = derivedTopYs.map { topAbs ->
            val centerAbs = topAbs + derivedHeight / 2f
            centerAbs - startY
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
                    centerY = cy,
                    prediction = col,
                    shape = shape
                )
            }

            playerList.getOrNull(i)?.let { col ->
                drawPredictionSquare(
                    ribbonTopLeft = rightRibbonTopLeft,
                    centerY = cy,
                    prediction = col,
                    shape = shape
                )
            }
        }
    }
}