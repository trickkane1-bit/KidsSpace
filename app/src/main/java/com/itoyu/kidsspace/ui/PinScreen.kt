package com.itoyu.kidsspace.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itoyu.kidsspace.audio.LocalSound
import com.itoyu.kidsspace.audio.Se
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** 保護者用パスワード(固定) */
const val PARENT_PIN = "1234"

@Composable
fun PinScreen(onSuccess: () -> Unit, onClose: () -> Unit) {
    val sound = LocalSound.current
    var input by remember { mutableStateOf("") }
    var errorCount by remember { mutableIntStateOf(0) }
    var success by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }

    // まちがえたら ブブーと鳴ってぶるぶる揺れ、入力をリセット
    LaunchedEffect(errorCount) {
        if (errorCount > 0) {
            sound.play(Se.Error)
            for (x in listOf(-24f, 24f, -16f, 16f, -8f, 8f, 0f)) shake.animateTo(x, tween(40))
            input = ""
        }
    }
    LaunchedEffect(success) {
        if (success) {
            sound.play(Se.Success)
            delay(300)
            onSuccess()
        }
    }

    val onDigit: (Char) -> Unit = { d ->
        if (!success && input.length < PARENT_PIN.length) {
            input += d
            if (input.length == PARENT_PIN.length) {
                if (input == PARENT_PIN) success = true else errorCount++
            }
        }
    }

    Scrim {
        Row(
            Modifier
                .align(Alignment.Center)
                .shadow(12.dp, RoundedCornerShape(36.dp))
                .background(Color.White, RoundedCornerShape(36.dp))
                .padding(horizontal = 36.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            // 左:説明と●●●●
            Column(
                Modifier.width(250.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(64.dp)
                        .background(KidsColors.LightBlue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = KidsColors.Blue,
                        modifier = Modifier.size(34.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "おうちのひと よう",
                    color = KidsColors.Text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (errorCount > 0) "ちがうみたい。もういちど！" else "パスワードを いれてね",
                    color = if (errorCount > 0) Color(0xFFE5484D) else KidsColors.Text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    Modifier.offset { IntOffset(shake.value.roundToInt(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    repeat(PARENT_PIN.length) { i ->
                        val filled = i < input.length
                        val color by animateColorAsState(
                            targetValue = when {
                                success -> Color(0xFF3CC46A)
                                filled -> KidsColors.Blue
                                else -> KidsColors.Gray
                            },
                            label = "dot",
                        )
                        Box(
                            Modifier
                                .size(22.dp)
                                .background(color, CircleShape),
                        )
                    }
                }
            }

            // 右:数字キー
            NumPad(
                onDigit = onDigit,
                onDelete = { if (!success) input = input.dropLast(1) },
                onClose = onClose,
            )
        }
    }
}

@Composable
private fun NumPad(onDigit: (Char) -> Unit, onDelete: () -> Unit, onClose: () -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("×", "0", "⌫"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                for (key in row) {
                    val isSpecial = key == "×" || key == "⌫"
                    Box(
                        Modifier
                            .size(62.dp)
                            .background(
                                if (isSpecial) KidsColors.Pink else KidsColors.LightBlue,
                                CircleShape,
                            )
                            .bouncyClick(se = if (isSpecial) Se.Tap else Se.Key) {
                                when (key) {
                                    "×" -> onClose()
                                    "⌫" -> onDelete()
                                    else -> onDigit(key[0])
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            key,
                            color = if (isSpecial) Color(0xFFD9534F) else KidsColors.Blue,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}
