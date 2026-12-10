package com.itoyu.kidsspace.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.itoyu.kidsspace.audio.LocalSound
import com.itoyu.kidsspace.audio.Se

object KidsColors {
    val Blue = Color(0xFF2D6CDF)
    val LightBlue = Color(0xFFEAF4FF)
    val Pink = Color(0xFFFFE3E3)
    val Orange = Color(0xFFFF8A65)
    val Text = Color(0xFF3A3A4A)
    val Gray = Color(0xFFD6DCE5)
    val Scrim = Color(0x99001A33)
}

/** 白文字+影(空や丘の上でも読みやすい) */
val OutlinedWhite = TextStyle(
    color = Color.White,
    fontWeight = FontWeight.ExtraBold,
    shadow = Shadow(Color(0x66000000), Offset(0f, 3f), 6f),
)

/**
 * 押すとぷにっと縮んで、離すとぽよんと戻るクリック。
 * se で押したときの効果音を選べる(nullで無音)。
 */
@Composable
fun Modifier.bouncyClick(
    enabled: Boolean = true,
    se: Se? = Se.Tap,
    onClick: () -> Unit,
): Modifier {
    val sound = LocalSound.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "bounce",
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            onClick = {
                if (se != null) sound.play(se)
                onClick()
            },
        )
}

/** 後ろを暗くして、後ろのボタンを押せなくする全画面レイヤー */
@Composable
fun Scrim(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(KidsColors.Scrim)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        content = content,
    )
}
