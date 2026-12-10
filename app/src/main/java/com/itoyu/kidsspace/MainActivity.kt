package com.itoyu.kidsspace

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.itoyu.kidsspace.data.AppRepository
import com.itoyu.kidsspace.data.KidApp
import com.itoyu.kidsspace.ui.KidsSpaceApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * キッズスペースのホーム画面。
 * ホームアプリとして登録されるので、ホームボタンを押すとここに戻ってくる。
 */
class MainActivity : ComponentActivity() {

    /** null = 読み込み中 */
    private val apps = mutableStateOf<List<KidApp>?>(null)

    /** 値が変わるたびに、パスワード画面などを閉じてホームに戻す */
    private val resetSignal = mutableIntStateOf(0)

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

        // ホームでは「戻る」ボタンを無視する(パスワード画面などは画面側で閉じる)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })

        setContent {
            KidsSpaceApp(
                apps = apps.value,
                resetSignal = resetSignal.intValue,
                onLaunchApp = ::launchApp,
                onOpenHomeSettings = ::openHomeSettings,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        reloadApps()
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
            apps.value = list
        }
    }

    private fun launchApp(app: KidApp) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(app.component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { startActivity(intent) }
    }

    /** 「キッズスペースをおわる」:ホームアプリの選択画面を開く */
    private fun openHomeSettings() {
        val candidates = listOf(
            Intent(Settings.ACTION_HOME_SETTINGS),
            Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { startActivity(intent) }.isSuccess) return
        }
    }
}
