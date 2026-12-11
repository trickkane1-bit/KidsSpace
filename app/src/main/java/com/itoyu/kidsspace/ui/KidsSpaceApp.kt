package com.itoyu.kidsspace.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import com.itoyu.kidsspace.data.Outfit

private enum class Overlay { None, Pin, Parent, AppPicker, PinGuide }

@Composable
fun KidsSpaceApp(
    allApps: List<KidApp>?,
    allowed: Set<String>,
    onAllowedChange: (Set<String>) -> Unit,
    outfit: Outfit,
    bgmOn: Boolean,
    seOn: Boolean,
    onBgmChange: (Boolean) -> Unit,
    onSeChange: (Boolean) -> Unit,
    resetSignal: Int,
    onLaunchApp: (KidApp) -> Unit,
    onOpenWani: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
) {
    var overlay by remember { mutableStateOf(Overlay.None) }

    // ホームボタンや別アプリ起動から戻ってきたら、いつものホーム画面にする
    LaunchedEffect(resetSignal) { overlay = Overlay.None }

    // 「戻る」:設定の中なら保護者メニューへ、それ以外はホームへ
    BackHandler(enabled = overlay != Overlay.None) {
        overlay = when (overlay) {
            Overlay.AppPicker, Overlay.PinGuide -> Overlay.Parent
            else -> Overlay.None
        }
    }

    // 保護者が選んだアプリだけをホームに出す
    val homeApps = remember(allApps, allowed) { allApps?.filter { it.key in allowed } }

    Box(Modifier.fillMaxSize()) {
        SkyBackground(Modifier.fillMaxSize())

        HomeScreen(
            apps = homeApps,
            outfit = outfit,
            resetSignal = resetSignal,
            onLaunchApp = onLaunchApp,
            onLockClick = { overlay = Overlay.Pin },
            onWaniClick = onOpenWani,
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
                bgmOn = bgmOn,
                seOn = seOn,
                onBgmChange = onBgmChange,
                onSeChange = onSeChange,
                onPickApps = { overlay = Overlay.AppPicker },
                onPinGuide = { overlay = Overlay.PinGuide },
                onExitKidsSpace = onOpenHomeSettings,
                onClose = { overlay = Overlay.None },
            )
        }

        AnimatedVisibility(
            visible = overlay == Overlay.AppPicker,
            enter = fadeIn(tween(200)) + slideInVertically(tween(250)) { it / 8 },
            exit = fadeOut(tween(150)),
        ) {
            AppPickerScreen(
                allApps = allApps.orEmpty(),
                allowed = allowed,
                onAllowedChange = onAllowedChange,
                onDone = { overlay = Overlay.Parent },
            )
        }

        AnimatedVisibility(
            visible = overlay == Overlay.PinGuide,
            enter = fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.92f),
            exit = fadeOut(tween(150)),
        ) {
            PinGuideScreen(
                onOpenSettings = onOpenSecuritySettings,
                onDone = { overlay = Overlay.Parent },
            )
        }
    }
}
