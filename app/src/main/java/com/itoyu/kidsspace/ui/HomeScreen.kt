package com.itoyu.kidsspace.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itoyu.kidsspace.audio.Se
import com.itoyu.kidsspace.data.KidApp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    apps: List<KidApp>?,
    onLaunchApp: (KidApp) -> Unit,
    onLockClick: () -> Unit,
) {
    var showBubble by remember { mutableStateOf(false) }
    LaunchedEffect(showBubble) {
        if (showBubble) {
            delay(2_500)
            showBubble = false
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 16.dp),
    ) {
        // ── 上のバー:ワニッピ / 時計 / 鍵 ──
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            WaniButton(onClick = { showBubble = true })
            AnimatedVisibility(
                visible = showBubble,
                enter = fadeIn() + scaleIn(initialScale = 0.6f),
                exit = fadeOut() + scaleOut(targetScale = 0.6f),
            ) {
                SpeechBubble("ワニッピ、もうすぐ あそびにくるよ！")
            }
            Spacer(Modifier.weight(1f))
            ClockText()
            Spacer(Modifier.width(18.dp))
            LockButton(onClick = onLockClick)
        }

        Spacer(Modifier.height(6.dp))

        // ── アプリ一覧 ──
        when {
            apps == null -> CenterMessage("よみこみちゅう…", Modifier.weight(1f))
            apps.isEmpty() -> CenterMessage(
                "おうちのひとに アプリを えらんでもらってね",
                Modifier.weight(1f),
            )
            else -> LazyHorizontalGrid(
                rows = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                items(apps, key = { it.key }) { app ->
                    AppTile(app = app, onClick = { onLaunchApp(app) })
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
private fun AppTile(app: KidApp, onClick: () -> Unit) {
    Column(
        Modifier
            .width(112.dp)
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

@Composable
private fun SpeechBubble(text: String) {
    Box(
        Modifier
            .padding(start = 12.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(text, color = KidsColors.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * 左上のワニッピボタン(仮)。
 * ふわふわ上下に揺れる。着せ替え画面は「作る順番4」で追加する。
 */
@Composable
private fun WaniButton(onClick: () -> Unit) {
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
            .size(78.dp)
            .shadow(6.dp, CircleShape)
            .background(Color(0xFFFFF3B0), CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .bouncyClick(se = Se.Boing, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        WaniFace(Modifier.fillMaxSize().padding(10.dp))
    }
}

/** ワニッピの顔(仮デザイン・オリジナル) */
@Composable
private fun WaniFace(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val green = Color(0xFF4CB963)
        val dark = Color(0xFF2E8B45)

        // 頭と鼻先
        drawRoundRect(
            green,
            topLeft = Offset(w * 0.05f, h * 0.38f),
            size = Size(w * 0.90f, h * 0.42f),
            cornerRadius = CornerRadius(h * 0.21f),
        )
        // 目のでっぱり
        drawCircle(green, w * 0.17f, Offset(w * 0.32f, h * 0.36f))
        drawCircle(green, w * 0.17f, Offset(w * 0.62f, h * 0.36f))
        // 目
        drawCircle(Color.White, w * 0.11f, Offset(w * 0.32f, h * 0.34f))
        drawCircle(Color.White, w * 0.11f, Offset(w * 0.62f, h * 0.34f))
        drawCircle(Color(0xFF2B2B2B), w * 0.055f, Offset(w * 0.34f, h * 0.36f))
        drawCircle(Color(0xFF2B2B2B), w * 0.055f, Offset(w * 0.64f, h * 0.36f))
        // 鼻の穴
        drawCircle(dark, w * 0.03f, Offset(w * 0.80f, h * 0.50f))
        drawCircle(dark, w * 0.03f, Offset(w * 0.88f, h * 0.50f))
        // にっこり口
        drawArc(
            dark,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.40f),
            size = Size(w * 0.52f, h * 0.30f),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round),
        )
        // ほっぺ
        drawCircle(Color(0xCCFF9EB5), w * 0.065f, Offset(w * 0.16f, h * 0.62f))
    }
}
