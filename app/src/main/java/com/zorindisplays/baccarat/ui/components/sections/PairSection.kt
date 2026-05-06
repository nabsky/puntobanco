package com.zorindisplays.baccarat.ui.components.sections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.layout.UiLayout
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class PairBadgeType { BANKER, NATURAL, PLAYER }

@OptIn(ExperimentalTextApi::class)
@Composable
fun PairSection(
    modifier: Modifier = Modifier,
    layout: UiLayout,

    bankerPairCount: Int = 0,
    naturalCount: Int = 0,
    playerPairCount: Int = 0,

    // NATURAL — only if enabled (MODERN hides column, CLASSIC keeps row but value becomes empty)
    showNatural: Boolean = true,

    // “virtual icon height” for MODERN (same baseline as ResultSection)
    anchorHeightPx: Float = 73f,

    // offsets (MODERN pinned)
    titleYOffsetPx: Float = -12f,
    valueYOffsetPx: Float = 8f,

    // padding for center/right in MODERN
    columnInnerPaddingPx: Float = 8f,

    // title min scale (MODERN unified)
    titleMinScale: Float = 0.72f,

    // text colors
    titleColor: Color = BaccaratTheme.colors.labelColor.takeOrElse { BaccaratTheme.colors.textSecondaryColor },
    valueColor: Color = BaccaratTheme.colors.textPrimaryColor,

    // ring
    ringRadiusPx: Float = 17f,
    ringStrokeWidthPx: Float = 6f,
    ringGapPx: Float = 10f,
    ringCenterYOffsetPx: Float = 7f,

    // badge
    badgeRadiusPx: Float = 10f,
    badgeStrokeWidthPx: Float = 5f,

    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,
    badgeStrokeColor: Color = BaccaratTheme.colors.screenBackground,

    // classic value auto-fit
    classicValueMinScale: Float = 0.65f,

    // classic spacing between icon and title (CLASSIC uses horizontal gap)
    classicIconTitleGapPx: Float = 10f
) {
    val s = LocalStrings.current
    val tm = rememberTextMeasurer()
    val density = LocalDensity.current
    fun pxToDp(px: Float): Dp = with(density) { px.toDp() }

    val bankerTitle = s.bankerPair
    val naturalTitle = s.natural
    val playerTitle = s.playerPair

    val baseTitleStyle = BaccaratTheme.typography.resultTitle.copy(color = titleColor)
    val baseValueStyle = BaccaratTheme.typography.resultValue.copy(color = valueColor)

    // ---------------- MODERN ----------------
    if (layout == UiLayout.MODERN) {

        fun fitScaleForWidth(
            text: String,
            maxWidthPx: Float,
            style: TextStyle,
            minScale: Float
        ): Float {
            if (text.isEmpty()) return 1f
            val baseSize = style.fontSize
            if (!baseSize.isSp) return 1f

            fun measure(scale: Float) =
                tm.measure(text = text, style = style.copy(fontSize = baseSize * scale))

            val base = measure(1f)
            if (base.size.width <= maxWidthPx) return 1f

            var lo = minScale.coerceIn(0.1f, 1f)
            var hi = 1f
            var best = lo
            repeat(12) {
                val mid = (lo + hi) / 2f
                val l = measure(mid)
                val ok = l.size.width <= maxWidthPx
                if (ok) {
                    best = mid
                    lo = mid
                } else {
                    hi = mid
                }
            }
            return best
        }

        val columns = if (showNatural) 3 else 2

        BoxWithConstraints(modifier = modifier) {
            val slotW = with(density) { maxWidth.toPx() } / columns.toFloat()

            fun titleMaxWidthForSlot(horizontalPaddingPx: Float): Float =
                (slotW - 2f * horizontalPaddingPx).coerceAtLeast(0f)

            val naturalMaxW = titleMaxWidthForSlot(horizontalPaddingPx = 0f)
            val playerMaxW = titleMaxWidthForSlot(horizontalPaddingPx = columnInnerPaddingPx)
            val bankerMaxW = titleMaxWidthForSlot(horizontalPaddingPx = columnInnerPaddingPx)

            val s1 = if (showNatural) fitScaleForWidth(naturalTitle, naturalMaxW, baseTitleStyle, titleMinScale) else 1f
            val s2 = fitScaleForWidth(playerTitle, playerMaxW, baseTitleStyle, titleMinScale)
            val s3 = fitScaleForWidth(bankerTitle, bankerMaxW, baseTitleStyle, titleMinScale)

            val unifiedScale = min(1f, min(s1, min(s2, s3))).coerceIn(titleMinScale, 1f)
            val unifiedTitleStyle =
                if (baseTitleStyle.fontSize.isSp) baseTitleStyle.copy(fontSize = baseTitleStyle.fontSize * unifiedScale)
                else baseTitleStyle

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showNatural) {
                    PairSlotModern(
                        title = naturalTitle,
                        titleStyle = unifiedTitleStyle,
                        value = naturalCount.toString(),
                        alignment = Alignment.CenterStart,
                        horizontalPaddingPx = 0f,
                        anchorHeightPx = anchorHeightPx,
                        titleYOffsetPx = titleYOffsetPx,
                        valueYOffsetPx = valueYOffsetPx,
                        titleColor = titleColor,
                        valueColor = valueColor,
                        ringRadiusPx = ringRadiusPx,
                        ringStrokeWidthPx = ringStrokeWidthPx,
                        ringGapPx = ringGapPx,
                        ringCenterYOffsetPx = ringCenterYOffsetPx,
                        badgeType = PairBadgeType.NATURAL,
                        badgeRadiusPx = badgeRadiusPx,
                        badgeStrokeWidthPx = badgeStrokeWidthPx,
                        bankerColor = bankerColor,
                        playerColor = playerColor,
                        naturalColor = naturalColor,
                        badgeStrokeColor = badgeStrokeColor
                    )
                }

                PairSlotModern(
                    title = playerTitle,
                    titleStyle = unifiedTitleStyle,
                    value = playerPairCount.toString(),
                    alignment = if (showNatural) Alignment.Center else Alignment.CenterStart,
                    horizontalPaddingPx = columnInnerPaddingPx,
                    anchorHeightPx = anchorHeightPx,
                    titleYOffsetPx = titleYOffsetPx,
                    valueYOffsetPx = valueYOffsetPx,
                    titleColor = titleColor,
                    valueColor = valueColor,
                    ringRadiusPx = ringRadiusPx,
                    ringStrokeWidthPx = ringStrokeWidthPx,
                    ringGapPx = ringGapPx,
                    ringCenterYOffsetPx = ringCenterYOffsetPx,
                    badgeType = PairBadgeType.PLAYER,
                    badgeRadiusPx = badgeRadiusPx,
                    badgeStrokeWidthPx = badgeStrokeWidthPx,
                    bankerColor = bankerColor,
                    playerColor = playerColor,
                    naturalColor = naturalColor,
                    badgeStrokeColor = badgeStrokeColor
                )

                PairSlotModern(
                    title = bankerTitle,
                    titleStyle = unifiedTitleStyle,
                    value = bankerPairCount.toString(),
                    alignment = Alignment.CenterEnd,
                    horizontalPaddingPx = columnInnerPaddingPx,
                    anchorHeightPx = anchorHeightPx,
                    titleYOffsetPx = titleYOffsetPx,
                    valueYOffsetPx = valueYOffsetPx,
                    titleColor = titleColor,
                    valueColor = valueColor,
                    ringRadiusPx = ringRadiusPx,
                    ringStrokeWidthPx = ringStrokeWidthPx,
                    ringGapPx = ringGapPx,
                    ringCenterYOffsetPx = ringCenterYOffsetPx,
                    badgeType = PairBadgeType.BANKER,
                    badgeRadiusPx = badgeRadiusPx,
                    badgeStrokeWidthPx = badgeStrokeWidthPx,
                    bankerColor = bankerColor,
                    playerColor = playerColor,
                    naturalColor = naturalColor,
                    badgeStrokeColor = badgeStrokeColor
                )
            }
        }

        return
    }

    // ---------------- CLASSIC ----------------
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

    BoxWithConstraints(modifier = modifier) {
        // ✅ CLASSIC always 3 rows
        val rowCount = 3
        val maxHPx = with(density) { maxHeight.toPx() }
        val rowHPx = (maxHPx / rowCount.toFloat()).coerceAtLeast(1f)
        val rowH = with(density) { rowHPx.toDp() }

        val maxWPx = with(density) { maxWidth.toPx() }

        // --- icon scale: keep icon big, but guaranteed to fit row height ---
        // base icon size using SAME math as RingWithBadgeIcon (unscaled)
        val baseRingOuter = ringRadiusPx + ringStrokeWidthPx / 2f
        val baseBadgeOuter = badgeRadiusPx + badgeStrokeWidthPx / 2f
        val baseD = ringRadiusPx
        val baseExtent = max(baseRingOuter, baseD + baseBadgeOuter)
        val baseIconSizePx = baseExtent * 2f

        // in classic icon is on the same line => can be up to ~80% of row height safely
        val targetIconSizePx = rowHPx * 0.80f
        val iconScale = (targetIconSizePx / baseIconSizePx).coerceIn(0.55f, 1f)
        fun sc(x: Float) = x * iconScale

        val crRingRadius = sc(ringRadiusPx)
        val crRingStroke = sc(ringStrokeWidthPx)
        val crBadgeRadius = sc(badgeRadiusPx)
        val crBadgeStroke = sc(badgeStrokeWidthPx)
        val crRingGap = sc(ringGapPx)
        val crCenterYOffset = sc(ringCenterYOffsetPx)

        val crIconTitleGap = min(classicIconTitleGapPx, crRingRadius)

        // actual icon size at scale (same math as RingWithBadgeIcon internal sizing)
        val ringOuter = crRingRadius + crRingStroke / 2f
        val badgeOuter = crBadgeRadius + crBadgeStroke / 2f
        val d = crRingRadius
        val extent = max(ringOuter, d + badgeOuter)
        val iconSizePx = extent * 2f

        // --- reserve width for values so they are ALWAYS visible ---
        fun measureValueAtMinScale(text: String): Int {
            if (text.isEmpty()) return 0
            val fs = baseValueStyle.fontSize
            if (!fs.isSp) return 0
            val l = measurer.measure(
                text = text,
                style = baseValueStyle.copy(fontSize = fs * classicValueMinScale)
            )
            return l.size.width
        }

        val values = listOf(
            bankerPairCount.toString(),
            playerPairCount.toString(),
            if (showNatural) naturalCount.toString() else ""
        )

        val reservedValueWidthPx =
            values.maxOf { measureValueAtMinScale(it) }
                .toFloat()
                .coerceAtLeast(1f) + 2f

        val reservedValueWidthDp = pxToDp(reservedValueWidthPx)

        // --- unified title scale (classic: icon + gap + title on same row) ---
        val titleMaxWPx =
            (maxWPx - reservedValueWidthPx - iconSizePx - crIconTitleGap)
                .coerceAtLeast(0f)

        val titleMaxHPx = rowHPx // same row; height constraint = row height

        val t1 = fitScale(naturalTitle, titleMaxWPx, titleMaxHPx, baseTitleStyle, titleMinScale)
        val t2 = fitScale(playerTitle, titleMaxWPx, titleMaxHPx, baseTitleStyle, titleMinScale)
        val t3 = fitScale(bankerTitle, titleMaxWPx, titleMaxHPx, baseTitleStyle, titleMinScale)

        val unifiedTitleScale = min(1f, min(t1, min(t2, t3))).coerceIn(titleMinScale, 1f)
        val unifiedTitleStyle =
            if (baseTitleStyle.fontSize.isSp) baseTitleStyle.copy(fontSize = baseTitleStyle.fontSize * unifiedTitleScale)
            else baseTitleStyle

        Column(modifier = Modifier.fillMaxSize()) {
            // Always draw NATURAL row first; value is empty when showNatural=false.
            PairRowClassic(
                modifier = Modifier.height(rowH),
                title = naturalTitle,
                valueText = if (showNatural) naturalCount.toString() else "",
                badgeType = PairBadgeType.NATURAL,
                titleStyle = unifiedTitleStyle,
                valueStyle = baseValueStyle,
                titleColor = titleColor,
                valueColor = valueColor,
                ringRadiusPx = crRingRadius,
                ringStrokeWidthPx = crRingStroke,
                ringGapPx = crRingGap,
                ringCenterYOffsetPx = crCenterYOffset,
                badgeRadiusPx = crBadgeRadius,
                badgeStrokeWidthPx = crBadgeStroke,
                bankerColor = bankerColor,
                playerColor = playerColor,
                naturalColor = naturalColor,
                badgeStrokeColor = badgeStrokeColor,
                iconTitleGapPx = crIconTitleGap,
                reservedValueWidth = reservedValueWidthDp,
                fitValueScale = { text, w, h -> fitScale(text, w, h, baseValueStyle, classicValueMinScale) },
            )

            PairRowClassic(
                modifier = Modifier.height(rowH),
                title = playerTitle,
                valueText = playerPairCount.toString(),
                badgeType = PairBadgeType.PLAYER,
                titleStyle = unifiedTitleStyle,
                valueStyle = baseValueStyle,
                titleColor = titleColor,
                valueColor = valueColor,
                ringRadiusPx = crRingRadius,
                ringStrokeWidthPx = crRingStroke,
                ringGapPx = crRingGap,
                ringCenterYOffsetPx = crCenterYOffset,
                badgeRadiusPx = crBadgeRadius,
                badgeStrokeWidthPx = crBadgeStroke,
                bankerColor = bankerColor,
                playerColor = playerColor,
                naturalColor = naturalColor,
                badgeStrokeColor = badgeStrokeColor,
                iconTitleGapPx = crIconTitleGap,
                reservedValueWidth = reservedValueWidthDp,
                fitValueScale = { text, w, h -> fitScale(text, w, h, baseValueStyle, classicValueMinScale) },
            )

            PairRowClassic(
                modifier = Modifier.height(rowH),
                title = bankerTitle,
                valueText = bankerPairCount.toString(),
                badgeType = PairBadgeType.BANKER,
                titleStyle = unifiedTitleStyle,
                valueStyle = baseValueStyle,
                titleColor = titleColor,
                valueColor = valueColor,
                ringRadiusPx = crRingRadius,
                ringStrokeWidthPx = crRingStroke,
                ringGapPx = crRingGap,
                ringCenterYOffsetPx = crCenterYOffset,
                badgeRadiusPx = crBadgeRadius,
                badgeStrokeWidthPx = crBadgeStroke,
                bankerColor = bankerColor,
                playerColor = playerColor,
                naturalColor = naturalColor,
                badgeStrokeColor = badgeStrokeColor,
                iconTitleGapPx = crIconTitleGap,
                reservedValueWidth = reservedValueWidthDp,
                fitValueScale = { text, w, h -> fitScale(text, w, h, baseValueStyle, classicValueMinScale) },
            )
        }
    }
}

@Composable
private fun RowScope.PairSlotModern(
    title: String,
    titleStyle: TextStyle,
    value: String,
    alignment: Alignment,
    horizontalPaddingPx: Float,
    anchorHeightPx: Float,
    titleYOffsetPx: Float,
    valueYOffsetPx: Float,
    titleColor: Color,
    valueColor: Color,
    ringRadiusPx: Float,
    ringStrokeWidthPx: Float,
    ringGapPx: Float,
    ringCenterYOffsetPx: Float,
    badgeType: PairBadgeType,
    badgeRadiusPx: Float,
    badgeStrokeWidthPx: Float,
    bankerColor: Color,
    playerColor: Color,
    naturalColor: Color,
    badgeStrokeColor: Color
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = pxToDp(horizontalPaddingPx)),
        contentAlignment = alignment
    ) {
        PinnedTopBottomTextModern(
            modifier = Modifier.height(pxToDp(anchorHeightPx)),
            topText = title,
            bottomText = value,
            titleStyle = titleStyle,
            titleYOffsetPx = titleYOffsetPx,
            valueYOffsetPx = valueYOffsetPx,
            titleColor = titleColor,
            valueColor = valueColor,
            ringRadiusPx = ringRadiusPx,
            ringStrokeWidthPx = ringStrokeWidthPx,
            ringGapPx = ringGapPx,
            ringCenterYOffsetPx = ringCenterYOffsetPx,
            badgeType = badgeType,
            badgeRadiusPx = badgeRadiusPx,
            badgeStrokeWidthPx = badgeStrokeWidthPx,
            bankerColor = bankerColor,
            playerColor = playerColor,
            naturalColor = naturalColor,
            badgeStrokeColor = badgeStrokeColor
        )
    }
}

@Composable
private fun PairRowClassic(
    modifier: Modifier,
    title: String,
    valueText: String,
    badgeType: PairBadgeType,
    titleStyle: TextStyle,
    valueStyle: TextStyle,
    titleColor: Color,
    valueColor: Color,
    ringRadiusPx: Float,
    ringStrokeWidthPx: Float,
    ringGapPx: Float,            // kept for signature compatibility (unused)
    ringCenterYOffsetPx: Float,  // kept for signature compatibility (unused)
    badgeRadiusPx: Float,
    badgeStrokeWidthPx: Float,
    bankerColor: Color,
    playerColor: Color,
    naturalColor: Color,
    badgeStrokeColor: Color,
    iconTitleGapPx: Float,
    reservedValueWidth: Dp,
    fitValueScale: (String, Float, Float) -> Float,
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }
    fun dpToPx(dp: Dp): Float = with(density) { dp.toPx() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        RingWithBadgeIcon(
            ringRadiusPx = ringRadiusPx,
            ringStrokeWidthPx = ringStrokeWidthPx,
            ringColor = titleColor,
            badgeType = badgeType,
            badgeRadiusPx = badgeRadiusPx,
            badgeStrokeWidthPx = badgeStrokeWidthPx,
            bankerColor = bankerColor,
            playerColor = playerColor,
            naturalColor = naturalColor,
            badgeStrokeColor = badgeStrokeColor
        )

        Spacer(Modifier.width(pxToDp(iconTitleGapPx)))

        // title takes remaining left space, but cannot push value away
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicText(
                text = title,
                style = titleStyle,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }

        BoxWithConstraints(
            modifier = Modifier.width(reservedValueWidth),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (valueText.isNotEmpty()) {
                val maxW = dpToPx(reservedValueWidth)
                val maxH = with(density) { maxHeight.toPx() }

                val scale = fitValueScale(valueText, maxW, maxH)
                val scaledStyle =
                    if (valueStyle.fontSize.isSp) valueStyle.copy(fontSize = valueStyle.fontSize * scale)
                    else valueStyle

                BasicText(
                    text = valueText,
                    style = scaledStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
private fun PinnedTopBottomTextModern(
    modifier: Modifier,
    topText: String,
    bottomText: String,
    titleStyle: TextStyle,
    titleYOffsetPx: Float,
    valueYOffsetPx: Float,
    titleColor: Color,
    valueColor: Color,
    ringRadiusPx: Float,
    ringStrokeWidthPx: Float,
    ringGapPx: Float,
    ringCenterYOffsetPx: Float,
    badgeType: PairBadgeType,
    badgeRadiusPx: Float,
    badgeStrokeWidthPx: Float,
    bankerColor: Color,
    playerColor: Color,
    naturalColor: Color,
    badgeStrokeColor: Color
) {
    val valueStyle = BaccaratTheme.typography.resultValue.copy(color = valueColor)

    Layout(
        modifier = modifier,
        content = {
            BasicText(
                text = topText,
                style = titleStyle.copy(lineBreak = LineBreak.Paragraph),
                softWrap = false
            )

            Layout(
                content = {
                    RingWithBadgeIcon(
                        ringRadiusPx = ringRadiusPx,
                        ringStrokeWidthPx = ringStrokeWidthPx,
                        ringColor = titleColor,
                        badgeType = badgeType,
                        badgeRadiusPx = badgeRadiusPx,
                        badgeStrokeWidthPx = badgeStrokeWidthPx,
                        bankerColor = bankerColor,
                        playerColor = playerColor,
                        naturalColor = naturalColor,
                        badgeStrokeColor = badgeStrokeColor
                    )
                    BasicText(
                        text = bottomText,
                        style = valueStyle.copy(lineBreak = LineBreak.Paragraph),
                        softWrap = false
                    )
                }
            ) { measurables, constraints ->
                val icon = measurables[0].measure(constraints)
                val text = measurables[1].measure(constraints)

                val width = icon.width + ringGapPx.roundToInt() + text.width
                val height = max(icon.height, text.height)

                layout(width, height) {
                    val iconCenterY = height / 2f + ringCenterYOffsetPx
                    val iconY = (iconCenterY - icon.height / 2f).roundToInt()
                    icon.placeRelative(0, iconY)
                    text.placeRelative(icon.width + ringGapPx.roundToInt(), 0)
                }
            }
        }
    ) { measurables, constraints ->
        val title = measurables[0].measure(constraints.copy(minHeight = 0))
        val bottomRow = measurables[1].measure(constraints.copy(minHeight = 0))

        val w = max(title.width, bottomRow.width)
            .coerceIn(constraints.minWidth, constraints.maxWidth)

        val h = constraints.maxHeight

        layout(w, h) {
            val titleY = titleYOffsetPx.roundToInt()
            val valueY = h - bottomRow.height + valueYOffsetPx.roundToInt()

            title.placeRelative(0, titleY)
            bottomRow.placeRelative(0, valueY)
        }
    }
}

@Composable
private fun RingWithBadgeIcon(
    ringRadiusPx: Float,
    ringStrokeWidthPx: Float,
    ringColor: Color,
    badgeType: PairBadgeType,
    badgeRadiusPx: Float,
    badgeStrokeWidthPx: Float,
    bankerColor: Color,
    playerColor: Color,
    naturalColor: Color,
    badgeStrokeColor: Color
) {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    val ringOuter = ringRadiusPx + ringStrokeWidthPx / 2f
    val badgeOuter = badgeRadiusPx + badgeStrokeWidthPx / 2f
    val d = ringRadiusPx
    val extent = max(ringOuter, d + badgeOuter)
    val sizeDp = pxToDp(extent * 2f)

    Canvas(modifier = Modifier.size(sizeDp)) {
        val c = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = ringColor,
            radius = ringRadiusPx,
            center = c,
            style = Stroke(width = ringStrokeWidthPx)
        )

        val diag = (d / 1.41421356f)

        val badgeCenter = when (badgeType) {
            PairBadgeType.BANKER -> Offset(c.x - diag, c.y - diag)
            PairBadgeType.PLAYER -> Offset(c.x + diag, c.y + diag)
            PairBadgeType.NATURAL -> c
        }

        val badgeFill = when (badgeType) {
            PairBadgeType.BANKER -> bankerColor
            PairBadgeType.PLAYER -> playerColor
            PairBadgeType.NATURAL -> naturalColor
        }

        drawCircle(color = badgeFill, radius = badgeRadiusPx, center = badgeCenter)
        drawCircle(
            color = badgeStrokeColor,
            radius = badgeRadiusPx,
            center = badgeCenter,
            style = Stroke(width = badgeStrokeWidthPx)
        )
    }
}
