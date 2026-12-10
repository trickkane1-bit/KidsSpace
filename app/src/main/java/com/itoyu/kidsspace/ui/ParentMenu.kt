package com.itoyu.kidsspace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 保護者メニュー */
@Composable
fun ParentMenu(
    onPickApps: () -> Unit,
    onPinGuide: () -> Unit,
    onExitKidsSpace: () -> Unit,
    onClose: () -> Unit,
) {
    Scrim {
        Column(
            Modifier
                .align(Alignment.Center)
                .width(720.dp)
                .shadow(12.dp, RoundedCornerShape(36.dp))
                .background(Color.White, RoundedCornerShape(36.dp))
                .padding(28.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "保護者メニュー",
                    color = KidsColors.Text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .size(48.dp)
                        .background(KidsColors.Pink, CircleShape)
                        .bouncyClick(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("×", color = Color(0xFFD9534F), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MenuCard(
                    title = "アプリを選ぶ",
                    body = "ホームに並べるアプリを選びます。チェックしたアプリだけが表示されます。",
                    color = Color(0xFF5B8DEF),
                    onClick = onPickApps,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = "アプリ固定のやり方",
                    body = "子供がほかのアプリに移れないようにする「アプリ固定」の手順です。",
                    color = Color(0xFF3CB878),
                    onClick = onPinGuide,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = "キッズスペースを終わる",
                    body = "ホームアプリの設定が開きます。「One UI ホーム」を選ぶと元に戻ります。",
                    color = KidsColors.Orange,
                    onClick = onExitKidsSpace,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MenuCard(
    title: String,
    body: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .height(170.dp)
            .background(color, RoundedCornerShape(24.dp))
            .bouncyClick(onClick = onClick)
            .padding(18.dp),
    ) {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(body, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
