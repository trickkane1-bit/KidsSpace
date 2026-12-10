package com.itoyu.kidsspace.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/** 空・おひさま・流れる雲・丘・お花の背景 */
@Composable
fun SkyBackground(modifier: Modifier = Modifier) {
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
        drawRect(Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFFB3E5FC))))

        // おひさま
        val sun = Offset(w * 0.30f, h * 0.15f)
        drawCircle(Color(0x55FFF59D), h * 0.15f * sunPulse, sun)
        drawCircle(Color(0xFFFFE066), h * 0.09f, sun)

        // 雲(ゆっくり右へ流れる)
        val clouds = listOf(
            Triple(0.05f, 0.12f, 1.0f),
            Triple(0.48f, 0.30f, 0.75f),
            Triple(0.82f, 0.08f, 1.15f),
        )
        for ((bx, by, sc) in clouds) {
            val x = (((bx + drift * 0.9f * sc) % 1.3f) - 0.15f) * w
            cloud(Offset(x, by * h), h * 0.09f * sc)
        }

        // 丘
        drawOval(
            Color(0xFF8BDB6A),
            topLeft = Offset(-w * 0.2f, h * 0.70f),
            size = Size(w * 0.85f, h * 0.65f),
        )
        drawOval(
            Color(0xFF6CCB4E),
            topLeft = Offset(w * 0.35f, h * 0.76f),
            size = Size(w * 0.9f, h * 0.65f),
        )

        // お花
        val flowers = listOf(
            Triple(0.08f, 0.93f, Color(0xFFFF8FB1)),
            Triple(0.22f, 0.88f, Color(0xFFFFE066)),
            Triple(0.40f, 0.95f, Color(0xFFFFFFFF)),
            Triple(0.63f, 0.92f, Color(0xFFFF8FB1)),
            Triple(0.80f, 0.96f, Color(0xFFB39DFF)),
            Triple(0.93f, 0.89f, Color(0xFFFFE066)),
        )
        for ((fx, fy, c) in flowers) flower(Offset(fx * w, fy * h), h * 0.018f, c)
    }
}

private fun DrawScope.cloud(center: Offset, s: Float) {
    val c = Color.White.copy(alpha = 0.92f)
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
    drawCircle(Color(0xFFFFB300), r * 0.8f, center)
}
