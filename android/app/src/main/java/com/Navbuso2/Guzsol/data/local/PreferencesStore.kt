package com.Navbuso2.Guzsol.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("vegas_duet_stage", Context.MODE_PRIVATE)

    fun int(key: String, fallback: Int): Int = prefs.getInt(key, fallback)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun float(key: String, fallback: Float): Float = prefs.getFloat(key, fallback)

    fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    fun string(key: String, fallback: String): String = prefs.getString(key, fallback) ?: fallback

    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun boolean(key: String, fallback: Boolean): Boolean = prefs.getBoolean(key, fallback)

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun clear(keys: List<String>) {
        val editor = prefs.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    companion object {
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_BEST_ACCURACY = "best_accuracy"
        const val KEY_BEST_CHAIN = "best_chain"
        const val KEY_MODE = "mode"
        const val KEY_TEMPO = "starting_tempo"
        const val KEY_PARTNER = "partner_level"
        const val KEY_HANDOFF = "handoff_pause"
    }
}
