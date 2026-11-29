package com.timesaving.app

import android.content.Context

object TimeLimits {
    private const val PREFS = "time_saving_prefs"
    private const val MODE = "mode"
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun setLimit(context: Context, packageName: String, minutes: Int) {
        prefs(context).edit().putInt("limit_$packageName", minutes).apply()
    }
    fun getLimit(context: Context, packageName: String): Int =
        prefs(context).getInt("limit_$packageName", 0)

    fun setMode(context: Context, strict: Boolean) {
        prefs(context).edit().putBoolean(MODE, strict).apply()
    }
    fun isStrict(context: Context): Boolean = prefs(context).getBoolean(MODE, false)

    fun isLimited(context: Context, packageName: String) = getLimit(context, packageName) > 0
}
