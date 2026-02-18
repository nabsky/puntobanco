package com.zorindisplays.baccarat.ui

import com.zorindisplays.baccarat.model.Winner
import com.zorindisplays.baccarat.model.PairResult

/** Модель для временного ввода результата раздачи */
data class InputGameResult(
    var winner: Winner? = null,
    var natural: Boolean = false,
    var pair: PairResult = PairResult(),
    var playerScore: Int? = null,
    var bankerScore: Int? = null
) {
    fun reset() {
        winner = null
        natural = false
        pair = PairResult()
        playerScore = null
        bankerScore = null
    }
}

