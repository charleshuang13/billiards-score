package com.lei.billiardsscore.ui

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

/** 玩家曲线颜色（最多 4 人） */
private val PlayerLineColors = listOf(
    Color(0xFF3DBE7A), // 绿
    Color(0xFFE8B84B), // 金
    Color(0xFF5AA9E6), // 蓝
    Color(0xFFC98BF0), // 紫
)

// ---------------------------------------------------------------- 数据计算（纯函数）

/** 每局结束后的累计分：series[玩家][k]，k = 0 是开局前的 0 分，k = n 是第 n 局结束后 */
fun cumulativeSeries(playerCount: Int, entries: List<Entry>): List<List<Int>> {
    val out = List(playerCount) { mutableListOf(0) }
    val run = IntArray(playerCount)
    entries.forEach { e ->
        for (i in 0 until playerCount) {
            if (i < e.deltas.size) run[i] += e.deltas[i]
            out[i].add(run[i])
        }
    }
    return out
}

/** 每人每局的分值变化合在一起的统计：均值 / 标准差 / 每个分值出现多少次 */
data class DeltaDist(
    val counts: List<Pair<Int, Int>>,
    val total: Int,
    val mean: Double,
    val std: Double,
)

fun deltaDist(entries: List<Entry>): DeltaDist {
    val all = entries.flatMap { it.deltas }
    val n = all.size
    if (n == 0) return DeltaDist(emptyList(), 0, 0.0, 0.0)
    val mean = all.sum().toDouble() / n
    val variance = if (n > 1) all.sumOf { (it - mean) * (it - mean) } / (n - 1) else 0.0
    val counts = all.groupingBy { it }.eachCount().toSortedMap().map { it.key to it.value }
    return DeltaDist(counts, n, mean, sqrt(variance))
}

// ---------------------------------------------------------------- 页面

@Composable
fun ChartsScreen(store: GameStore, onBack: () -> Unit) {
    val state = store.state
    val history = store.history
    val entries = state.entries
    var allScope by remember { mutableStateOf(false) }

    val series = remember(state.players, entries) {
        cumulativeSeries(state.players.size, entries)
    }
    val dist = remember(entries, history, allScope) {
        val src = if (allScope) history.flatMap { it.entries } + entries else entries
        deltaDist(src)
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "曲线",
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
            // ---------------- 累计分数走势
            Surface(color = Surface1, shape = ShapeCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Space.m),
                    verticalArrangement = Arrangement.spacedBy(Space.s),
                ) {
                    Text("累计分数走势", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        "本场每一局结束后的累计比分（横轴是局数）",
                        fontSize = T.caption,
                        color = TextSecondary,
                    )
                    if (entries.isEmpty()) {
                        Text(
                            "本场还没记分。记几局之后，这里会画出每个人的分数曲线。",
                            fontSize = T.body,
                            color = TextTertiary,
                        )
                    } else {
                        TrendChart(series)
                        PlayerLegend(state.players, series)
                    }
                }
            }

            // ---------------- 分值分布
            Surface(color = Surface1, shape = ShapeCard) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Space.m),
                    verticalArrangement = Arrangement.spacedBy(Space.s),
                ) {
                    Text("每局分值分布", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        "每局里、每个人的分值变化各算一个样本（没得分的 0 也算）",
                        fontSize = T.caption,
                        color = TextSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                        listOf(false to "本场", true to "全部对局").forEach { (all, label) ->
                            val sel = all == allScope
                            Surface(
                                onClick = { allScope = all },
                                modifier = Modifier.weight(1f),
                                shape = ShapeCard,
                                color = if (sel) OkGreen else Surface1,
                                border = BorderStroke(1.dp, if (sel) OkGreen else OutlineSoft),
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Space.s),
                                    fontSize = T.body,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (sel) Color(0xFF04140B) else TextPrimary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                    }
                    if (dist.total == 0) {
                        Text(
                            "还没有样本。记几局之后这里会画出分布图。",
                            fontSize = T.body,
                            color = TextTertiary,
                        )
                    } else {
                        DistributionChart(dist)
                        Text(
                            "样本 ${dist.total} 个 · 均值 ${signed1(dist.mean)} · 标准差 ${oneDecimal(dist.std)}",
                            fontSize = T.caption,
                            color = TextSecondary,
                        )
                        Text(
                            "金线 = 按这组数据的均值和标准差拟合的正态曲线",
                            fontSize = T.micro,
                            color = TextTertiary,
                        )
                    }
                }
            }

            Text(
                "单局的分值是几个固定档位，离散的；局数越多，累计分数（走势图）和每局分值（分布图）才会慢慢往中间聚，看起来像钟形。",
                fontSize = T.caption,
                color = TextTertiary,
            )

            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun PlayerLegend(players: List<String>, series: List<List<Int>>) {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        players.forEachIndexed { i, name ->
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(PlayerLineColors[i % PlayerLineColors.size], CircleShape)
                )
                Spacer(Modifier.width(4.dp))
                val last = series.getOrNull(i)?.lastOrNull() ?: 0
                Text(
                    text = "$name ${if (last > 0) "+$last" else "$last"}",
                    fontSize = T.caption,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- 图表

@Composable
private fun TrendChart(series: List<List<Int>>, modifier: Modifier = Modifier) {
    val labelColor = TextTertiary.toArgb()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        if (series.isEmpty() || series[0].size <= 1) return@Canvas
        val n = series[0].size - 1

        // Y 轴范围：包住 0，留一点上下边距，再对齐到整步长
        val values = series.flatten()
        val lo = min(values.min(), 0).toDouble()
        val hi = max(values.max(), 0).toDouble()
        val pad0 = if (hi - lo < 1.0) 1.0 else (hi - lo) * 0.08
        val step = niceStep((hi - lo + 2 * pad0) / 4.0)
        val yLo = floor((lo - pad0) / step) * step
        val yHi = ceil((hi + pad0) / step) * step

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = 10.sp.toPx()
        }
        fun tickText(v: Double): String = if (abs(v) < 1e-6) "0" else v.toInt().toString()

        var maxLabelW = 0f
        var t = yLo
        while (t <= yHi + 1e-6) {
            maxLabelW = max(maxLabelW, paint.measureText(tickText(t)))
            t += step
        }

        val right = 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = 18.dp.toPx()
        val left = maxLabelW + 8.dp.toPx()
        val plotW = size.width - left - right
        val plotH = size.height - top - bottom
        if (plotW <= 0 || plotH <= 0) return@Canvas

        fun yOf(v: Double): Float = top + ((yHi - v) / (yHi - yLo) * plotH).toFloat()
        fun xOf(k: Int): Float = left + plotW * k / n

        // 横向网格 + 刻度
        t = yLo
        while (t <= yHi + 1e-6) {
            val y = yOf(t)
            drawLine(OutlineSoft.copy(alpha = 0.6f), Offset(left, y), Offset(left + plotW, y), strokeWidth = 1.dp.toPx() / 2f)
            val label = tickText(t)
            drawContext.canvas.nativeCanvas.drawText(
                label,
                left - 4.dp.toPx() - paint.measureText(label),
                y + 4.dp.toPx(),
                paint,
            )
            t += step
        }

        // 0 分线（虚线，更明显）
        if (yLo < 0.0 && yHi > 0.0) {
            drawLine(
                color = TextTertiary,
                start = Offset(left, yOf(0.0)),
                end = Offset(left + plotW, yOf(0.0)),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
        }

        // 每个人的曲线
        series.forEachIndexed { pi, vals ->
            val color = PlayerLineColors[pi % PlayerLineColors.size]
            var prev: Offset? = null
            vals.forEachIndexed { k, v ->
                val p = Offset(xOf(k), yOf(v.toDouble()))
                val q = prev
                if (q != null) {
                    drawLine(color, q, p, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                prev = p
            }
            if (n <= 40) {
                vals.forEachIndexed { k, v ->
                    drawCircle(color, radius = 2.5.dp.toPx(), center = Offset(xOf(k), yOf(v.toDouble())))
                }
            }
        }

        // 横轴刻度：0 / 中间 / 末局
        val baseY = size.height - 3.dp.toPx()
        drawContext.canvas.nativeCanvas.drawText("0", left, baseY, paint)
        if (n >= 4) {
            val mid = n / 2
            val txt = "$mid"
            drawContext.canvas.nativeCanvas.drawText(txt, xOf(mid) - paint.measureText(txt) / 2f, baseY, paint)
        }
        val endTxt = "$n 局"
        drawContext.canvas.nativeCanvas.drawText(endTxt, left + plotW - paint.measureText(endTxt), baseY, paint)
    }
}

@Composable
private fun DistributionChart(dist: DeltaDist, modifier: Modifier = Modifier) {
    val labelColor = TextTertiary.toArgb()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        if (dist.counts.isEmpty()) return@Canvas

        val lo = dist.counts.first().first - 0.5
        val hi = dist.counts.last().first + 0.5
        val span = (hi - lo).coerceAtLeast(1.0)

        // 正态曲线：组距 = 1，所以每个分值处的期望计数 = 样本数 × 概率密度
        val curve: List<Pair<Double, Double>> = if (dist.std > 1e-9) {
            (0..240).map { i ->
                val x = lo + span * i / 240.0
                val d = x - dist.mean
                val pdf = exp(-(d * d) / (2 * dist.std * dist.std)) / (dist.std * sqrt(2 * Math.PI))
                x to pdf * dist.total
            }
        } else {
            emptyList()
        }

        val maxCount = dist.counts.maxOf { it.second }.toDouble()
        val maxCurve = curve.maxOfOrNull { it.second } ?: 0.0
        val yMax = max(maxCount, maxCurve) * 1.18 + 1e-6

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = 10.sp.toPx()
        }
        val step = niceStep(yMax / 3.0)
        var maxLabelW = paint.measureText("$step")
        var tick = 0
        while (tick <= yMax) {
            maxLabelW = max(maxLabelW, paint.measureText("$tick"))
            tick += step
        }

        val right = 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = 18.dp.toPx()
        val left = maxLabelW + 8.dp.toPx()
        val plotW = size.width - left - right
        val plotH = size.height - top - bottom
        if (plotW <= 0 || plotH <= 0) return@Canvas

        fun yOf(v: Double): Float = top + ((1.0 - v / yMax) * plotH).toFloat()
        fun xOf(v: Double): Float = left + ((v - lo) / span * plotW).toFloat()

        // 横向网格 + 次数刻度
        tick = 0
        while (tick <= yMax) {
            val y = yOf(tick.toDouble())
            drawLine(OutlineSoft.copy(alpha = 0.6f), Offset(left, y), Offset(left + plotW, y), strokeWidth = 1.dp.toPx() / 2f)
            val label = "$tick"
            drawContext.canvas.nativeCanvas.drawText(
                label,
                left - 4.dp.toPx() - paint.measureText(label),
                y + 4.dp.toPx(),
                paint,
            )
            tick += step
        }

        // 柱状图：每个分值为一格
        val baseY = top + plotH
        val barColor = OkGreen.copy(alpha = 0.55f)
        dist.counts.forEach { (v, c) ->
            val x1 = xOf(v - 0.5)
            val x2 = xOf(v + 0.5)
            val gap = min(1.5.dp.toPx(), (x2 - x1) * 0.15f)
            val w = (x2 - x1 - gap * 2).coerceAtLeast(1f)
            val yTop = yOf(c.toDouble())
            drawRect(barColor, topLeft = Offset(x1 + gap, yTop), size = Size(w, baseY - yTop))
        }

        // 正态拟合曲线
        if (curve.isNotEmpty()) {
            val path = Path()
            curve.forEachIndexed { i, (x, y) ->
                val px = xOf(x)
                val py = yOf(y)
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, Gold, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        }

        // 横轴刻度：最小分值 / 0（在范围内时）/ 最大分值
        val labels = sortedSetOf(dist.counts.first().first, dist.counts.last().first)
        if (0 in dist.counts.first().first..dist.counts.last().first) labels.add(0)
        var lastRight = -1e9f
        val labelY = size.height - 3.dp.toPx()
        labels.forEach { v ->
            val txt = if (v > 0) "+$v" else "$v"
            val w = paint.measureText(txt)
            val x = (xOf(v.toDouble()) - w / 2f).coerceIn(left, left + plotW - w)
            if (x > lastRight + 6.dp.toPx()) {
                drawContext.canvas.nativeCanvas.drawText(txt, x, labelY, paint)
                lastRight = x + w
            }
        }
    }
}

// ---------------------------------------------------------------- 小工具

private fun niceStep(raw: Double): Int {
    if (raw <= 1.0) return 1
    val base = 10.0.pow(floor(log10(raw)))
    val f = raw / base
    val nf = when {
        f <= 1.5 -> 1.0
        f <= 3.0 -> 2.0
        f <= 7.0 -> 5.0
        else -> 10.0
    }
    return max(1, (nf * base).toInt())
}

private fun oneDecimal(v: Double): String = String.format(Locale.US, "%.1f", v)

private fun signed1(v: Double): String = String.format(Locale.US, "%+.1f", v)
