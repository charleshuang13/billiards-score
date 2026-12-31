package com.lei.billiardsscore.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 追分规则说明页：给不懂规则的人看 */
@Composable
fun RulesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "追分规则",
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
            RuleCard(
                title = "用什么球",
                lines = listOf(
                    "四球：1、2、3、9 号",
                    "六球：1–5 号加 9 号",
                    "九球：1–9 号",
                    "摆球：1 号压在最前的置球点，9 号摆球堆中间，其他球随便摆、贴紧。",
                ),
            )

            RuleCard(
                title = "怎么打",
                lines = listOf(
                    "每一杆，母球必须先碰到台面上号码最小的球。",
                    "碰到之后，进任何球都算，进了接着打。",
                    "合法打进 9 号球就赢这一局（用小号球把 9 号传进也算）。",
                    "没进球就换人；犯规换人，接手的人拿自由球，母球可以随便放。",
                    "开球必须先碰 1 号球；没进球时至少 4 颗目标球碰库。",
                ),
            )

            RuleCard(
                title = "四种赢法",
                lines = listOf(
                    "大金：开球进球后不停杆，一杆清台。",
                    "小金：轮到你打时 1 号和 9 号都还在台上，按顺序打完。",
                    "黄金九：开球直接把 9 号球打进。",
                    "普胜：其他赢法。",
                ),
            )

            RuleCard(
                title = "谁开球",
                lines = listOf(
                    "第一局：猜先（剪刀石头布 / 比球），谁赢谁开。开打前在「设置」里把第一局开球人选好。",
                    "赢家开球：上一局谁赢，下一局谁开（乔氏决金、三人追分常用）。",
                    "轮流开球：按座位顺序一个接一个开（WPA 九球的做法）。",
                    "犯规只是罚分，不算一局结束，不会换开球人。",
                ),
            )

            RuleCard(
                title = "让杆（看球房约定，不是强制）",
                lines = listOf(
                    "被对手藏住（母球看不到该打的最小号球）时，可以不下杆，要求对方的上一手再打一杆，把难题还回去。",
                    "这不是强制规则：有的球房认，有的不认，开打前说清楚。",
                    "让杆不改分数：赢法、犯规还是照原来的算，只影响下一杆谁来打。",
                ),
            )

            RuleCard(
                title = "这个 App 怎么记分",
                lines = listOf(
                    "大金 / 黄金九：其余每家都扣，赢家得「每家扣分 × 其余人数」。",
                    "小金 / 普胜：赢家加，自己的上家扣。",
                    "犯规：犯规的人扣，他的上家加。",
                    "上家 = 出杆顺序里排在你前面的那个人（1 号位的上家是最后一个号位）。",
                    "具体分值在「设置」里改。",
                ),
            )

            Text(
                "各地球房规则不一样：用几颗球、开球进 9 怎么算、犯规怎么罚、分值多少，开打前先说好，再在「设置」里改成你们那边的口径。",
                fontSize = T.caption,
                color = TextSecondary,
            )

            Spacer(Modifier.height(Space.xxl))
        }
    }
}

@Composable
private fun RuleCard(title: String, lines: List<String>) {
    Surface(color = Surface1, shape = ShapeCard) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Space.l),
            verticalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            Text(title, fontSize = T.section, fontWeight = FontWeight.SemiBold, color = OkGreen)
            lines.forEach { line ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp, end = Space.s)
                            .size(6.dp)
                            .background(TextTertiary, CircleShape),
                    )
                    Text(
                        text = line,
                        modifier = Modifier.weight(1f),
                        fontSize = T.body,
                        color = TextPrimary,
                    )
                }
            }
        }
    }
}
