package com.rrr.roshanads

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class Preference(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "StatusSaverPref"

        private const val LAST_AD_TIME = "last_ad_time"
    }


    var lastAdTime: Long
        get() = prefs.getLong(LAST_AD_TIME, 0L)
        set(value) = prefs.edit { putLong(LAST_AD_TIME, value) }

}