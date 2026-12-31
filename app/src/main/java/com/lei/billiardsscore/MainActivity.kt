package com.lei.billiardsscore

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.lei.billiardsscore.ui.BilliardsTheme
import com.lei.billiardsscore.ui.GameStore
import com.lei.billiardsscore.ui.ScoreApp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            BilliardsTheme {
                val ctx = LocalContext.current
                val store = remember { GameStore(ctx.applicationContext) }

                // 设置里的「屏幕常亮」：开着就给当前窗口挂 FLAG_KEEP_SCREEN_ON
                // 离开 App 自动失效（系统照常熄屏）
                val keepOn = store.state.keepScreenOn
                val keepUntil = store.state.keepScreenOnUntil
                DisposableEffect(keepOn) {
                    if (keepOn) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    onDispose { }
                }

                // 屏幕常亮限时：到点自动关掉（到期时间存了盘，重启 App 也能对上）
                LaunchedEffect(keepOn, keepUntil) {
                    if (keepOn && keepUntil > 0L) {
                        val remain = keepUntil - System.currentTimeMillis()
                        if (remain > 0) delay(remain)
                        store.update(store.state.copy(keepScreenOn = false, keepScreenOnUntil = 0L))
                    }
                }

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .systemBarsPadding(),
                ) {
                    ScoreApp(store)
                }
            }
        }
    }
}
