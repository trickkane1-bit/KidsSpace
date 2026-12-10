package com.itoyu.kidsspace.data

import android.content.Context
import android.content.SharedPreferences

/** 保護者設定の保存(スマホ内) */
object KidsSettings {
    private const val PREFS = "kids_settings"
    private const val KEY_ALLOWED = "allowed_apps"
    private const val KEY_BGM = "bgm_on"
    private const val KEY_SE = "se_on"
    private const val KEY_OUTFIT = "wani_outfit"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** ホームに出してよいアプリ(KidApp.key の集合) */
    fun loadAllowed(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_ALLOWED, emptySet())?.toSet() ?: emptySet()

    fun saveAllowed(context: Context, allowed: Set<String>) {
        prefs(context).edit().putStringSet(KEY_ALLOWED, allowed.toSet()).apply()
    }

    fun loadBgm(context: Context): Boolean = prefs(context).getBoolean(KEY_BGM, true)
    fun saveBgm(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_BGM, on).apply()
    }

    fun loadSe(context: Context): Boolean = prefs(context).getBoolean(KEY_SE, true)
    fun saveSe(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_SE, on).apply()
    }

    /** ワニッピの格好 */
    fun loadOutfit(context: Context): Outfit = Outfit.decode(prefs(context).getString(KEY_OUTFIT, null))
    fun saveOutfit(context: Context, outfit: Outfit) {
        prefs(context).edit().putString(KEY_OUTFIT, outfit.encode()).apply()
    }
}
