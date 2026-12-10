package com.itoyu.kidsspace.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itoyu.kidsspace.audio.Se
import com.itoyu.kidsspace.data.KidApp

/** 保護者用:ホームに並べるアプリを選ぶ画面 */
@Composable
fun AppPickerScreen(
    allApps: List<KidApp>,
    allowed: Set<String>,
    onAllowedChange: (Set<String>) -> Unit,
    onDone: () -> Unit,
) {
    val selectedCount = allApps.count { it.key in allowed }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F8FF))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "アプリを選ぶ",
                    color = KidsColors.Text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    "${selectedCount}こ 選択中",
                    color = KidsColors.Blue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                PillButton("全部選ぶ", KidsColors.LightBlue, KidsColors.Blue) {
                    onAllowedChange(allApps.map { it.key }.toSet())
                }
                Spacer(Modifier.width(10.dp))
                PillButton("全部はずす", KidsColors.Pink, Color(0xFFD9534F)) {
                    onAllowedChange(emptySet())
                }
                Spacer(Modifier.width(10.dp))
                PillButton("完了", KidsColors.Blue, Color.White, onClick = onDone)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "チェックしたアプリだけが、キッズスペースのホームに表示されます。",
                color = Color(0xFF6B7280),
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(118.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp, end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(allApps, key = { it.key }) { app ->
                    val selected = app.key in allowed
                    PickTile(app = app, selected = selected) {
                        onAllowedChange(if (selected) allowed - app.key else allowed + app.key)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickTile(app: KidApp, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .background(if (selected) Color(0xFFDDEBFF) else Color.White, shape)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) KidsColors.Blue else KidsColors.Gray,
                shape = shape,
            )
            .bouncyClick(se = if (selected) Se.Unselect else Se.Select, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(60.dp),
            )
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-10).dp)
                        .size(26.dp)
                        .background(KidsColors.Blue, CircleShape)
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
        Spacer(Modifier.height(8.dp))
        Text(
            app.label,
            color = KidsColors.Text,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 丸い小さめのボタン */
@Composable
fun PillButton(
    text: String,
    background: Color,
    textColor: Color,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .background(background, RoundedCornerShape(50))
            .bouncyClick(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = textColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}
