package com.zorindisplays.baccarat.ui.components.roads

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.symbolFor
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

enum class GameResult { BANKER, PLAYER, TIE }

@OptIn(ExperimentalTextApi::class)
@Composable
fun GameResultItem(
    modifier: Modifier = Modifier,

    origin: Offset,
    itemSize: Size,

    bigCircleDiameter: Float,
    bigCircleStrokeWidth: Float,

    result: GameResult,
    isBankerPair: Boolean,
    isPlayerPair: Boolean,
    isNatural: Boolean,
    resultScore: Int? = null,
    showPairs: Boolean = true,
    showNatural: Boolean = true,
    showScore: Boolean = false,

    useChineseSymbols: Boolean = false,

    bankerColor: Color = BaccaratTheme.colors.bankerColor,
    playerColor: Color = BaccaratTheme.colors.playerColor,
    tieColor: Color = BaccaratTheme.colors.tieColor,
    naturalColor: Color = BaccaratTheme.colors.naturalColor,

    strokeColor: Color = BaccaratTheme.colors.roadBackground,

    centerTextStyle: TextStyle = BaccaratTheme.typography.beadRoadItem.copy(fontSize = 240.sp),
    markStyle: ResultMarkStyle = ResultMarkStyle()
) {
    val tm = rememberTextMeasurer()
    val s = LocalStrings.current

    val symbol = s.symbolFor(result, useChineseSymbols)
    val centerText = if (showScore) resultScore?.coerceIn(0, 9)?.toString() ?: symbol else symbol

    Canvas(modifier = modifier) {
        drawResultMark(
            origin = origin,
            itemSize = itemSize,
            bigCircleDiameter = bigCircleDiameter,
            bigCircleStrokeWidth = bigCircleStrokeWidth,
            result = result,
            isBankerPair = isBankerPair,
            isPlayerPair = isPlayerPair,
            isNatural = isNatural,
            centerText = centerText,
            bankerColor = bankerColor,
            playerColor = playerColor,
            tieColor = tieColor,
            naturalColor = naturalColor,
            strokeColor = strokeColor,
            centerTextStyle = centerTextStyle,
            measurer = tm,
            showPairs = showPairs,
            showNatural = showNatural,
            style = markStyle
        )
    }
}