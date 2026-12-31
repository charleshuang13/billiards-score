package com.lei.billiardsscore.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

/** 本地持久化：SharedPreferences 里存一份 JSON，进程被杀/旋屏都不丢分 */
class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("billiards_score", Context.MODE_PRIVATE)

    var state: GameState by mutableStateOf(load())
        private set

    /** 历史对局，最新的在最前 */
    var history: List<MatchRecord> by mutableStateOf(loadHistory())
        private set

    private fun load(): GameState {
        val raw = prefs.getString("state", null) ?: return defaultState()
        return try {
            stateFromJson(raw)
        } catch (e: Exception) {
            defaultState()
        }
    }

    private fun persist(s: GameState) {
        prefs.edit().putString("state", stateToJson(s)).apply()
    }

    fun update(s: GameState) {
        state = s
        persist(s)
    }

    /** 记一笔 */
    fun record(type: EventType, actor: Int) {
        val s = state
        val n = s.players.size
        val deltas = computeDeltas(n, s.rule, type, actor)
        val e = Entry(
            id = System.currentTimeMillis(),
            typeKey = type.key,
            actor = actor,
            deltas = deltas,
            time = System.currentTimeMillis(),
        )
        update(s.copy(entries = s.entries + e))
    }

    /** 撤销最近一笔 */
    fun undo() {
        val s = state
        if (s.entries.isEmpty()) return
        update(s.copy(entries = s.entries.dropLast(1)))
    }

    /** 只清分数，名字和分值留着；打过的这一场自动存进历史 */
    fun clearScores() {
        archive(state)
        update(state.copy(entries = emptyList()))
    }

    /** 保存设置；人数变了就把记录清空（deltas 长度对不上），清空前先存历史 */
    fun saveSettings(
        players: List<String>,
        rule: Rule,
        breakRule: BreakRule,
        firstBreaker: Int,
    ) {
        val s = state
        val sizeChanged = players.size != s.players.size
        if (sizeChanged) archive(s)
        update(
            GameState(
                players = players,
                rule = rule,
                entries = if (sizeChanged) emptyList() else s.entries,
                breakRule = breakRule,
                firstBreaker = firstBreaker.coerceIn(0, players.size - 1),
                keepScreenOn = s.keepScreenOn,
                keepScreenOnMinutes = s.keepScreenOnMinutes,
                keepScreenOnUntil = s.keepScreenOnUntil,
            )
        )
    }

    // ---------------------------------------------------------------- 历史对局

    private fun loadHistory(): List<MatchRecord> {
        val raw = prefs.getString("history", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                try {
                    matchFromJson(arr.getJSONObject(i).toString())
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun persistHistory(list: List<MatchRecord>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject(matchToJson(it))) }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    /** 把一场还记着分的对局存进历史（一局没记就不存） */
    private fun archive(s: GameState) {
        if (s.entries.isEmpty()) return
        val rec = MatchRecord(
            id = System.currentTimeMillis(),
            players = s.players,
            rule = s.rule,
            entries = s.entries,
        )
        val list = (listOf(rec) + history).take(MAX_HISTORY)
        history = list
        persistHistory(list)
    }

    /** 删掉一条历史记录 */
    fun deleteHistory(id: Long) {
        val list = history.filterNot { it.id == id }
        history = list
        persistHistory(list)
    }

    private companion object {
        const val MAX_HISTORY = 100
    }
}
