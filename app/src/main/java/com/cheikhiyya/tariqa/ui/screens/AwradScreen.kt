package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.data.WIRD_ITEMS
import com.cheikhiyya.tariqa.data.WirdItem
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.EmeraldDeep
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.LocalSufiFont
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

/** تبويب «الأوراد»: الورد اليومي مع علامة «تمّ» لكل عنصر. */
@Composable
fun AwradScreen(onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { AppSettings.refreshWirdDay() }
    val done = AppSettings.wirdDone
    val count = WIRD_ITEMS.count { it.id in done }
    val total = WIRD_ITEMS.size

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(com.cheikhiyya.tariqa.ui.theme.Cream),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 20.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("الأوراد", color = com.cheikhiyya.tariqa.ui.theme.PrimaryText, fontFamily = LocalSufiFont.current, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                Spacer(Modifier.height(14.dp))
                ProgressRing(fraction = count.toFloat() / total, size = 130.dp, stroke = 10.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$count / $total", color = TextDark, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("ورد اليوم", color = TextMuted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                StreakRow()
                Spacer(Modifier.height(10.dp))
                Text(
                    if (count == total) "أتممت وردك اليوم، تقبّل الله منك" else "علّم كل ورد عند إتمامه، ويبدأ العدّ من جديد كل يوم",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp),
                )
            }
        }

        items(WIRD_ITEMS, key = { it.id }) { item ->
            WirdRow(
                item = item,
                isDone = item.id in done,
                onToggle = { AppSettings.toggleWird(item.id) },
                onOpen = { onNavigate(item.destination) },
            )
        }
    }
}

@Composable
private fun WirdRow(item: WirdItem, isDone: Boolean, onToggle: () -> Unit, onOpen: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .background(if (isDone) Gold.copy(alpha = 0.10f) else CardBg, shape)
            .border(1.dp, if (isDone) Gold.copy(alpha = 0.6f) else BorderColor, shape)
            .clickable(onClick = onOpen)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // دائرة «تمّ»
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(if (isDone) Gold else Color.Transparent, CircleShape)
                .border(1.5.dp, if (isDone) Gold else TextMuted, CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center,
        ) {
            if (isDone) Icon(Icons.Filled.Check, contentDescription = "تمّ", tint = Primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(item.subtitle, color = TextMuted, fontSize = 12.sp)
        }
        Icon(Icons.Filled.ChevronLeft, contentDescription = "فتح", tint = TextMuted)
    }
}

/** المداومة: عدد الأيام المتتالية + آخر 7 أيام (دائرة ذهبية = ورد مكتمل). */
@Composable
private fun StreakRow() {
    val history = AppSettings.wirdHistory
    val streak = AppSettings.wirdStreak()
    val today = java.time.LocalDate.now()
    val dayNames = mapOf(1 to "ن", 2 to "ث", 3 to "ر", 4 to "خ", 5 to "ج", 6 to "س", 7 to "ح")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (streak > 0) "المداومة: $streak ${if (streak in 3..10) "أيام" else "يوما"} متتالية" else "أتمّ وردك كاملا لتبدأ سلسلة المداومة",
            color = com.cheikhiyya.tariqa.ui.theme.PrimaryText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Row {
            (6 downTo 0).forEach { back ->
                val d = today.minusDays(back.toLong())
                val done = d.toString() in history
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 5.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(if (done) Gold else Color.Transparent, CircleShape)
                            .border(1.5.dp, if (done) Gold else TextMuted.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = Primary, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        dayNames[d.dayOfWeek.value] ?: "",
                        color = if (back == 0) com.cheikhiyya.tariqa.ui.theme.PrimaryText else TextMuted,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}
