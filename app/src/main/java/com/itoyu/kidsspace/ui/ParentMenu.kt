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

/** 保護者メニュー(作る順番1の時点では「おわる」だけ) */
@Composable
fun ParentMenu(onExitKidsSpace: () -> Unit, onClose: () -> Unit) {
    Scrim {
        Column(
            Modifier
                .align(Alignment.Center)
                .width(600.dp)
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
                    title = "キッズスペースを終わる",
                    body = "ホームアプリの設定が開きます。「One UI ホーム」を選ぶと、いつものホーム画面に戻ります。",
                    color = KidsColors.Orange,
                    enabled = true,
                    onClick = onExitKidsSpace,
                    modifier = Modifier.weight(1f),
                )
                MenuCard(
                    title = "アプリを選ぶ",
                    body = "子供に見せるアプリを選べるようにします。(次のバージョンで追加)",
                    color = Color(0xFFB0B8C4),
                    enabled = false,
                    onClick = {},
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
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .height(150.dp)
            .background(color, RoundedCornerShape(24.dp))
            .bouncyClick(enabled = enabled, onClick = onClick)
            .padding(18.dp),
    ) {
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(body, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
    }
}
