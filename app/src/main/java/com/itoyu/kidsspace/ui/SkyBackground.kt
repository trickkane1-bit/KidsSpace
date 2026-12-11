package com.itoyu.kidsspace.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** 時間帯ごとの空の色 */
private data class SkyTheme(
    val top: Color,
    val bottom: Color,
    val sun: Color,
    val glow: Color,
    val sunY: Float,
    val hillBack: Color,
    val hillFront: Color,
    val cloudAlpha: Float,
    val night: Boolean,
)

private fun skyFor(t: LocalTime): SkyTheme {
    val m = t.hour * 60 + t.minute
    return when (m) {
        // あさ 5:00〜9:59
        in 300 until 600 -> SkyTheme(
            Color(0xFF7EC8F5), Color(0xFFFFE1B8), Color(0xFFFFD27A), Color(0x55FFE8A8),
            0.24f, Color(0xFF8BDB6A), Color(0xFF6CCB4E), 0.92f, false,
        )
        // ひる 10:00〜15:59
        in 600 until 960 -> SkyTheme(
            Color(0xFF4FC3F7), Color(0xFFB3E5FC), Color(0xFFFFE066), Color(0x55FFF59D),
            0.15f, Color(0xFF8BDB6A), Color(0xFF6CCB4E), 0.92f, false,
        )
        // ゆうがた 16:00〜18:29
        in 960 until 1110 -> SkyTheme(
            Color(0xFFFF9A76), Color(0xFFFFD39B), Color(0xFFFF7B54), Color(0x55FFB38A),
            0.30f, Color(0xFF7CC35B), Color(0xFF5AAE45), 0.8f, false,
        )
        // よる
        else -> SkyTheme(
            Color(0xFF1B2A5C), Color(0xFF3B4F8F), Color(0xFFFFF4C2), Color(0x33FFF4C2),
            0.15f, Color(0xFF2F6B4F), Color(0xFF255A40), 0.25f, true,
        )
    }
}

/** 星の位置(x, y, またたきのずれ) */
private val STARS: List<Triple<Float, Float, Float>> = Random(3).let { r ->
    List(34) { Triple(r.nextFloat(), r.nextFloat() * 0.62f, r.nextFloat()) }
}

/** 空・おひさま(おつきさま)・流れる雲・丘・お花の背景。時間帯で色が変わる */
@Composable
fun SkyBackground(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = LocalTime.now()
        }
    }
    val theme = skyFor(now)

    val t = rememberInfiniteTransition(label = "sky")
    val drift by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing)),
        label = "drift",
    )
    val sunPulse by t.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(2_200), RepeatMode.Reverse),
        label = "sun",
    )

    Canvas(modifier) {
        val w = size.width
        val h = size.height

        // 空
        drawRect(Brush.verticalGradient(listOf(theme.top, theme.bottom)))

        val sunPos = Offset(w * 0.30f, h * theme.sunY)
        if (theme.night) {
            // ほし(キラキラまたたく)
            for ((sx, sy, ph) in STARS) {
                val tw = 0.5f + 0.5f * sin(2 * PI * (drift * 20f + ph)).toFloat()
                drawCircle(
                    Color.White.copy(alpha = 0.3f + 0.7f * tw),
                    h * (0.004f + 0.004f * ph),
                    Offset(sx * w, sy * h),
                )
            }
            // おつきさま(三日月)
            drawCircle(theme.glow, h * 0.14f * sunPulse, sunPos)
            drawCircle(theme.sun, h * 0.08f, sunPos)
            drawCircle(
                lerp(theme.top, theme.bottom, theme.sunY),
                h * 0.07f,
                sunPos + Offset(h * 0.04f, -h * 0.02f),
            )
        } else {
            // おひさま
            drawCircle(theme.glow, h * 0.15f * sunPulse, sunPos)
            drawCircle(theme.sun, h * 0.09f, sunPos)
        }

        // 雲(ゆっくり右へ流れる)
        val clouds = listOf(
            Triple(0.05f, 0.12f, 1.0f),
            Triple(0.48f, 0.30f, 0.75f),
            Triple(0.82f, 0.08f, 1.15f),
        )
        for ((bx, by, sc) in clouds) {
            val x = (((bx + drift * 0.9f * sc) % 1.3f) - 0.15f) * w
            cloud(Offset(x, by * h), h * 0.09f * sc, theme.cloudAlpha)
        }

        // 丘
        drawOval(
            theme.hillBack,
            topLeft = Offset(-w * 0.2f, h * 0.70f),
            size = Size(w * 0.85f, h * 0.65f),
        )
        drawOval(
            theme.hillFront,
            topLeft = Offset(w * 0.35f, h * 0.76f),
            size = Size(w * 0.9f, h * 0.65f),
        )

        // お花
        val flowerAlpha = if (theme.night) 0.55f else 1f
        val flowers = listOf(
            Triple(0.08f, 0.93f, Color(0xFFFF8FB1)),
            Triple(0.22f, 0.88f, Color(0xFFFFE066)),
            Triple(0.40f, 0.95f, Color(0xFFFFFFFF)),
            Triple(0.63f, 0.92f, Color(0xFFFF8FB1)),
            Triple(0.80f, 0.96f, Color(0xFFB39DFF)),
            Triple(0.93f, 0.89f, Color(0xFFFFE066)),
        )
        for ((fx, fy, c) in flowers) {
            flower(Offset(fx * w, fy * h), h * 0.018f, c.copy(alpha = flowerAlpha))
        }
    }
}

private fun DrawScope.cloud(center: Offset, s: Float, alpha: Float) {
    val c = Color.White.copy(alpha = alpha)
    drawCircle(c, s * 0.5f, center)
    drawCircle(c, s * 0.38f, center + Offset(-s * 0.55f, s * 0.12f))
    drawCircle(c, s * 0.42f, center + Offset(s * 0.55f, s * 0.10f))
    drawRoundRect(
        c,
        topLeft = Offset(center.x - s * 0.9f, center.y),
        size = Size(s * 1.8f, s * 0.5f),
        cornerRadius = CornerRadius(s * 0.25f),
    )
}

private fun DrawScope.flower(center: Offset, r: Float, petal: Color) {
    val d = r * 1.1f
    drawCircle(petal, r, center + Offset(-d, 0f))
    drawCircle(petal, r, center + Offset(d, 0f))
    drawCircle(petal, r, center + Offset(0f, -d))
    drawCircle(petal, r, center + Offset(0f, d))
    drawCircle(Color(0xFFFFB300).copy(alpha = petal.alpha), r * 0.8f, center)
}
