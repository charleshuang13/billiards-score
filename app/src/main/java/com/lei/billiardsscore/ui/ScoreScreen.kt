package com.lei.billiardsscore.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 整个 App 的界面：主计分板 / 设置 / 规则 / 对局历史 */
@Composable
fun ScoreApp(store: GameStore) {
    var screen by remember { mutableStateOf("score") }
    when (screen) {
        "settings" -> SettingsScreen(store) { screen = "score" }
        "rules" -> RulesScreen { screen = "score" }
        "history" -> HistoryScreen(store) { screen = "score" }
        else -> ScoreScreen(
            store = store,
            onOpenSettings = { screen = "settings" },
            onOpenRules = { screen = "rules" },
            onOpenHistory = { screen = "history" },
        )
    }
}

@Composable
private fun ScoreScreen(
    store: GameStore,
    onOpenSettings: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val state = store.state
    val totals = remember(state) { totalsOf(state) }
    val n = state.players.size
    var selected by remember { mutableStateOf<EventType?>(null) }

    Column(Modifier.fillMaxSize()) {
        // ---------------- 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("台球追分", fontSize = T.hero, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    "$n 人 · 已打 ${state.entries.size} 局",
                    fontSize = T.caption,
                    color = TextSecondary,
                )
            }
            TextButton(
                onClick = onOpenHistory,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text("历史", color = TextSecondary)
            }
            TextButton(
                onClick = onOpenRules,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text("规则", color = TextSecondary)
            }
            TextButton(
                onClick = onOpenSettings,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text("设置", color = TextSecondary)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Space.l),
            verticalArrangement = Arrangement.spacedBy(Space.l),
        ) {
            // ---------------- 玩家分数
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                state.players.forEachIndexed { i, name ->
                    PlayerCard(
                        modifier = Modifier.weight(1f),
                        name = name,
                        score = totals.getOrElse(i) { 0 },
                        seat = i + 1,
                        armed = selected != null,
                        onClick = {
                            val ev = selected
                            if (ev != null) {
                                store.record(ev, i)
                                selected = null
                            }
                        },
                    )
                }
            }

            // ---------------- 提示条
            val hint = when (val s = selected) {
                null -> "先点下面的赢法，再点玩家的分数卡记分"
                else -> "已选「${s.label}」—— 点玩家卡片确认"
            }
            Surface(color = if (selected == null) Surface1 else Surface2, shape = ShapeCard) {
                Text(
                    text = hint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Space.m, vertical = Space.m),
                    fontSize = T.body,
                    color = if (selected == null) TextSecondary else OkGreen,
                )
            }

            // ---------------- 赢法按钮（2 列）
            val mainEvents = listOf(EventType.DAJIN, EventType.XIAOJIN, EventType.HUANGJIN9, EventType.PUSHENG)
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                mainEvents.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                        row.forEach { ev ->
                            EventButton(
                                ev = ev,
                                n = n,
                                rule = state.rule,
                                selected = selected == ev,
                                modifier = Modifier.weight(1f),
                            ) {
                                selected = if (selected == ev) null else ev
                            }
                        }
                    }
                }
                EventButton(
                    ev = EventType.FOUL,
                    n = n,
                    rule = state.rule,
                    selected = selected == EventType.FOUL,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    selected = if (selected == EventType.FOUL) null else EventType.FOUL
                }
            }

            // ---------------- 撤销
            OutlinedButton(
                onClick = { store.undo() },
                enabled = state.entries.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("撤销上一局")
            }

            // ---------------- 记录
            if (state.entries.isNotEmpty()) {
                Text("对局记录", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    state.entries.indices.reversed().take(30).forEach { idx ->
                        EntryRow(
                            no = idx + 1,
                            entry = state.entries[idx],
                            players = state.players,
                        )
                    }
                }
            }

            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun PlayerCard(
    name: String,
    score: Int,
    seat: Int,
    armed: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ShapeCard,
        color = if (armed) Surface2 else Surface1,
        border = BorderStroke(if (armed) 2.dp else 1.dp, if (armed) OkGreen else OutlineSoft),
    ) {
        Column(
            modifier = Modifier.padding(vertical = Space.m, horizontal = Space.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = name,
                fontSize = T.caption,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (score > 0) "+$score" else "$score",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    score > 0 -> OkGreen
                    score < 0 -> BadRed
                    else -> TextSecondary
                },
            )
            Text("$seat 号位", fontSize = T.micro, color = TextTertiary)
        }
    }
}

@Composable
private fun EventButton(
    ev: EventType,
    n: Int,
    rule: Rule,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val d = headlineDelta(n, rule, ev)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ShapeCard,
        color = if (selected) Surface2 else Surface1,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) OkGreen else OutlineSoft),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Space.m, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ev.label,
                modifier = Modifier.weight(1f),
                fontSize = T.subtitle,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
            )
            Text(
                text = if (d >= 0) "+$d" else "$d",
                fontSize = T.subtitle,
                fontWeight = FontWeight.Bold,
                color = if (d >= 0) OkGreen else BadRed,
            )
        }
    }
}

@Composable
private fun EntryRow(no: Int, entry: Entry, players: List<String>) {
    val ev = EventType.byKey(entry.typeKey) ?: return
    val actorName = players.getOrElse(entry.actor) { "?" }
    val deltaText = entry.deltas.joinToString(" / ") { if (it > 0) "+$it" else "$it" }

    Surface(color = Surface1, shape = ShapeCard) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Space.m, vertical = Space.s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("#$no", fontSize = T.caption, color = TextTertiary)
            Spacer(Modifier.width(Space.s))
            Text(
                text = "${ev.label}  $actorName",
                modifier = Modifier.weight(1f),
                fontSize = T.body,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(deltaText, fontSize = T.caption, color = TextSecondary)
        }
    }
}

// ---------------------------------------------------------------- 设置页

@Composable
private fun SettingsScreen(store: GameStore, onBack: () -> Unit) {
    val state = store.state
    var n by remember { mutableStateOf(state.players.size) }
    var names by remember { mutableStateOf(state.players) }
    var dajin by remember { mutableStateOf(state.rule.dajin.toString()) }
    var xiaojin by remember { mutableStateOf(state.rule.xiaojin.toString()) }
    var huangjin9 by remember { mutableStateOf(state.rule.huangjin9.toString()) }
    var pusheng by remember { mutableStateOf(state.rule.pusheng.toString()) }
    var foul by remember { mutableStateOf(state.rule.foul.toString()) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "设置",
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
            Text("人数", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                listOf(2, 3, 4).forEach { k ->
                    val sel = k == n
                    Surface(
                        onClick = {
                            n = k
                            names = resizeNames(names, k)
                        },
                        modifier = Modifier.weight(1f),
                        shape = ShapeCard,
                        color = if (sel) OkGreen else Surface1,
                        border = BorderStroke(1.dp, if (sel) OkGreen else OutlineSoft),
                    ) {
                        Text(
                            text = "$k 人",
                            modifier = Modifier.padding(vertical = Space.m),
                            textAlign = TextAlign.Center,
                            fontSize = T.subtitle,
                            fontWeight = FontWeight.SemiBold,
                            color = if (sel) Color(0xFF04140B) else TextPrimary,
                        )
                    }
                }
            }
            if (n != state.players.size) {
                Text("改人数会清空已记录的对局分数（清空前自动存进历史）", fontSize = T.caption, color = Gold)
            }

            Text("玩家名字（按座位顺序排，1 号位的上家是最后一个座位）", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            names.forEachIndexed { i, name ->
                androidx.compose.material3.OutlinedTextField(
                    value = name,
                    onValueChange = { v -> names = names.toMutableList().also { it[i] = v } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("${i + 1} 号位") },
                )
            }

            Text("分值", fontSize = T.section, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            RuleField(
                label = "大金：其余每家扣",
                value = dajin,
                onChange = { dajin = it },
                hint = "赢家得 ${(n - 1) * (dajin.toIntOrNull() ?: 0)}",
            )
            RuleField(
                label = "黄金九：其余每家扣",
                value = huangjin9,
                onChange = { huangjin9 = it },
                hint = "赢家得 ${(n - 1) * (huangjin9.toIntOrNull() ?: 0)}",
            )
            RuleField(
                label = "小金：赢家从自己上家拿",
                value = xiaojin,
                onChange = { xiaojin = it },
                hint = "上家扣同样多",
            )
            RuleField(
                label = "普胜：赢家从自己上家拿",
                value = pusheng,
                onChange = { pusheng = it },
                hint = "上家扣同样多",
            )
            RuleField(
                label = "犯规：犯规的人给上家",
                value = foul,
                onChange = { foul = it },
                hint = "上家得同样多",
            )

            Text(
                "上家 = 出杆顺序里排在你前面的那个人。普胜 / 小金 / 犯规 只在赢家和上家之间算分；大金 / 黄金九 是其余每家都扣。",
                fontSize = T.caption,
                color = TextSecondary,
            )

            androidx.compose.material3.Button(
                onClick = {
                    val rule = Rule(
                        dajin = dajin.toIntOrNull() ?: state.rule.dajin,
                        xiaojin = xiaojin.toIntOrNull() ?: state.rule.xiaojin,
                        huangjin9 = huangjin9.toIntOrNull() ?: state.rule.huangjin9,
                        pusheng = pusheng.toIntOrNull() ?: state.rule.pusheng,
                        foul = foul.toIntOrNull() ?: state.rule.foul,
                    )
                    val cleaned = names.mapIndexed { i, s -> s.trim().ifEmpty { "玩家${i + 1}" } }
                    store.saveSettings(cleaned, rule)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存")
            }

            OutlinedButton(
                onClick = {
                    store.clearScores()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("结束本场并清空分数")
            }
            Text(
                "有分数的这一场会自动存进「历史」，随时能翻回来查看。",
                fontSize = T.caption,
                color = TextSecondary,
            )

            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun RuleField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    hint: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
        Text(label, fontSize = T.body, color = TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.OutlinedTextField(
                value = value,
                onValueChange = { v -> onChange(v.filter { it.isDigit() }.take(4)) },
                modifier = Modifier.width(120.dp),
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                ),
            )
            Spacer(Modifier.width(Space.s))
            Text(
                text = hint,
                fontSize = T.caption,
                color = TextSecondary,
            )
        }
    }
}

private fun resizeNames(list: List<String>, n: Int): List<String> =
    if (list.size >= n) list.take(n) else list + (list.size + 1..n).map { "玩家$it" }
