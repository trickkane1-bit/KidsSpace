package com.itoyu.kidsspace.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itoyu.kidsspace.audio.Se
import com.itoyu.kidsspace.data.KidApp
import com.itoyu.kidsspace.data.Outfit
import com.itoyu.kidsspace.ui.dressup.Frame
import com.itoyu.kidsspace.ui.dressup.drawWanippi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    apps: List<KidApp>?,
    outfit: Outfit,
    resetSignal: Int,
    onLaunchApp: (KidApp) -> Unit,
    onLockClick: () -> Unit,
    onWaniClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    // 起動中のアプリ(連打で何回も開かないように)
    var launchingKey by remember { mutableStateOf<String?>(null) }
    var waniBusy by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 16.dp),
    ) {
        // ── 上のバー:ワニッピ / 時計 / 鍵 ──
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            WaniButton(outfit = outfit) {
                if (!waniBusy) {
                    waniBusy = true
                    scope.launch {
                        delay(160)
                        onWaniClick()
                        delay(800)
                        waniBusy = false
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            ClockText()
            Spacer(Modifier.width(18.dp))
            LockButton(onClick = onLockClick)
        }

        Spacer(Modifier.height(6.dp))

        // ── アプリ一覧(ホームに戻るたびにぷよんと登場) ──
        when {
            apps == null -> CenterMessage("よみこみちゅう…", Modifier.weight(1f))
            apps.isEmpty() -> CenterMessage(
                "おうちのひとに アプリを えらんでもらってね",
                Modifier.weight(1f),
            )
            else -> key(resetSignal) {
                LazyHorizontalGrid(
                    rows = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    itemsIndexed(apps, key = { _, a -> a.key }) { i, app ->
                        AppTile(
                            app = app,
                            index = i,
                            launching = launchingKey == app.key,
                        ) {
                            if (launchingKey == null) {
                                launchingKey = app.key
                                scope.launch {
                                    delay(230)
                                    onLaunchApp(app)
                                    delay(700)
                                    launchingKey = null
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterMessage(text: String, modifier: Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(text, style = OutlinedWhite, fontSize = 28.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AppTile(app: KidApp, index: Int, launching: Boolean, onClick: () -> Unit) {
    // 登場:順番にぷよん
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(55L * index.coerceAtMost(14))
        appear.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 320f))
    }
    // 起動:ふわっと大きくなって消える
    val zoom by animateFloatAsState(if (launching) 1.35f else 1f, tween(220), label = "zoom")
    val fade by animateFloatAsState(if (launching) 0f else 1f, tween(220), label = "fade")

    Column(
        Modifier
            .width(112.dp)
            .graphicsLayer {
                val s = appear.value * zoom
                scaleX = s
                scaleY = s
                alpha = appear.value.coerceIn(0f, 1f) * fade
            }
            .bouncyClick(se = Se.Launch, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val shape = RoundedCornerShape(28.dp)
        Box(
            Modifier
                .size(92.dp)
                .shadow(6.dp, shape)
                .background(Color.White, shape)
                .padding(12.dp),
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = app.label,
            style = OutlinedWhite,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ClockText() {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(1_000)
        }
    }
    Text(
        text = now.format(DateTimeFormatter.ofPattern("H:mm")),
        style = OutlinedWhite,
        fontSize = 40.sp,
    )
}

@Composable
private fun LockButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(60.dp)
            .shadow(6.dp, CircleShape)
            .background(Color.White, CircleShape)
            .bouncyClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "保護者メニュー",
            tint = KidsColors.Blue,
            modifier = Modifier.size(30.dp),
        )
    }
}

/**
 * 左上のワニッピボタン。いまの格好のワニッピが顔を出している。
 * 押すとおきがえ画面(縦画面)を開く。
 */
@Composable
private fun WaniButton(outfit: Outfit, onClick: () -> Unit) {
    val t = rememberInfiniteTransition(label = "wani")
    val bob by t.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1_100), RepeatMode.Reverse),
        label = "bob",
    )
    Box(
        Modifier
            .graphicsLayer { translationY = bob * density }
            .size(84.dp)
            .shadow(6.dp, CircleShape)
            .background(Color(0xFFFFF3B0), CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .clip(CircleShape)
            .bouncyClick(se = Se.Boing, onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawWanippi(Frame.fit(size, 8f, -6f, 92f, 86f), outfit)
        }
    }
}
