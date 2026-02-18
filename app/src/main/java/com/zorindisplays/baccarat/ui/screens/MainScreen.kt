package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.ShoeHistory
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.InputGameResult
import com.zorindisplays.baccarat.ui.components.roads.GameResultItem
import com.zorindisplays.baccarat.ui.components.roads.Road
import com.zorindisplays.baccarat.ui.components.sections.*
import com.zorindisplays.baccarat.ui.components.roads.GameResult as UiGameResult

@Composable
fun MainScreen() {
    var inputResult by remember { mutableStateOf(InputGameResult()) }
    var shoeHistory by remember { mutableStateOf(ShoeHistory(1, 1)) }

    fun applyAction(keyCode: Int) {
        when (keyCode) {
            AndroidKeyEvent.KEYCODE_1 -> {
                inputResult = inputResult.copy(winner = Winner.BANKER, natural = false)
            }
            AndroidKeyEvent.KEYCODE_2 -> {
                inputResult = inputResult.copy(winner = Winner.TIE, natural = false)
            }
            AndroidKeyEvent.KEYCODE_3 -> {
                inputResult = inputResult.copy(winner = Winner.PLAYER, natural = false)
            }
            AndroidKeyEvent.KEYCODE_4 -> {
                inputResult = inputResult.copy(winner = Winner.BANKER, natural = true)
            }
            AndroidKeyEvent.KEYCODE_5 -> {
                inputResult = inputResult.copy(winner = Winner.TIE, natural = true)
            }
            AndroidKeyEvent.KEYCODE_6 -> {
                inputResult = inputResult.copy(winner = Winner.PLAYER, natural = true)
            }
            AndroidKeyEvent.KEYCODE_7 -> {
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(banker = !inputResult.pair.banker)
                )
            }
            AndroidKeyEvent.KEYCODE_8 -> {
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(
                        banker = !inputResult.pair.banker,
                        player = !inputResult.pair.player
                    )
                )
            }
            AndroidKeyEvent.KEYCODE_9 -> {
                inputResult = inputResult.copy(
                    pair = inputResult.pair.copy(player = !inputResult.pair.player)
                )
            }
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
                    inputResult = InputGameResult() // ✅ вместо inputResult.reset()
                }
            }
        }
    }


    // Получаем клавиши, которые Activity перехватил в dispatchKeyEvent()
    LaunchedEffect(Unit) {
        KeyBus.events.collect { keyCode ->
            applyAction(keyCode)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Road(centerX = 960f, topY = 185f, cellSize = 46f, colCount = 40)
        Road(centerX = 477f, topY = 562f, cellSize = 73f, colCount = 12)
        Road(centerX = 1534f, topY = 562f, cellSize = 23f, colCount = 30)
        Road(centerX = 1534f, topY = 712f, cellSize = 23f, colCount = 30)
        Road(centerX = 1534f, topY = 862f, cellSize = 23f, colCount = 30)

        MinMaxSection()
        TableShoeHandSection()
        ResultSection()
        PairSection()
        PredictionSection()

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
}
