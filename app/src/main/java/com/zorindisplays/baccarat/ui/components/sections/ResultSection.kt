package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.zorindisplays.baccarat.ui.components.roads.BeadResult
import com.zorindisplays.baccarat.ui.components.roads.BeadRoadItem
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ResultSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    bankerScore: Int = 0,
    tieScore: Int = 0,
    playerScore: Int = 0,

    iconTextGapPx: Float = 10f,
    beadCellSizePx: Float = 73f,

    // colors
    labelColor: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    bankerTitle: String = LocalStrings.current.banker,
    playerTitle: String = LocalStrings.current.player,
    tieTitle: String = LocalStrings.current.tie,

    useChineseSymbols: Boolean = false,

    // classic: min scale for value auto-fit
    classicValueMinScale: Float = 0.65f,
    markDiameterRatio: Float = 1f,
    markStrokeRatio: Float = 25f / 690f,
    markTextRatio: Float = 240f / 690f,
    markTextYOffsetRatio: Float = 20f / 690f,
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    val titleStyle = BaccaratTheme.typography.resultTitle.copy(color = labelColor)
    val valueStyle = BaccaratTheme.typography.resultValue.copy(color = valueColor)

    if (layout == UiLayout.MODERN) {
        // --- MODERN: 3 columns, like before ---
        Row(
            modifier = modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModernResultSlot(
                title = bankerTitle,
                score = bankerScore,
                result = BeadResult.BANKER,
                beadSizePx = beadCellSizePx,
                gapPx = iconTextGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            ModernResultSlot(
                title = tieTitle,
                score = tieScore,
                result = BeadResult.TIE,
                beadSizePx = beadCellSizePx,
                gapPx = iconTextGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            ModernResultSlot(
                title = playerTitle,
                score = playerScore,
                result = BeadResult.PLAYER,
                beadSizePx = beadCellSizePx,
                gapPx = iconTextGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )
        }
        return
    }

    // --- CLASSIC: 3 rows (BANKER, PLAYER, TIE). Must fit in height. ---
    val measurer = rememberTextMeasurer()

    fun fitScale(
        text: String,
        maxWidthPx: Float,
        maxHeightPx: Float,
        baseStyle: TextStyle,
        minScale: Float
    ): Float {
        if (text.isEmpty()) return 1f
        val baseSize = baseStyle.fontSize
        if (!baseSize.isSp) return 1f

        fun measure(scale: Float) =
            measurer.measure(text = text, style = baseStyle.copy(fontSize = baseSize * scale))

        val base = measure(1f)
        if (base.size.width <= maxWidthPx && base.size.height <= maxHeightPx) return 1f

        var lo = minScale.coerceIn(0.1f, 1f)
        var hi = 1f
        var best = lo
        repeat(12) {
            val mid = (lo + hi) / 2f
            val l = measure(mid)
            val ok = l.size.width <= maxWidthPx && l.size.height <= maxHeightPx
            if (ok) {
                best = mid
                lo = mid
            } else {
                hi = mid
            }
        }
        return best
    }

    // чтобы гарантированно влезли 3 строки — считаем row height от constraints
    BoxWithConstraints(modifier = modifier) {
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val rowHPx = maxHeightPx / 3f

        // bead не должен быть выше строки
        val classicBeadPx = min(beadCellSizePx, rowHPx).coerceAtLeast(1f)

        // gap можно чуть уменьшить пропорционально (чтобы не съедал место)
        val classicGapPx = min(iconTextGapPx, classicBeadPx * 0.18f)

        val rowH = with(density) { rowHPx.toDp() }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // порядок: BANKER, PLAYER, TIE
            ClassicResultRow(
                modifier = Modifier.height(rowH),
                title = bankerTitle,
                scoreText = bankerScore.toString(),
                result = BeadResult.BANKER,
                beadSizePx = classicBeadPx,
                gapPx = classicGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                fitScale = { text, wPx, hPx ->
                    fitScale(text, wPx, hPx, valueStyle, classicValueMinScale)
                },
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            ClassicResultRow(
                modifier = Modifier.height(rowH),
                title = playerTitle,
                scoreText = playerScore.toString(),
                result = BeadResult.PLAYER,
                beadSizePx = classicBeadPx,
                gapPx = classicGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                fitScale = { text, wPx, hPx ->
                    fitScale(text, wPx, hPx, valueStyle, classicValueMinScale)
                },
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            ClassicResultRow(
                modifier = Modifier.height(rowH),
                title = tieTitle,
                scoreText = tieScore.toString(),
                result = BeadResult.TIE,
                beadSizePx = classicBeadPx,
                gapPx = classicGapPx,
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                useChineseSymbols = useChineseSymbols,
                fitScale = { text, wPx, hPx ->
                    fitScale(text, wPx, hPx, valueStyle, classicValueMinScale)
                },
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )
        }
    }
}

@Composable
private fun RowScope.ModernResultSlot(
    title: String,
    score: Int,
    result: BeadResult,
    beadSizePx: Float,
    gapPx: Float,
    titleStyle: TextStyle,
    valueStyle: TextStyle,
    useChineseSymbols: Boolean,
    markDiameterRatio: Float,
    markStrokeRatio: Float,
    markTextRatio: Float,
    markTextYOffsetRatio: Float,
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    Box(
        modifier = Modifier.weight(1f),
        contentAlignment = when (result) {
            BeadResult.BANKER -> Alignment.CenterStart
            BeadResult.PLAYER -> Alignment.CenterEnd
            else -> Alignment.Center
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            BeadRoadItem(
                modifier = Modifier.size(pxToDp(beadSizePx)),
                result = result,
                isBankerPair = false,
                isPlayerPair = false,
                isNatural = false,
                resultScore = null,
                showPairs = false,
                showNatural = false,
                useChineseSymbols = useChineseSymbols,
                markDiameterRatio = markDiameterRatio,
                markStrokeRatio = markStrokeRatio,
                markTextRatio = markTextRatio,
                markTextYOffsetRatio = markTextYOffsetRatio,
            )

            Spacer(Modifier.width(pxToDp(gapPx)))

            // title top, value bottom
            PinnedTopBottomText(
                modifier = Modifier.height(pxToDp(beadSizePx)),
                topText = title,
                bottomText = score.toString(),
                titleStyle = titleStyle,
                valueStyle = valueStyle,
                titleYOffsetPx = -12f,
                valueYOffsetPx = 8f,
            )
        }
    }
}

@Composable
private fun ClassicResultRow(
    modifier: Modifier,
    title: String,
    scoreText: String,
    result: BeadResult,
    beadSizePx: Float,
    gapPx: Float,
    titleStyle: TextStyle,
    valueStyle: TextStyle,
    useChineseSymbols: Boolean,
    fitScale: (String, Float, Float) -> Float,
    markDiameterRatio: Float,
    markStrokeRatio: Float,
    markTextRatio: Float,
    markTextYOffsetRatio: Float,
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BeadRoadItem(
            modifier = Modifier.size(pxToDp(beadSizePx)),
            result = result,
            isBankerPair = false,
            isPlayerPair = false,
            isNatural = false,
            resultScore = null,
            showPairs = false,
            showNatural = false,
            useChineseSymbols = useChineseSymbols,
            markDiameterRatio = markDiameterRatio,
            markStrokeRatio = markStrokeRatio,
            markTextRatio = markTextRatio,
            markTextYOffsetRatio = markTextYOffsetRatio,
        )

        Spacer(Modifier.width(pxToDp(gapPx)))

        BasicText(
            text = title,
            style = titleStyle,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )

        // ✅ right area takes remaining width, so constraints are non-zero
        BoxWithConstraints(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            val maxW = with(density) { maxWidth.toPx() }
            val maxH = with(density) { maxHeight.toPx() }

            val scale = fitScale(scoreText, maxW, maxH)
            val scaledStyle =
                if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * scale)
                else valueStyle

            BasicText(
                text = scoreText,
                style = scaledStyle,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun PinnedTopBottomText(
    modifier: Modifier,
    topText: String,
    bottomText: String,
    titleStyle: TextStyle,
    valueStyle: TextStyle,
    titleYOffsetPx: Float,
    valueYOffsetPx: Float,
) {
    androidx.compose.ui.layout.Layout(
        modifier = modifier,
        content = {
            BasicText(text = topText, style = titleStyle)
            BasicText(text = bottomText, style = valueStyle)
        }
    ) { measurables, constraints ->

        val title = measurables[0].measure(constraints.copy(minHeight = 0))
        val value = measurables[1].measure(constraints.copy(minHeight = 0))

        val w = maxOf(title.width, value.width)
        val h = constraints.maxHeight

        layout(w, h) {
            val titleY = titleYOffsetPx.roundToInt()
            val valueY = h - value.height + valueYOffsetPx.roundToInt()

            title.placeRelative(0, titleY)
            value.placeRelative(0, valueY)
        }
    }
}