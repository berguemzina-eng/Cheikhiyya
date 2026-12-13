package com.cheikhiyya.tariqa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.data.ISLAMIC_OCCASIONS
import com.cheikhiyya.tariqa.data.MAWASIM
import com.cheikhiyya.tariqa.data.Occasion
import com.cheikhiyya.tariqa.data.ZAWIYA_PLACES
import com.cheikhiyya.tariqa.data.ZawiyaPlace
import com.cheikhiyya.tariqa.util.Hijri
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.LocalSufiFont
import com.cheikhiyya.tariqa.ui.theme.PrimaryText
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// ===================== المواسم والمناسبات =====================

@Composable
fun CalendarScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    val today = remember { LocalDate.now() }
    val mawasim = remember { MAWASIM.map { it to Hijri.nextDate(it, today) }.sortedBy { it.second ?: LocalDate.MAX } }
    val occasions = remember { ISLAMIC_OCCASIONS.map { it to Hijri.nextDate(it, today) }.sortedBy { it.second ?: LocalDate.MAX } }

    Scaffold(topBar = { CheikhiyyaTopBar(title = "المواسم والمناسبات", onBack = onBack) }, containerColor = Cream) { padding ->
        LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Text(
                    "اليوم: " + Hijri.format(today),
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 20.dp, top = 14.dp),
                )
            }
            item { SectionHeader("مواسم الطريقة") }
            items(mawasim) { (o, date) -> OccasionCard(o, date, today, onOpen) }
            item { SectionHeader("المناسبات") }
            items(occasions) { (o, date) -> OccasionCard(o, date, today, onOpen) }
            item {
                Text(
                    "مواعيد المواسم تُعلنها الزوايا كل سنة. تاريخ المولد محسوب بتقويم أم القرى وقد يختلف يوما عن الرؤية في بلدك.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(20.dp),
                )
            }
        }
    }
}

@Composable
private fun OccasionCard(o: Occasion, date: LocalDate?, today: LocalDate, onOpen: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val exact = o.hijriMonth in 1..12
    val days = if (date != null) ChronoUnit.DAYS.between(today, date) else null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .background(CardBg, shape)
            .border(1.dp, if (exact && days != null && days <= 7) Gold else BorderColor, shape)
            .let { m -> o.articleId?.let { id -> m.clickable { onOpen(id) } } ?: m }
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(Gold.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Event, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(o.title, color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (o.place.isNotEmpty()) Text(o.place, color = TextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            if (exact && date != null) {
                val greg = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar")))
                Text("${Hijri.format(date)} — $greg", color = PrimaryText, fontSize = 13.sp)
                Text(
                    when (days) {
                        0L -> "اليوم"
                        1L -> "غدا"
                        else -> "بعد $days يوما"
                    },
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else if (o.approxText.isNotEmpty()) {
                Text(o.approxText, color = PrimaryText, fontSize = 13.sp)
            }
            if (o.note.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(o.note, color = TextMuted, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}

// ===================== خريطة الزوايا =====================

@Composable
fun ZawiyaMapScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    val context = LocalContext.current
    val byCountry = remember { ZAWIYA_PLACES.groupBy { it.country } }

    Scaffold(topBar = { CheikhiyyaTopBar(title = "خريطة الزوايا", onBack = onBack) }, containerColor = Cream) { padding ->
        LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Text(
                    "اضغط على «الطريق» لفتح موقع الزاوية في الخرائط، أو على اسمها لقراءة التعريف بها.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp),
                )
            }
            byCountry.forEach { (country, places) ->
                item { SectionHeader("$country (${places.size})") }
                items(places) { p ->
                    ZawiyaRow(
                        p = p,
                        onOpen = { p.articleId?.let(onOpen) },
                        onMap = {
                            val uri = Uri.parse("geo:0,0?q=" + Uri.encode(p.mapsQuery))
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }.onFailure {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(p.mapsQuery))),
                                    )
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ZawiyaRow(p: ZawiyaPlace, onOpen: () -> Unit, onMap: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(CardBg, shape)
            .border(1.dp, BorderColor, shape)
            .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Place, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f).clickable(enabled = p.articleId != null, onClick = onOpen)) {
            Text(p.title, color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(p.place, color = TextMuted, fontSize = 12.sp)
        }
        Row(
            modifier = Modifier
                .background(Gold.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                .clickable(onClick = onMap)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Filled.Map, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
            Text("الطريق", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
