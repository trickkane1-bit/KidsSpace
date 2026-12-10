package com.itoyu.kidsspace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PIN_STEPS = listOf(
    "「設定 → セキュリティとプライバシー → その他のセキュリティ設定」で「アプリ固定」をONにする",
    "キッズスペースを表示した状態で、「最近使ったアプリ」ボタン(|||)を押す",
    "キッズスペースのアイコンをタップして、「このアプリを固定」を選ぶ",
    "解除するときは、「戻る」と「最近使ったアプリ」を同時に長押しする",
)

/** 保護者用:アプリ固定の手順 */
@Composable
fun PinGuideScreen(onOpenSettings: () -> Unit, onDone: () -> Unit) {
    Scrim {
        Column(
            Modifier
                .align(Alignment.Center)
                .width(680.dp)
                .shadow(12.dp, RoundedCornerShape(36.dp))
                .background(Color.White, RoundedCornerShape(36.dp))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 24.dp),
        ) {
            Text(
                "アプリ固定のやり方",
                color = KidsColors.Text,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(14.dp))
            PIN_STEPS.forEachIndexed { i, step ->
                Row(
                    Modifier.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(30.dp)
                            .background(Color(0xFF3CB878), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${i + 1}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(step, color = KidsColors.Text, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "※ 項目名はOne UIのバージョンによって少し違うことがあります。",
                color = Color(0xFF6B7280),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PillButton("設定を開く", Color(0xFF3CB878), Color.White, onClick = onOpenSettings)
                PillButton("もどる", KidsColors.LightBlue, KidsColors.Blue, onClick = onDone)
            }
        }
    }
}
