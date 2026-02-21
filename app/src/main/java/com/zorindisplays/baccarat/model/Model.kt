package com.zorindisplays.baccarat.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.InternalSerializationApi

/** Победитель раздачи */
@Serializable
enum class Winner {
    BANKER, PLAYER, TIE
}

@OptIn(InternalSerializationApi::class)
@Serializable
data class PairResult(
    val player: Boolean = false,
    val banker: Boolean = false
)

@OptIn(InternalSerializationApi::class)
@Serializable
data class GameResult(
    val handNumber: Int, // номер раздачи в башмаке
    val winner: Winner,
    val playerScore: Int? = null, // очки игрока (0-9)
    val bankerScore: Int? = null, // очки банкира (0-9)
    val pair: PairResult = PairResult(),
    val natural: Boolean = false // была ли победа натуральной
)

@OptIn(InternalSerializationApi::class)
@Serializable
data class ShoeHistory(
    val shoeNumber: Int, // номер башмака
    val tableNumber: Int, // номер стола (для настроек)
    val results: List<GameResult> = emptyList()
) {
    fun currentHandNumber(): Int = results.size + 1

    fun addResult(result: GameResult): ShoeHistory =
        copy(results = results + result)

    fun toJson(): String = Json.encodeToString(this)

    companion object {
        fun fromJson(json: String): ShoeHistory = Json.decodeFromString(json)
    }
}

@OptIn(InternalSerializationApi::class)
@Serializable
data class Settings(
    val tableNumber: Int = 1
/*
    val minBankerPlayerBet: Int = 10,
    val maxBankerPlayerBet: Int = 1000,
    val minTieBet: Int = 10,
    val maxTieBet: Int = 1000,
    val minPairBet: Int = 10,
    val maxPairBet: Int = 1000,

    val showTableDifferential: Boolean = true, // показывать ли дифференциал на табло
    val maxTableDifferential: Int = 100000, // максимальный дифференциал

    val showDisclaimer: Boolean = true, // показывать лидисклеймер при запуске

    val currency: String = "€", // "$", "€", "¥", "£", "₩", "₹" "฿", "₡", "₱", "₣"
    val currencyPosition: CurrencyPosition = CurrencyPosition.AFTER, // BEFORE, AFTER or TITLE
    val thousandSeparator: String = " ", // e.g. "," or " " or "."
    val decimalSeparator: String = ".", // e.g. "." or ","

    val language: String = "en",  // "es", "pt", etc.
    var useChineseSymbols: Boolean = false, // показывать ли китайские символы для результатов (天, 地, 和)
    val colorScheme: ColorScheme = ColorScheme.CLASSIC, // CLASSIC, DARK, LIGHT, etc.
    var layout: LayoutType = LayoutType.CLASSIC, // CLASSIC, MODERN
    val showGrid: Boolean = true, // показывать ли сетку на табло

    val showNatural: Boolean = true, // показывать ли натуральные победы
    val allowDemoMode: Boolean = true, // разрешить ли демонстрационный режим (без ставок)
    val shoeFromZero: Boolean = false,
    val handFromZero: Boolean = false,
    val inputType: InputType.KEYPAD, InputType.KEYPAD_SCORE, InputType.SMARTSHOE, InputType.ISHOE, InputType.VOICE, InputType.API
 */

) {
    fun toJson(): String = Json.encodeToString(this)
    companion object {
        fun fromJson(json: String): Settings = Json.decodeFromString(json)
    }
}

// Пример интерфейса для хранения истории (можно реализовать через SharedPreferences или файл)
interface HistoryStorage {
    fun saveShoeHistory(history: ShoeHistory)
    fun loadShoeHistory(): ShoeHistory?
}
