package com.zorindisplays.baccarat.model

import com.zorindisplays.baccarat.ui.layout.UiLayout
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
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

/** Позиция валюты */
@Serializable
enum class CurrencyPosition {
    BEFORE, AFTER, TITLE
}

/** Валюта (символ) */
@Serializable
enum class Currency {
    USD, EUR, JPY, GBP, KRW, INR, THB, CRC, PHP, CHF;

    fun symbol(): String = when (this) {
        USD -> "$"
        EUR -> "€"
        JPY -> "¥"
        GBP -> "£"
        KRW -> "₩"
        INR -> "₹"
        THB -> "฿"
        CRC -> "₡"
        PHP -> "₱"
        CHF -> "₣"
    }
}

/** Язык интерфейса */
@Serializable
enum class Language {
    EN, ES, PT, FR, ZH
}

/** Цветовая схема */
@Serializable
enum class ColorScheme {
    CLASSIC, IVORY, RUBY, EMERALD, GOLD, OBSIDIAN, PORCELAIN, TITAN, BEECH, SILK
}

/** Тип ввода */
@Serializable
enum class InputType {
    KEYPAD,
    SMARTSHOE,
    ISHOE,
    API
}

@OptIn(InternalSerializationApi::class)
@Serializable
data class Settings(
    val tableNumber: Int = 1,

    val minBankerPlayerBet: Int = 10,
    val maxBankerPlayerBet: Int = 5000,
    val minTieBet: Int = 10,
    val maxTieBet: Int = 1000,
    val minPairBet: Int = 10,
    val maxPairBet: Int = 500,
    val maxTableDifferential: Int = 100000, // максимальный дифференциал

    val currency: Currency = Currency.EUR,
    val currencyPosition: CurrencyPosition = CurrencyPosition.AFTER, // BEFORE, AFTER or TITLE

    val showTableDifferential: Boolean = true, // показывать ли дифференциал на табло
    val showDisclaimer: Boolean = true, // показывать ли дисклеймер при запуске

    val language: Language = Language.EN,
    val useChineseSymbols: Boolean = false, // показывать ли китайские символы для результатов (天, 地, 和)
    val colorScheme: ColorScheme = ColorScheme.CLASSIC, // CLASSIC, IVORY, etc.
    val layout: UiLayout = UiLayout.MODERN, // CLASSIC, MODERN

    val showNatural: Boolean = true, // показывать ли натуральные победы
    val shoeFromZero: Boolean = true,
    val handFromZero: Boolean = true,
    val inputType: InputType = InputType.KEYPAD, // тип ввода результатов (KEYPAD, SMARTSHOE, ISHOE, API)

    val showScore: Boolean = false, // показывать ли очки на табло
    val showGrid: Boolean = true, // показывать ли сетку на табло
    val allowDemoMode: Boolean = true, // разрешить ли демонстрационный режим (без ставок)
    val thousandSeparator: Char = '\u200A', // e.g. "," or " " or "."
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

@Serializable
data class ShoeHistoryEntry(
    val shoeNumber: Int,
    val startDateTime: Long, // millis
    val endDateTime: Long,   // millis
    val hands: Int = 0, // число раздач, по умолчанию 0 для обратной совместимости
    val bankerWins: Int,
    val playerWins: Int,
    val ties: Int,
    val bankerPairs: Int,
    val playerPairs: Int,
    val naturals: Int,
    val results: List<GameResult> = emptyList() // все раздачи этого башмака
)

@OptIn(InternalSerializationApi::class)
@Serializable
data class ShoeHistoryList(
    val entries: List<ShoeHistoryEntry> = emptyList()
) {
    fun toJson(): String = Json.encodeToString(this)
    companion object {
        fun fromJson(json: String): ShoeHistoryList = Json.decodeFromString(json)
    }
}
