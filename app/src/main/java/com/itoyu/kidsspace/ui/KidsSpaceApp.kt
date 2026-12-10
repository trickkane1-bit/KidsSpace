package com.itoyu.kidsspace.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.itoyu.kidsspace.data.KidApp

private enum class Overlay { None, Pin, Parent }

@Composable
fun KidsSpaceApp(
    apps: List<KidApp>?,
    resetSignal: Int,
    onLaunchApp: (KidApp) -> Unit,
    onOpenHomeSettings: () -> Unit,
) {
    var overlay by remember { mutableStateOf(Overlay.None) }

    // ホームボタンや別アプリ起動から戻ってきたら、いつものホーム画面にする
    LaunchedEffect(resetSignal) { overlay = Overlay.None }

    // パスワード画面・保護者メニューは「戻る」で閉じる
    BackHandler(enabled = overlay != Overlay.None) { overlay = Overlay.None }

    Box(Modifier.fillMaxSize()) {
        SkyBackground(Modifier.fillMaxSize())

        HomeScreen(
            apps = apps,
            onLaunchApp = onLaunchApp,
            onLockClick = { overlay = Overlay.Pin },
        )

        AnimatedVisibility(
            visible = overlay == Overlay.Pin,
            enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.92f),
            exit = fadeOut(tween(150)),
        ) {
            PinScreen(
                onSuccess = { overlay = Overlay.Parent },
                onClose = { overlay = Overlay.None },
            )
        }

        AnimatedVisibility(
            visible = overlay == Overlay.Parent,
            enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.92f),
            exit = fadeOut(tween(150)),
        ) {
            ParentMenu(
                onExitKidsSpace = onOpenHomeSettings,
                onClose = { overlay = Overlay.None },
            )
        }
    }
}
