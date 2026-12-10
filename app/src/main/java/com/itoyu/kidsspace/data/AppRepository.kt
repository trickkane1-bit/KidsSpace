package com.itoyu.kidsspace.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** ホームに並べるアプリ1つぶんの情報 */
data class KidApp(
    val label: String,
    val component: ComponentName,
    val icon: ImageBitmap,
) {
    /** 保存用のID */
    val key: String get() = component.flattenToString()
}

object AppRepository {

    private const val ICON_PX = 192

    /** スマホに入っている「アプリ一覧に出るアプリ」を取得する(キッズスペース自身は除く) */
    fun load(context: Context): List<KidApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolved: List<ResolveInfo> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }

        return resolved
            .filter { it.activityInfo.packageName != context.packageName }
            .mapNotNull { info ->
                runCatching {
                    KidApp(
                        label = info.loadLabel(pm).toString(),
                        component = ComponentName(
                            info.activityInfo.packageName,
                            info.activityInfo.name,
                        ),
                        icon = info.loadIcon(pm).toBitmap(ICON_PX, ICON_PX).asImageBitmap(),
                    )
                }.getOrNull()
            }
            .sortedBy { it.label }
    }
}
