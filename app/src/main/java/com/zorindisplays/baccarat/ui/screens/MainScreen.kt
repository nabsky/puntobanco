package com.zorindisplays.baccarat.ui.screens

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zorindisplays.baccarat.ui.components.roads.BeadResult
import com.zorindisplays.baccarat.ui.components.roads.BeadRoadItem
import com.zorindisplays.baccarat.ui.components.roads.BigRoadItem
import com.zorindisplays.baccarat.ui.components.roads.BigRoadResult
import com.zorindisplays.baccarat.ui.components.roads.DerivedRoadItem
import com.zorindisplays.baccarat.ui.components.roads.DerivedRoadShape
import com.zorindisplays.baccarat.ui.components.roads.GameResult
import com.zorindisplays.baccarat.ui.components.roads.GameResultItem
import com.zorindisplays.baccarat.ui.components.roads.Road
import com.zorindisplays.baccarat.ui.components.sections.MinMaxSection
import com.zorindisplays.baccarat.ui.components.sections.PairSection
import com.zorindisplays.baccarat.ui.components.sections.PredictionSection
import com.zorindisplays.baccarat.ui.components.sections.ResultSection
import com.zorindisplays.baccarat.ui.components.sections.TableShoeHandSection
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun MainScreen() {
    val density = LocalDensity.current
    fun pxToDp(px: Float) = with(density) { px.toDp() }

    Road(
        centerX = 960f,
        topY = 185f,
        cellSize = 46f,
        colCount = 40
    )
    Road(
        centerX = 477f,
        topY = 562f,
        cellSize = 73f,
        colCount = 12
    )
    Road(
        centerX = 1534f,
        topY = 562f,
        cellSize = 23f,
        colCount = 30
    )
    Road(
        centerX = 1534f,
        topY = 712f,
        cellSize = 23f,
        colCount = 30
    )
    Road(
        centerX = 1534f,
        topY = 862f,
        cellSize = 23f,
        colCount = 30
    )
    MinMaxSection()
    TableShoeHandSection()
    ResultSection()
    PairSection()
    PredictionSection()
/*
  This is example should be removed, it's just for testing roads and their items
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185) }
            .size(pxToDp(46f)),
        links = listOf(false, false, true, false),
        isBankerPair = true,
        result = BigRoadResult.BANKER,
        tieCount = 1
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185+46) }
            .size(pxToDp(46f)),
        links = listOf(true, false, true, false),
        isPlayerPair = true
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185+46+46) }
            .size(pxToDp(46f)),
        links = listOf(true, false, false, false),
        isNatural = true,
        tieCount = 3
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185+46+46+46) }
            .size(pxToDp(46f)),
        links = listOf(true, false, true, false),
        isNatural = false,
        tieCount = 0
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185+46+46+46+46) }
            .size(pxToDp(46f)),
        links = listOf(true, false, true, false),
        isNatural = false,
        tieCount = 0
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40, 185+46+46+46+46+46) }
            .size(pxToDp(46f)),
        links = listOf(true, true, false, false),
        isNatural = false,
        tieCount = 0
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40+46, 185+46+46+46+46+46) }
            .size(pxToDp(46f)),
        links = listOf(false, true, false, true),
        isNatural = false,
        tieCount = 0
    )
    BigRoadItem(
        modifier = Modifier
            .offset { IntOffset(40+46+46, 185+46+46+46+46+46) }
            .size(pxToDp(46f)),
        links = listOf(false, false, false, true),
        isNatural = false,
        tieCount = 0
    )

    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 562) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.SMALL,
        links = listOf(false, false, true, false)
    )
    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 562 + 23) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.SMALL,
        links = listOf(true, false, false, false)
    )

    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 712) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.BIG_EYE_BOY,
        links = listOf(false, false, true, false)
    )
    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 712 + 23) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.BIG_EYE_BOY,
        links = listOf(true, false, false, false)
    )

    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 862) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.COCKROACH,
        links = listOf(false, false, true, false)
    )
    DerivedRoadItem(
        modifier = Modifier
            .offset { IntOffset(1190, 862 + 23) }
            .size(pxToDp(23f)),
        color = BaccaratTheme.colors.bankerColor,
        shape = DerivedRoadShape.COCKROACH,
        links = listOf(true, false, false, false)
    )
*/

/*
should be removed, just for testing
    GameResultItem(
        result = GameResult.BANKER,
        isBankerPair = true,
        isPlayerPair = true,
        isNatural = false
    )
*/
}
