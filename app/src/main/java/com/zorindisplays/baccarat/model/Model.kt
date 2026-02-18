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
