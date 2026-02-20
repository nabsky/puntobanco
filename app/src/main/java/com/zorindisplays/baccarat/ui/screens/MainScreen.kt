package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.drawWithContent
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.R
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.ShoeHistory
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.InputGameResult
import com.zorindisplays.baccarat.ui.components.MessageOverlay
import com.zorindisplays.baccarat.ui.components.roads.BeadRoad
import com.zorindisplays.baccarat.ui.components.roads.BigEyeBoyRoad
import com.zorindisplays.baccarat.ui.components.roads.BigRoad
import com.zorindisplays.baccarat.ui.components.roads.CockroachRoad
import com.zorindisplays.baccarat.ui.components.roads.GameResultItem
import com.zorindisplays.baccarat.ui.components.roads.Road
import com.zorindisplays.baccarat.ui.components.roads.SmallRoadRoad
import com.zorindisplays.baccarat.ui.components.sections.DifferentialSection
import com.zorindisplays.baccarat.ui.components.sections.DisclaimerSection
import com.zorindisplays.baccarat.ui.components.sections.LogoSection
import com.zorindisplays.baccarat.ui.components.sections.MinMaxSection
import com.zorindisplays.baccarat.ui.components.sections.PairSection
import com.zorindisplays.baccarat.ui.components.sections.PredictionSection
import com.zorindisplays.baccarat.ui.components.sections.ResultSection
import com.zorindisplays.baccarat.ui.components.sections.TableShoeHandSection
import com.zorindisplays.baccarat.ui.components.roads.GameResult as UiGameResult

private enum class OverlayMode { NONE, RESET, NEW_SHOE, UNDO }

private fun Modifier.desaturate(enabled: Boolean): Modifier {
    if (!enabled) return this

    return this.drawWithContent {
        val matrix = ColorMatrix().apply { setToSaturation(0f) }
        val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(matrix) }

        drawIntoCanvas { canvas ->
            val layerRect = Rect(Offset.Zero, size)
            canvas.saveLayer(layerRect, paint)
            drawContent()
            canvas.restore()
        }
    }
}

@Composable
fun MainScreen() {
    var inputResult by remember { mutableStateOf(InputGameResult()) }
    var shoeHistory by remember { mutableStateOf(ShoeHistory(1, 1)) }
    var overlayMode by remember { mutableStateOf(OverlayMode.NONE) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    // load once
    LaunchedEffect(Unit) {
        storage.loadShoeHistory()?.let { loaded ->
            shoeHistory = loaded
        }
    }

    // autosave
    LaunchedEffect(shoeHistory) {
        storage.saveShoeHistory(shoeHistory)
    }

    fun clearForNewHistory(newShoeNumber: Int) {
        shoeHistory = shoeHistory.copy(
            shoeNumber = newShoeNumber,
            results = emptyList()
        )
        inputResult = InputGameResult()
    }

    fun hasActiveInput(): Boolean {
        return inputResult.winner != null ||
                inputResult.pair.banker ||
                inputResult.pair.player ||
                inputResult.natural
    }

    fun undoLastHand() {
        if (shoeHistory.results.isNotEmpty()) {
            shoeHistory = shoeHistory.copy(
                results = shoeHistory.results.dropLast(1)
            )
        }
    }

    fun confirmOverlay() {
        when (overlayMode) {
            OverlayMode.RESET -> clearForNewHistory(newShoeNumber = 1)
            OverlayMode.NEW_SHOE -> clearForNewHistory(newShoeNumber = shoeHistory.shoeNumber + 1)
            OverlayMode.UNDO -> undoLastHand()
            OverlayMode.NONE -> Unit
        }
        overlayMode = OverlayMode.NONE
    }

    fun cancelOverlay() {
        overlayMode = OverlayMode.NONE
    }

    fun applyGameKey(keyCode: Int) {
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_1 -> inputResult = inputResult.copy(winner = Winner.BANKER, natural = false)
            AndroidKeyEvent.KEYCODE_2 -> inputResult = inputResult.copy(winner = Winner.TIE, natural = false)
            AndroidKeyEvent.KEYCODE_3 -> inputResult = inputResult.copy(winner = Winner.PLAYER, natural = false)
            AndroidKeyEvent.KEYCODE_4 -> inputResult = inputResult.copy(winner = Winner.BANKER, natural = true)
            AndroidKeyEvent.KEYCODE_5 -> inputResult = inputResult.copy(winner = Winner.TIE, natural = true)
            AndroidKeyEvent.KEYCODE_6 -> inputResult = inputResult.copy(winner = Winner.PLAYER, natural = true)

            AndroidKeyEvent.KEYCODE_7 ->
                inputResult = inputResult.copy(pair = inputResult.pair.copy(banker = !inputResult.pair.banker))

            AndroidKeyEvent.KEYCODE_8 ->
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(
                        banker = !inputResult.pair.banker,
                        player = !inputResult.pair.player
                    )
                )

            AndroidKeyEvent.KEYCODE_9 ->
                inputResult = inputResult.copy(pair = inputResult.pair.copy(player = !inputResult.pair.player))

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                if (inputResult.winner != null) {
                    val handNumber = shoeHistory.currentHandNumber()
                    val result = GameResult(
                        handNumber = handNumber,
                        winner = inputResult.winner!!,
                        playerScore = inputResult.playerScore,
                        bankerScore = inputResult.bankerScore,
                        pair = inputResult.pair,
                        natural = inputResult.natural
                    )
                    shoeHistory = shoeHistory.addResult(result)
                    inputResult = InputGameResult()
                }
            }
        }
    }

    fun handleKey(keyCode: Int) {
        // overlay confirm/cancel
        if (overlayMode != OverlayMode.NONE) {
            if (keyCode == AndroidKeyEvent.KEYCODE_ENTER || keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER) {
                confirmOverlay()
            } else {
                cancelOverlay()
            }
            return
        }

        // global commands
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_R -> {
                overlayMode = OverlayMode.RESET
                return
            }
            AndroidKeyEvent.KEYCODE_N -> {
                overlayMode = OverlayMode.NEW_SHOE
                return
            }
            AndroidKeyEvent.KEYCODE_U -> {
                if (hasActiveInput()) {
                    // instant undo = clear input only
                    inputResult = InputGameResult()
                } else {
                    // no input -> require confirmation
                    overlayMode = OverlayMode.UNDO
                }
                return
            }
        }

        // game input
        applyGameKey(keyCode)
    }

    LaunchedEffect(Unit) {
        KeyBus.events.collect { keyCode ->
            handleKey(keyCode)
        }
    }

    // counters from history
    val winsAndPairs by remember(shoeHistory) {
        derivedStateOf {
            val r = shoeHistory.results
            val bankerWins = r.count { it.winner == Winner.BANKER }
            val tieWins = r.count { it.winner == Winner.TIE }
            val playerWins = r.count { it.winner == Winner.PLAYER }

            val bankerPairs = r.count { it.pair.banker }
            val playerPairs = r.count { it.pair.player }
            val naturals = r.count { it.natural }

            Triple(
                Triple(bankerWins, tieWins, playerWins),
                Triple(bankerPairs, naturals, playerPairs),
                0
            )
        }
    }
    val wins = winsAndPairs.first
    val pairs = winsAndPairs.second

    val overlayActive = overlayMode != OverlayMode.NONE

    Box(Modifier.fillMaxSize()) {

        // ✅ background content (desaturate when overlay active)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .desaturate(overlayActive)
        ) {

            LogoSection(logoResId = R.drawable.logo_princess) // 418x185

            BigRoad(
                centerX = 960f,
                topY = 185f,
                cellSize = 46f,
                colCount = 40,
                results = shoeHistory.results
            )




        BeadRoad(
                centerX = 477f,
                topY = 562f,
                cellSize = 73f,
                colCount = 12,
                results = shoeHistory.results
            )

            BigEyeBoyRoad(centerX = 1534f, topY = 562f, cellSize = 23f, colCount = 30, results = shoeHistory.results)
            SmallRoadRoad(centerX = 1534f, topY = 712f, cellSize = 23f, colCount = 30, results = shoeHistory.results)
            CockroachRoad(centerX = 1534f, topY = 862f, cellSize = 23f, colCount = 30, results = shoeHistory.results)

            MinMaxSection()

            TableShoeHandSection(
                tableValue = shoeHistory.tableNumber.toString(),
                shoeValue = shoeHistory.shoeNumber.toString(),
                handValue = shoeHistory.currentHandNumber().toString()
            )

            ResultSection(
                bankerScore = wins.first,
                tieScore = wins.second,
                playerScore = wins.third
            )

            PairSection(
                bankerPairCount = pairs.first,
                naturalCount = pairs.second,
                playerPairCount = pairs.third
            )

            PredictionSection(results = shoeHistory.results)

            DisclaimerSection()

            DifferentialSection(amountText = "100000€")

            if (inputResult.winner != null) {
                GameResultItem(
                    result = when (inputResult.winner) {
                        Winner.BANKER -> UiGameResult.BANKER
                        Winner.PLAYER -> UiGameResult.PLAYER
                        Winner.TIE -> UiGameResult.TIE
                        else -> UiGameResult.BANKER
                    },
                    isBankerPair = inputResult.pair.banker,
                    isPlayerPair = inputResult.pair.player,
                    isNatural = inputResult.natural
                )
            }
        }

        // ✅ dim layer to mimic "blurred/disabled" background on Android 11
        if (overlayActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        }

        // ✅ overlay on top
        if (overlayActive) {
            val title = when (overlayMode) {
                OverlayMode.RESET -> "RESET"
                OverlayMode.NEW_SHOE -> "NEW SHOE"
                OverlayMode.UNDO -> "UNDO"
                OverlayMode.NONE -> ""
            }
            val subtitle = when (overlayMode) {
                OverlayMode.RESET ->
                    "PRESS ENTER TO CONFIRM RESET OR ANY OTHER KEY TO CANCEL"
                OverlayMode.NEW_SHOE ->
                    "PRESS ENTER TO CONFIRM NEW SHOE OR ANY OTHER KEY TO CANCEL"
                OverlayMode.UNDO ->
                    "PRESS ENTER TO CONFIRM UNDO OR ANY OTHER KEY TO CANCEL"
                OverlayMode.NONE -> ""
            }

            MessageOverlay(
                title = title,
                subtitle = subtitle,
                titleStyle = TextStyle(
                    color = Color.White,
                    fontSize = 140.sp,
                    fontWeight = FontWeight.Bold
                ),
                subtitleStyle = TextStyle(
                    color = Color.White,
                    fontSize = 22.sp
                )
            )
        }
    }
}
