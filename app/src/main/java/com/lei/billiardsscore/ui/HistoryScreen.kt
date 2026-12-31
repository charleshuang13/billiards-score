package com.lei.billiardsscore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 历史对局列表：每场打完会自动存进来 */
@Composable
fun HistoryScreen(store: GameStore, onBack: () -> Unit) {
    val history = store.history
    var expandedId by remember { mutableStateOf<Long?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "对局历史",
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
            if (history.isEmpty()) {
                Surface(color = Surface1, shape = ShapeCard) {
                    Text(
                        text = "还没有历史对局。\n打完一场后，在主界面点「结束本场并清空分数」，这一场就会存到这里。",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Space.l),
                        fontSize = T.body,
                        color = TextSecondary,
                    )
                }
            } else {
                Text("共 ${history.size} 场", fontSize = T.caption, color = TextTertiary)
                history.forEach { m ->
                    MatchCard(
                        match = m,
                        expanded = expandedId == m.id,
                        onToggle = { expandedId = if (expandedId == m.id) null else m.id },
                        onDelete = {
                            store.deleteHistory(m.id)
                            if (expandedId == m.id) expandedId = null
                        },
                    )
                }
            }
            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun MatchCard(
    match: MatchRecord,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val totals = remember(match) { match.totals }
    val whenText = remember(match.id) { formatDateTime(match.endTime) }

    Surface(onClick = onToggle, color = Surface1, shape = ShapeCard) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Space.m),
            verticalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = whenText,
                        fontSize = T.subtitle,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${match.players.size} 人 · ${match.entries.size} 局 · ${if (expanded) "收起" else "看明细"}",
                        fontSize = T.caption,
                        color = TextSecondary,
                    )
                }
            }

            // 最终比分
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                match.players.forEachIndexed { i, name ->
                    val score = totals.getOrElse(i) { 0 }
                    Column(
                        modifier = Modifier.weight(1f),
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
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                score > 0 -> OkGreen
                                score < 0 -> BadRed
                                else -> TextSecondary
                            },
                        )
                    }
                }
            }

            if (expanded) {
                HorizontalDivider(color = OutlineSoft)
                match.entries.indices.reversed().forEach { idx ->
                    HistoryEntryRow(
                        no = idx + 1,
                        entry = match.entries[idx],
                        players = match.players,
                    )
                }
                TextButton(onClick = onDelete) {
                    Text("删除这条记录", color = BadRed)
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryRow(no: Int, entry: Entry, players: List<String>) {
    val ev = EventType.byKey(entry.typeKey) ?: return
    val actorName = players.getOrElse(entry.actor) { "?" }
    val deltaText = entry.deltas.joinToString(" / ") { if (it > 0) "+$it" else "$it" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("#$no", fontSize = T.caption, color = TextTertiary)
        Spacer(Modifier.width(Space.s))
        Column(Modifier.weight(1f)) {
            Text(
                text = "${ev.label}  $actorName",
                fontSize = T.body,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatTime(entry.time),
                fontSize = T.micro,
                color = TextTertiary,
            )
        }
        Text(deltaText, fontSize = T.caption, color = TextSecondary)
    }
}

private fun formatDateTime(ts: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(ts))

private fun formatTime(ts: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ts))
