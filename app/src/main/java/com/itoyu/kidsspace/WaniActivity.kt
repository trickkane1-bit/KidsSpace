package com.itoyu.kidsspace

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.itoyu.kidsspace.audio.Bgm
import com.itoyu.kidsspace.audio.LocalSound
import com.itoyu.kidsspace.audio.SoundEngine
import com.itoyu.kidsspace.data.KidsSettings
import com.itoyu.kidsspace.ui.dressup.DressUpScreen

/** ワニッピのおきがえ(縦画面) */
class WaniActivity : ComponentActivity() {

    private lateinit var sound: SoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        sound = SoundEngine.get(this)
        val initial = KidsSettings.loadOutfit(this)

        setContent {
            var outfit by remember { mutableStateOf(initial) }
            CompositionLocalProvider(LocalSound provides sound) {
                DressUpScreen(
                    outfit = outfit,
                    onOutfitChange = { next ->
                        outfit = next
                        KidsSettings.saveOutfit(this@WaniActivity, next)
                    },
                    onHome = { finish() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        sound.request(Bgm.Dress)
    }

    override fun onPause() {
        super.onPause()
        sound.request(null)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
