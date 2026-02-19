package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.model.GameResult
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.ShoeHistory
import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.ui.InputGameResult
import com.zorindisplays.baccarat.ui.components.roads.GameResultItem
import com.zorindisplays.baccarat.ui.components.roads.Road
import com.zorindisplays.baccarat.ui.components.roads.BeadRoad
import com.zorindisplays.baccarat.ui.components.roads.BigRoad
import com.zorindisplays.baccarat.ui.components.sections.*
import com.zorindisplays.baccarat.ui.components.roads.GameResult as UiGameResult

@Composable
fun MainScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    // storage создаётся ОДИН раз
    val storage = remember { HistoryStorageImpl(context) }

    var inputResult by remember { mutableStateOf(InputGameResult()) }
    var shoeHistory by remember { mutableStateOf(ShoeHistory(1, 1)) }

    /*
     * 1️⃣ Загрузка при старте экрана
     */
    LaunchedEffect(Unit) {
        storage.loadShoeHistory()?.let { loaded ->
            shoeHistory = loaded
        }
    }

    /*
     * 2️⃣ Автосохранение при любом изменении истории
     * (очень важный кусок)
     */
    LaunchedEffect(shoeHistory) {
        storage.saveShoeHistory(shoeHistory)
    }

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

    data class Counters(
        val bankerWins: Int,
        val tieWins: Int,
        val playerWins: Int,
        val bankerPairs: Int,
        val playerPairs: Int,
        val naturals: Int
    )

    val counters by remember(shoeHistory) {
        derivedStateOf {
            val r = shoeHistory.results
            Counters(
                bankerWins = r.count { it.winner == Winner.BANKER },
                tieWins    = r.count { it.winner == Winner.TIE },
                playerWins = r.count { it.winner == Winner.PLAYER },
                bankerPairs = r.count { it.pair.banker },
                playerPairs = r.count { it.pair.player },
                naturals    = r.count { it.natural }
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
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

        Road(centerX = 1534f, topY = 562f, cellSize = 23f, colCount = 30)
        Road(centerX = 1534f, topY = 712f, cellSize = 23f, colCount = 30)
        Road(centerX = 1534f, topY = 862f, cellSize = 23f, colCount = 30)

        MinMaxSection()

        TableShoeHandSection(
            tableValue = shoeHistory.tableNumber.toString(),
            shoeValue = shoeHistory.shoeNumber.toString(),
            handValue = shoeHistory.currentHandNumber().toString()
        )

        ResultSection(
            bankerScore = counters.bankerWins,
            tieScore = counters.tieWins,
            playerScore = counters.playerWins
        )

        PairSection(
            bankerPairCount = counters.bankerPairs,
            naturalCount = counters.naturals,
            playerPairCount = counters.playerPairs
        )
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
