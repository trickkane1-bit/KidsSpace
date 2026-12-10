package com.itoyu.kidsspace.ui.dressup

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itoyu.kidsspace.audio.LocalSound
import com.itoyu.kidsspace.audio.Se
import com.itoyu.kidsspace.data.Category
import com.itoyu.kidsspace.data.Item
import com.itoyu.kidsspace.data.Outfit
import com.itoyu.kidsspace.data.SkinColor
import com.itoyu.kidsspace.ui.KidsColors
import com.itoyu.kidsspace.ui.PillButton
import com.itoyu.kidsspace.ui.bouncyClick
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val PUT_LINES = listOf("にあう？", "かわいい！", "うれしいな〜", "おしゃれでしょ！")
private val TAP_LINES = listOf("ワニッピだよ！", "くすぐったい〜", "えへへ", "あそぼう！")
private val ACCENT = Color(0xFFFF7AB6)
private val TITLE = Color(0xFF8A4FBF)

/** ワニッピのおきがえ画面(縦画面) */
@Composable
fun DressUpScreen(
    outfit: Outfit,
    onOutfitChange: (Outfit) -> Unit,
    onHome: () -> Unit,
) {
    val sound = LocalSound.current
    var tab by remember { mutableStateOf(Category.Hat) }
    var cheer by remember { mutableIntStateOf(0) }
    var speechText by remember { mutableStateOf("") }
    var speechVisible by remember { mutableStateOf(false) }

    LaunchedEffect(cheer) {
        if (speechVisible) {
            delay(1_800)
            speechVisible = false
        }
    }

    fun say(lines: List<String>) {
        speechText = lines.random()
        speechVisible = true
        cheer++
    }

    // put = true:着た(色を変えた) / false:脱いだ
    val wear: (Outfit, Boolean) -> Unit = { next, put ->
        onOutfitChange(next)
        if (put) {
            sound.play(Se.DressUp)
            say(PUT_LINES)
        } else {
            sound.play(Se.Unselect)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFE6F2), Color(0xFFE9E4FF)))),
    ) {
        PolkaDots(Modifier.fillMaxSize())

        Column(Modifier.fillMaxSize()) {
            // ── 上のバー ──
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .shadow(6.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .bouncyClick(onClick = onHome),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = "おうちにもどる",
                        tint = KidsColors.Blue,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "ワニッピの おきがえ",
                    color = TITLE,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.weight(1f))
                PillButton("ぜんぶ ぬぐ", Color.White, Color(0xFFD9534F)) {
                    val bare = outfit.naked()
                    if (bare != outfit) wear(bare, false)
                }
            }

            // ── ワニッピ ──
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                WanippiStage(
                    outfit = outfit,
                    cheer = cheer,
                    onTap = {
                        sound.play(Se.Boing)
                        say(TAP_LINES)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                )
                SpeechBubble(
                    visible = speechVisible,
                    text = speechText,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp),
                )
            }

            // ── おようふくだんす ──
            ClosetPanel(
                tab = tab,
                onTab = { tab = it },
                outfit = outfit,
                onWear = wear,
            )
        }
    }
}

/** ワニッピのふきだし */
@Composable
private fun SpeechBubble(visible: Boolean, text: String, modifier: Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + scaleIn(initialScale = 0.6f),
        exit = fadeOut(),
    ) {
        Box(
            Modifier
                .shadow(4.dp, RoundedCornerShape(20.dp))
                .background(Color.White, RoundedCornerShape(20.dp))
                .padding(horizontal = 22.dp, vertical = 10.dp),
        ) {
            Text(text, color = TITLE, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun PolkaDots(modifier: Modifier) {
    Canvas(modifier) {
        val step = 46.dp.toPx()
        val r = 5.dp.toPx()
        var row = 0
        var y = step / 2
        while (y < size.height) {
            var x = if (row % 2 == 0) step / 2 else step
            while (x < size.width) {
                drawCircle(Color(0x66FFFFFF), r, Offset(x, y))
                x += step
            }
            y += step * 0.8f
            row++
        }
    }
}

@Composable
private fun WanippiStage(
    outfit: Outfit,
    cheer: Int,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    // よろこびジャンプ(0→1で進む、1がおちついた状態)
    val jump = remember { Animatable(1f) }
    LaunchedEffect(cheer) {
        if (cheer > 0) {
            jump.snapTo(0f)
            jump.animateTo(1f, tween(650, easing = LinearEasing))
        }
    }
    // ゆらゆら呼吸
    val idle = rememberInfiniteTransition(label = "idle")
    val breathe by idle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_600), RepeatMode.Reverse),
        label = "breathe",
    )
    // まばたき
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2_200, 4_500))
            blink = true
            delay(140)
            blink = false
        }
    }

    Canvas(
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onTap,
        ),
    ) {
        val p = jump.value
        val hop = sin(PI * p).toFloat()
        val f = Frame.fit(size, -10f, -14f, 110f, 142f)

        // かげ
        val shadowW = 60f * (1f - 0.3f * hop)
        drawOval(
            Color(0x22000000),
            topLeft = f.p(50f - shadowW / 2f, 132f),
            size = f.sz(shadowW, 8f),
        )

        val lift = f.d(18f) * hop
        val b = breathe * 2f - 1f
        withTransform({
            translate(top = -lift)
            scale(scaleX = 1f - 0.012f * b, scaleY = 1f + 0.018f * b, pivot = f.p(50, 134))
        }) {
            drawWanippi(f, outfit, blink)
        }

        // キラキラ
        if (p < 1f) {
            val alpha = 1f - p
            for (i in 0 until 6) {
                val a = (i * 60.0 + 30.0 * p) * PI / 180.0
                val r = 42f + 26f * p
                val cx = 50f + (r * cos(a)).toFloat()
                val cy = 70f + (r * 0.9f * sin(a)).toFloat()
                drawPath(
                    f.star(cx, cy, 5.5f * (1f - p * 0.4f), 2.3f),
                    Color(0xFFFFC93C).copy(alpha = alpha),
                )
            }
        }
    }
}

@Composable
private fun ClosetPanel(
    tab: Category,
    onTab: (Category) -> Unit,
    outfit: Outfit,
    onWear: (Outfit, Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, shape)
            .background(Color.White, shape)
            .padding(top = 14.dp, bottom = 28.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Category.entries.forEach { c -> TabChip(c, c == tab) { onTab(c) } }
        }
        Spacer(Modifier.height(14.dp))
        LazyRow(
            Modifier
                .fillMaxWidth()
                .height(124.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (tab == Category.BodyColor) {
                items(SkinColor.entries) { sc ->
                    ColorTile(sc, outfit.skin == sc) {
                        if (outfit.skin != sc) onWear(outfit.copy(skin = sc), true)
                    }
                }
            } else {
                item {
                    TakeOffTile(enabled = outfit.worn(tab) != null) {
                        onWear(outfit.without(tab), false)
                    }
                }
                items(Item.entries.filter { it.category == tab }) { thing ->
                    val on = outfit.worn(tab) == thing
                    ItemTile(thing, on) { onWear(outfit.toggle(thing), !on) }
                }
            }
        }
    }
}

@Composable
private fun TabChip(c: Category, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.bouncyClick(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(54.dp)
                .background(if (selected) Color(0xFFFFE0F0) else Color(0xFFF3F4F6), CircleShape)
                .then(if (selected) Modifier.border(3.dp, ACCENT, CircleShape) else Modifier)
                .padding(9.dp),
        ) {
            Canvas(Modifier.fillMaxSize()) { drawCategoryIcon(c) }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            c.label,
            color = if (selected) ACCENT else KidsColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun ItemTile(item: Item, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(92.dp)
            .bouncyClick(se = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(84.dp)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(if (selected) Color(0xFFFFE0F0) else Color(0xFFF7F7FA), CircleShape)
                    .border(
                        if (selected) 3.dp else 2.dp,
                        if (selected) ACCENT else Color(0xFFE5E7EB),
                        CircleShape,
                    )
                    .padding(14.dp),
            ) {
                Canvas(Modifier.fillMaxSize()) { drawItemPreview(item) }
            }
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(26.dp)
                        .background(ACCENT, CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            item.label,
            color = KidsColors.Text,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TakeOffTile(enabled: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(92.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .bouncyClick(enabled = enabled, se = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(84.dp)
                .background(Color(0xFFFFF1F1), CircleShape)
                .border(2.dp, Color(0xFFFFC9C9), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "ぬぐ",
                tint = Color(0xFFE5484D),
                modifier = Modifier.size(38.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "ぬぐ",
            color = KidsColors.Text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ColorTile(sc: SkinColor, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(84.dp)
            .bouncyClick(se = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(80.dp)
                .then(if (selected) Modifier.border(3.dp, ACCENT, CircleShape) else Modifier)
                .padding(6.dp)
                .background(sc.base, CircleShape)
                .border(3.dp, Color.White, CircleShape),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            sc.label,
            color = if (selected) ACCENT else KidsColors.Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
