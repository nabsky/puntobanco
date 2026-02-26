package com.zorindisplays.baccarat.model

import android.content.Context
import android.content.SharedPreferences

private const val PREFS = "baccarat_prefs"
private const val KEY_SHOE_HISTORY = "shoe_history"
private const val KEY_SETTINGS = "settings"
private const val KEY_SHOE_HISTORY_LIST = "shoe_history_list"

class HistoryStorageImpl(context: Context) : HistoryStorage {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override fun saveShoeHistory(history: ShoeHistory) {
        prefs.edit().putString(KEY_SHOE_HISTORY, history.toJson()).apply()
    }

    override fun loadShoeHistory(): ShoeHistory? {
        val json = prefs.getString(KEY_SHOE_HISTORY, null)
        return json?.let { ShoeHistory.fromJson(it) }
    }

    fun saveSettings(settings: Settings) {
        prefs.edit().putString(KEY_SETTINGS, settings.toJson()).apply()
    }

    fun loadSettings(): Settings? {
        val json = prefs.getString(KEY_SETTINGS, null)

        return json?.let {
            runCatching { Settings.fromJson(it) }
                .getOrElse {
                    Settings()
                }
        }
    }
}

class ShoeHistoryRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getAll(): List<ShoeHistoryEntry> {
        val json = prefs.getString(KEY_SHOE_HISTORY_LIST, null)
        val entries = json?.let { ShoeHistoryList.fromJson(it).entries } ?: emptyList()
        // Если поле hands отсутствует (0), вычисляем его как сумму побед и ничьих
        return entries.map { entry ->
            if (entry.hands == 0) {
                entry.copy(hands = entry.bankerWins + entry.playerWins + entry.ties)
            } else entry
        }
    }

    fun add(entry: ShoeHistoryEntry) {
        val current = getAll().toMutableList()
        current.add(0, entry) // добавляем в начало (по убыванию)
        prefs.edit().putString(KEY_SHOE_HISTORY_LIST, ShoeHistoryList(current).toJson()).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_SHOE_HISTORY_LIST).apply()
    }
}
