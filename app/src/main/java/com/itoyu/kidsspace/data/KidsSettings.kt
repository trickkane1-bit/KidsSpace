package com.itoyu.kidsspace.data

import android.content.Context

/** 保護者設定の保存(スマホ内) */
object KidsSettings {
    private const val PREFS = "kids_settings"
    private const val KEY_ALLOWED = "allowed_apps"

    /** ホームに出してよいアプリ(KidApp.key の集合) */
    fun loadAllowed(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_ALLOWED, emptySet())
            ?.toSet()
            ?: emptySet()

    fun saveAllowed(context: Context, allowed: Set<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_ALLOWED, allowed.toSet())
            .apply()
    }
}
