package com.itoyu.kidsspace

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.itoyu.kidsspace.audio.Bgm
import com.itoyu.kidsspace.audio.LocalSound
import com.itoyu.kidsspace.audio.SoundEngine
import com.itoyu.kidsspace.data.AppRepository
import com.itoyu.kidsspace.data.KidApp
import com.itoyu.kidsspace.data.KidsSettings
import com.itoyu.kidsspace.data.Outfit
import com.itoyu.kidsspace.ui.KidsSpaceApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * キッズスペースのホーム画面。
 * ホームアプリとして登録されるので、ホームボタンを押すとここに戻ってくる。
 */
class MainActivity : ComponentActivity() {

    /** スマホに入っている全アプリ(null = 読み込み中) */
    private val allApps = mutableStateOf<List<KidApp>?>(null)

    /** 保護者が選んだ「ホームに出すアプリ」 */
    private val allowed = mutableStateOf<Set<String>>(emptySet())

    private val bgmOn = mutableStateOf(true)
    private val seOn = mutableStateOf(true)

    /** ワニッピのいまの格好(ホームのボタンにも反映) */
    private val outfit = mutableStateOf(Outfit())

    /** 値が変わるたびに、パスワード画面などを閉じてホームに戻す */
    private val resetSignal = mutableIntStateOf(0)

    private lateinit var sound: SoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // パンチホール部分まで絵を広げる
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        allowed.value = KidsSettings.loadAllowed(this)
        bgmOn.value = KidsSettings.loadBgm(this)
        seOn.value = KidsSettings.loadSe(this)

        sound = SoundEngine.get(this).apply {
            bgmEnabled = bgmOn.value
            seEnabled = seOn.value
        }
        lifecycleScope.launch { sound.prepare() }

        // ホームでは「戻る」ボタンを無視する(パスワード画面などは画面側で閉じる)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })

        setContent {
            CompositionLocalProvider(LocalSound provides sound) {
                KidsSpaceApp(
                    allApps = allApps.value,
                    allowed = allowed.value,
                    onAllowedChange = ::updateAllowed,
                    outfit = outfit.value,
                    bgmOn = bgmOn.value,
                    seOn = seOn.value,
                    onBgmChange = ::updateBgm,
                    onSeChange = ::updateSe,
                    resetSignal = resetSignal.intValue,
                    onLaunchApp = ::launchApp,
                    onOpenWani = ::openWani,
                    onOpenHomeSettings = ::openHomeSettings,
                    onOpenSecuritySettings = ::openSecuritySettings,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        reloadApps()
        outfit.value = KidsSettings.loadOutfit(this)
        sound.request(Bgm.Home)
    }

    override fun onPause() {
        super.onPause()
        sound.request(null)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // キッズスペース表示中にホームボタンが押された
        resetSignal.intValue++
    }

    override fun onStop() {
        super.onStop()
        resetSignal.intValue++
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

    private fun reloadApps() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) { AppRepository.load(this@MainActivity) }
            allApps.value = list
        }
    }

    private fun updateAllowed(next: Set<String>) {
        allowed.value = next
        KidsSettings.saveAllowed(this, next)
    }

    private fun updateBgm(on: Boolean) {
        bgmOn.value = on
        sound.bgmEnabled = on
        KidsSettings.saveBgm(this, on)
    }

    private fun updateSe(on: Boolean) {
        seOn.value = on
        sound.seEnabled = on
        KidsSettings.saveSe(this, on)
    }

    private fun launchApp(app: KidApp) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(app.component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { startActivity(intent) }
    }

    /** ワニッピのおきがえ画面を開く */
    private fun openWani() {
        startActivity(Intent(this, WaniActivity::class.java))
    }

    /** 「キッズスペースを終わる」:ホームアプリの選択画面を開く */
    private fun openHomeSettings() {
        openFirst(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    /** 「アプリ固定」の設定がある画面を開く */
    private fun openSecuritySettings() {
        openFirst(
            Intent(Settings.ACTION_SECURITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
    }

    private fun openFirst(vararg candidates: Intent) {
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { startActivity(intent) }.isSuccess) return
        }
    }
}
