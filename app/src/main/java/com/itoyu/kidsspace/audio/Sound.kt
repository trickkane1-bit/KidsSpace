package com.itoyu.kidsspace.audio

import androidx.compose.runtime.staticCompositionLocalOf

/** 効果音の種類 */
enum class Se {
    Tap,      // ポン(ボタン)
    Launch,   // ぴゅーん☆(アプリ起動)
    Boing,    // ぽよん(ワニッピ)
    Key,      // ピッ(数字キー)
    Success,  // パスワード正解
    Error,    // ブブー
    Select,   // チェックを付ける
    Unselect, // チェックを外す
    DressUp,  // シャキーン(着せ替え用)
}

interface SoundPlayer {
    fun play(se: Se)
}

object NoSound : SoundPlayer {
    override fun play(se: Se) = Unit
}

/** どの画面からでも効果音を鳴らせるようにする */
val LocalSound = staticCompositionLocalOf<SoundPlayer> { NoSound }
