package com.james.telugubible.utils // Or a suitable package name like 'helpers'

import android.content.Context
import android.content.SharedPreferences

object PreferenceManager {    private const val PREFS_NAME = "telugu_bible_prefs"
    private const val KEY_FIRST_RUN_COMPLETED = "is_first_run_completed"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Checks if the user has completed the first-run setup (like language selection).
     * Defaults to `false` if the key doesn't exist, meaning it IS the first run.
     */
    fun isFirstRunCompleted(context: Context): Boolean {
        return getPreferences(context).getBoolean(KEY_FIRST_RUN_COMPLETED, false)
    }

    /**
     * Call this method after the user successfully selects a language.
     */
    fun setFirstRunCompleted(context: Context) {
        getPreferences(context).edit().apply {
            putBoolean(KEY_FIRST_RUN_COMPLETED, true)
            apply()
        }
    }

    /**
     * For debugging only: allows you to reset the flag to see the language screen again.
     */
    fun resetFirstRunFlag(context: Context) {
        getPreferences(context).edit().apply {
            remove(KEY_FIRST_RUN_COMPLETED)
            apply()
        }
    }
}
