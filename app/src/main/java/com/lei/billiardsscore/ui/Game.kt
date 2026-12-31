package com.lei.billiardsscore.ui

import org.json.JSONArray
import org.json.JSONObject

/** 一局怎么赢的 */
enum class EventType(val key: String, val label: String) {
    DAJIN("dajin", "大金"),
    XIAOJIN("xiaojin", "小金"),
    HUANGJIN9("huangjin9", "黄金九"),
    PUSHENG("pusheng", "普胜"),
    FOUL("foul", "犯规");

    companion object {
        fun byKey(k: String): EventType? = entries.firstOrNull { it.key == k }
    }
}

/**
 * 分值表。大金/黄金九 记的是「其余每家扣多少」，赢家得 (人数-1) × 这个数（三人 10 → 赢家 +20，其余各 -10）。
 * 小金/普胜 记的是「赢家从自己上家拿多少」。犯规记的是「犯规的人给上家多少」。
 */
data class Rule(
    val dajin: Int = 10,
    val xiaojin: Int = 7,
    val huangjin9: Int = 4,
    val pusheng: Int = 4,
    val foul: Int = 1,
)

/** 记一笔：谁、什么赢法、每人分数变化 */
data class Entry(
    val id: Long,
    val typeKey: String,
    val actor: Int,
    val deltas: List<Int>,
    val time: Long,
)

data class GameState(
    val players: List<String>,
    val rule: Rule,
    val entries: List<Entry>,
    val breakRule: BreakRule = BreakRule.WINNER,
    val firstBreaker: Int = 0,
    val keepScreenOn: Boolean = false,
    val keepScreenOnMinutes: Int = 30,
    val keepScreenOnUntil: Long = 0L,
)

/** 下一局谁开球：赢家开球（乔氏决金 / 三人追分常见）还是按座位轮流（WPA 九球） */
enum class BreakRule(val key: String, val label: String) {
    WINNER("winner", "赢家开球"),
    ROTATE("rotate", "轮流开球");

    companion object {
        fun byKey(k: String?): BreakRule = entries.firstOrNull { it.key == k } ?: WINNER
    }
}

/** 现在这一局该谁开球：从首局开球人开始，把每一局赢法重放一遍（犯规不算一局结束，不改开球人） */
fun currentBreaker(state: GameState): Int {
    val n = state.players.size
    if (n == 0) return 0
    var b = state.firstBreaker.coerceIn(0, n - 1)
    state.entries.forEach { e ->
        val t = EventType.byKey(e.typeKey)
        if (t != null && t != EventType.FOUL) {
            b = if (state.breakRule == BreakRule.WINNER) {
                e.actor.coerceIn(0, n - 1)
            } else {
                (b + 1) % n
            }
        }
    }
    return b
}

/** 上家 = 出杆顺序里排在你前面的那个人 */
fun upperOf(actor: Int, n: Int): Int = (actor - 1 + n) % n

/** 算一笔的分数变化：返回每人 delta */
fun computeDeltas(n: Int, rule: Rule, type: EventType, actor: Int): List<Int> {
    val d = MutableList(n) { 0 }
    if (n < 2) return d
    val up = upperOf(actor, n)
    when (type) {
        EventType.DAJIN -> {
            for (i in 0 until n) if (i != actor) d[i] -= rule.dajin
            d[actor] += rule.dajin * (n - 1)
        }
        EventType.HUANGJIN9 -> {
            for (i in 0 until n) if (i != actor) d[i] -= rule.huangjin9
            d[actor] += rule.huangjin9 * (n - 1)
        }
        EventType.XIAOJIN -> {
            d[actor] += rule.xiaojin
            d[up] -= rule.xiaojin
        }
        EventType.PUSHENG -> {
            d[actor] += rule.pusheng
            d[up] -= rule.pusheng
        }
        EventType.FOUL -> {
            d[actor] -= rule.foul
            d[up] += rule.foul
        }
    }
    return d
}

/** 赢了这一笔，赢家 / 犯规人得多少分（按钮上显示用） */
fun headlineDelta(n: Int, rule: Rule, type: EventType): Int = when (type) {
    EventType.DAJIN -> rule.dajin * (n - 1)
    EventType.HUANGJIN9 -> rule.huangjin9 * (n - 1)
    EventType.XIAOJIN -> rule.xiaojin
    EventType.PUSHENG -> rule.pusheng
    EventType.FOUL -> -rule.foul
}

fun totalsOf(state: GameState): List<Int> {
    val t = MutableList(state.players.size) { 0 }
    state.entries.forEach { e ->
        e.deltas.forEachIndexed { i, d -> if (i < t.size) t[i] += d }
    }
    return t
}

fun defaultState(): GameState = GameState(
    players = listOf("玩家1", "玩家2", "玩家3"),
    rule = Rule(),
    entries = emptyList(),
)

// ---------------------------------------------------------------- JSON 存取

fun stateToJson(s: GameState): String {
    val o = JSONObject()
    o.put("players", JSONArray(s.players))
    o.put("rule", JSONObject()
        .put("dajin", s.rule.dajin)
        .put("xiaojin", s.rule.xiaojin)
        .put("huangjin9", s.rule.huangjin9)
        .put("pusheng", s.rule.pusheng)
        .put("foul", s.rule.foul))
    val arr = JSONArray()
    s.entries.forEach { e ->
        arr.put(JSONObject()
            .put("id", e.id)
            .put("type", e.typeKey)
            .put("actor", e.actor)
            .put("time", e.time)
            .put("deltas", JSONArray(e.deltas)))
    }
    o.put("entries", arr)
    o.put("breakRule", s.breakRule.key)
    o.put("firstBreaker", s.firstBreaker)
    o.put("keepScreenOn", s.keepScreenOn)
    o.put("keepScreenOnMinutes", s.keepScreenOnMinutes)
    o.put("keepScreenOnUntil", s.keepScreenOnUntil)
    return o.toString()
}

fun stateFromJson(raw: String): GameState {
    val o = JSONObject(raw)
    val players = o.getJSONArray("players").let { a -> List(a.length()) { a.getString(it) } }
    val r = o.getJSONObject("rule")
    val rule = Rule(
        dajin = r.optInt("dajin", 10),
        xiaojin = r.optInt("xiaojin", 7),
        huangjin9 = r.optInt("huangjin9", 4),
        pusheng = r.optInt("pusheng", 4),
        foul = r.optInt("foul", 1),
    )
    val ea = o.getJSONArray("entries")
    val entries = (0 until ea.length()).map { i ->
        val e = ea.getJSONObject(i)
        val da = e.getJSONArray("deltas")
        Entry(
            id = e.getLong("id"),
            typeKey = e.getString("type"),
            actor = e.getInt("actor"),
            deltas = List(da.length()) { da.getInt(it) },
            time = e.optLong("time", 0),
        )
    }
    return GameState(
        players = players,
        rule = rule,
        entries = entries,
        breakRule = BreakRule.byKey(o.optString("breakRule", "")),
        firstBreaker = o.optInt("firstBreaker", 0),
        keepScreenOn = o.optBoolean("keepScreenOn", false),
        keepScreenOnMinutes = o.optInt("keepScreenOnMinutes", 30),
        keepScreenOnUntil = o.optLong("keepScreenOnUntil", 0L),
    )
}

// ---------------------------------------------------------------- 历史对局

/** 打完存下来的一场对局 */
data class MatchRecord(
    val id: Long,
    val players: List<String>,
    val rule: Rule,
    val entries: List<Entry>,
) {
    /** 这一场开始时间（第一笔记分的时间） */
    val startTime: Long get() = entries.firstOrNull()?.time ?: 0L

    /** 这一场结束时间（最后一笔记分的时间） */
    val endTime: Long get() = entries.lastOrNull()?.time ?: 0L

    val totals: List<Int> get() = totalsOf(GameState(players, rule, entries))
}

fun matchToJson(m: MatchRecord): String {
    val o = JSONObject()
    o.put("id", m.id)
    o.put("state", JSONObject(stateToJson(GameState(m.players, m.rule, m.entries))))
    return o.toString()
}

fun matchFromJson(raw: String): MatchRecord {
    val o = JSONObject(raw)
    val st = stateFromJson(o.getJSONObject("state").toString())
    return MatchRecord(
        id = o.optLong("id", 0L),
        players = st.players,
        rule = st.rule,
        entries = st.entries,
    )
}
