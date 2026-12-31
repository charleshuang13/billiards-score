package com.lei.billiardsscore.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- 配色：墨绿台面 + 金色点缀

val Bg = Color(0xFF0F1A14)
val Surface1 = Color(0xFF17241C)
val Surface2 = Color(0xFF20332A)
val OutlineSoft = Color(0xFF2C4237)

val TextPrimary = Color(0xFFECF3EE)
val TextSecondary = Color(0xFF9DB3A6)
val TextTertiary = Color(0xFF6C8177)

/** 正分 / 选中 */
val OkGreen = Color(0xFF3DBE7A)
/** 负分 */
val BadRed = Color(0xFFE05B5B)
/** 强调（大金/黄金九） */
val Gold = Color(0xFFE8B84B)

val HeaderGradient = Brush.verticalGradient(listOf(Color(0xFF173024), Color(0xFF12251C)))

object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

object Radius {
    val s = 10.dp
    val m = 14.dp
    val l = 16.dp
    val xl = 20.dp
}

val ShapeSmall = RoundedCornerShape(Radius.s)
val ShapeCard = RoundedCornerShape(Radius.l)
val ShapePanel = RoundedCornerShape(Radius.xl)

object T {
    val hero = 26.sp
    val title = 22.sp
    val section = 16.sp
    val subtitle = 15.sp
    val body = 14.sp
    val caption = 12.sp
    val micro = 11.sp
}

private val DarkColors = darkColorScheme(
    primary = OkGreen,
    onPrimary = Color(0xFF04140B),
    primaryContainer = Color(0xFF1D3A2B),
    onPrimaryContainer = OkGreen,
    secondary = Gold,
    onSecondary = Color(0xFF1A1200),
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = BadRed,
)

private val AppTypography = Typography().let { base ->
    base.copy(
        headlineSmall = TextStyle(fontSize = T.title, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
        titleLarge = TextStyle(fontSize = T.section, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
        titleMedium = TextStyle(fontSize = T.subtitle, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontSize = T.body, lineHeight = 21.sp),
        bodyMedium = TextStyle(fontSize = T.body, lineHeight = 20.sp),
        bodySmall = TextStyle(fontSize = T.caption, lineHeight = 17.sp),
        labelLarge = TextStyle(fontSize = T.body, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
        labelSmall = TextStyle(fontSize = T.micro, lineHeight = 15.sp),
    )
}

private val AppShapes = Shapes(
    extraSmall = ShapeSmall,
    small = ShapeSmall,
    medium = ShapeCard,
    large = ShapeCard,
    extraLarge = ShapePanel,
)

@Composable
fun BilliardsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
