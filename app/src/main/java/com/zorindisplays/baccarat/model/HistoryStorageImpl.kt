package com.zorindisplays.baccarat.model

import android.content.Context
import android.content.SharedPreferences

private const val PREFS = "baccarat_prefs"
private const val KEY_SHOE_HISTORY = "shoe_history"
private const val KEY_SETTINGS = "settings"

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

