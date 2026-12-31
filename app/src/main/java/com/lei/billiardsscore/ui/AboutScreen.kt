package com.lei.billiardsscore.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 版本信息（从 PackageManager 读，跟安装包一致） */
data class AppVersion(val name: String, val code: Long)

@Composable
fun rememberAppVersion(): AppVersion {
    val ctx = LocalContext.current
    return remember {
        try {
            val info = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            AppVersion(info.versionName ?: "", code)
        } catch (e: Exception) {
            AppVersion("", 0L)
        }
    }
}

private const val PROJECT_URL = "https://github.com/charleshuang13/billiards-score"

/** 关于页：软件版本 + 版权 + 作者 */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val ver = rememberAppVersion()
    val uriHandler = LocalUriHandler.current

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "关于",
                modifier = Modifier.weight(1f),
                fontSize = T.title,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
            TextButton(onClick = onBack) { Text("返回", color = TextSecondary) }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Space.l),
            verticalArrangement = Arrangement.spacedBy(Space.l),
        ) {
            Surface(color = Surface1, shape = ShapeCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Space.l),
                    verticalArrangement = Arrangement.spacedBy(Space.xs),
                ) {
                    Text("台球追分", fontSize = T.hero, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("记分器", fontSize = T.subtitle, color = TextSecondary)
                    Spacer(Modifier.height(Space.s))
                    Text(
                        "版本 v${ver.name}（build ${ver.code}）",
                        fontSize = T.body,
                        fontWeight = FontWeight.SemiBold,
                        color = OkGreen,
                    )
                    Text(
                        "打台球「追分」用的本地计分器：2 / 3 / 4 人、五种赢法自动算分、规则说明、对局历史。数据都存在手机本地，不联网、不上传。",
                        fontSize = T.caption,
                        color = TextSecondary,
                    )
                }
            }

            Surface(color = Surface1, shape = ShapeCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Space.l, vertical = Space.m),
                    verticalArrangement = Arrangement.spacedBy(Space.m),
                ) {
                    InfoLine("作者", "Lei")
                    InfoLine("版权", "© 2026 Lei · 保留所有权利")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { uriHandler.openUri(PROJECT_URL) },
                    ) {
                        Text("项目地址（点一下打开浏览器）", fontSize = T.caption, color = TextTertiary)
                        Text(
                            PROJECT_URL,
                            fontSize = T.body,
                            color = OkGreen,
                        )
                    }
                }
            }

            Text(
                "本软件免费使用。台球追分是民间玩法，各地规则不一样，具体以你们球房说好的为准。",
                fontSize = T.caption,
                color = TextSecondary,
            )

            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.28f),
            fontSize = T.caption,
            color = TextTertiary,
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.72f),
            fontSize = T.body,
            color = TextPrimary,
        )
    }
}
