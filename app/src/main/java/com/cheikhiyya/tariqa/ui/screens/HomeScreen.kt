package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.data.DISCOVER_ITEMS
import com.cheikhiyya.tariqa.data.SUGGESTED_ARTICLES
import com.cheikhiyya.tariqa.data.WIRD_ITEMS
import com.cheikhiyya.tariqa.data.YAQOUTA_VERSES
import com.cheikhiyya.tariqa.data.findArticle
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.CreamFixed
import com.cheikhiyya.tariqa.ui.theme.EmeraldDeep
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.IslamicPatternBackground
import com.cheikhiyya.tariqa.ui.theme.LocalSufiFont
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

// ====================================================================
//  الرئيسية — تصميم «الزمرّد والنور»
// ====================================================================

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    LaunchedEffect(Unit) { AppSettings.refreshWirdDay() }
    val sufi = LocalSufiFont.current

    Box(modifier = Modifier.fillMaxSize().background(EmeraldDeep)) {
        // نقش النجمة الثمانية الخفيف أعلى الشاشة
        IslamicPatternBackground(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            lineColor = Gold.copy(alpha = 0.09f),
            tileSize = 120f,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // ===== التحية والتاريخ =====
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 18.dp, end = 8.dp, top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(CreamFixed, CircleShape)
                            .border(1.5.dp, Gold, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(painterResource(R.drawable.logo_circular), contentDescription = "شعار الطريقة", modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val hijri = remember { hijriToday() }
                        if (hijri.isNotEmpty()) Text(hijri, color = TextMuted, fontSize = 12.sp)
                        Text(
                            remember { greeting() },
                            color = GoldLight,
                            fontFamily = sufi,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        )
                    }
                    IconButton(onClick = { onNavigate("settings") }) {
                        Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = TextMuted)
                    }
                }
            }

            // ===== الورد اليومي =====
            item { WirdProgressCard(onNavigate, Modifier.padding(horizontal = 16.dp, vertical = 8.dp).padding(top = 10.dp)) }

            // ===== حكمة اليوم =====
            item { HikmaOfDayCard(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }

            // ===== الأوراد السريعة =====
            item {
                SectionHeader("الأوراد")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickTile("المسبحة", Icons.Filled.Circle, Modifier.weight(1f)) { onNavigate("tasbih") }
                    QuickTile("الحضرة", Icons.Filled.NightsStay, Modifier.weight(1f)) { onNavigate("hadra") }
                    QuickTile("الياقوتة", Icons.Filled.AutoAwesome, Modifier.weight(1f)) { onNavigate("yaqouta") }
                    QuickTile("الحزب", Icons.Filled.VolunteerActivism, Modifier.weight(1f)) { onNavigate("hizb_al_falah") }
                }
            }

            // ===== تابع القراءة =====
            item { ContinueReadingSection(onNavigate) }

            // ===== اكتشف =====
            item { SectionHeader("اكتشف") }
            items(DISCOVER_ITEMS.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { d ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .background(CardBg, RoundedCornerShape(14.dp))
                                .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                                .clickable { onNavigate(d.destination) }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(iconFor(d.icon), contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(d.title, color = TextDark, fontSize = 13.sp, maxLines = 2, lineHeight = 18.sp)
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            item {
                Text(
                    "( طريقة أسلاف بيضاء نقية )",
                    color = TextMuted,
                    fontFamily = sufi,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                )
            }
        }
    }
}


/** «ورد اليوم» كشريط رفيع: خانة لكل ورد تمتلئ بالذهبي عند إتمامه. */
@Composable
fun WirdProgressCard(onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    val done = AppSettings.wirdDone
    val count = WIRD_ITEMS.count { it.id in done }
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardBg, shape)
            .border(1.dp, BorderColor, shape)
            .clickable { onNavigate("awrad") }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("ورد اليوم", color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            WIRD_ITEMS.forEach { item ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(if (item.id in done) Gold else BorderColor, RoundedCornerShape(3.dp)),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text("$count/${WIRD_ITEMS.size}", color = TextMuted, fontSize = 12.sp)
    }
}

/** «حكمة اليوم» كاقتباس مخطوط رفيع، مع المشاركة كصورة. */
@Composable
fun HikmaOfDayCard(modifier: Modifier = Modifier) {
    val sufi = LocalSufiFont.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val hikma = remember { com.cheikhiyya.tariqa.data.hikmaOfTheDay(java.time.LocalDate.now().toEpochDay()) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(com.cheikhiyya.tariqa.ui.theme.CardDone),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxSize()
                .background(Gold),
        )
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, top = 8.dp, bottom = 8.dp)) {
            Text(
                "«${hikma.text}»",
                color = TextDark,
                fontFamily = com.cheikhiyya.tariqa.ui.theme.LocalBodyFont.current,
                fontSize = 15.sp,
                lineHeight = 24.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text("حكمة اليوم · ${hikma.author}", color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = { com.cheikhiyya.tariqa.util.ShareCard.share(context, hikma.text, hikma.author) }) {
            Icon(Icons.Filled.Share, contentDescription = "مشاركة كصورة", tint = TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}

/** «تابع القراءة»: آخر المقالات المقروءة أو مقترحات (مشتركة بين التصميمين). */
@Composable
fun ContinueReadingSection(onNavigate: (String) -> Unit) {
        val recent = AppSettings.recentArticles.mapNotNull { findArticle(it) }
        val list = recent.ifEmpty { SUGGESTED_ARTICLES.mapNotNull { findArticle(it) } }
        SectionHeader(if (recent.isEmpty()) "ابدأ القراءة" else "تابع القراءة")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(list, key = { it.id }) { article ->
                Column(
                    modifier = Modifier
                        .width(160.dp)
                        .background(CardBg, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                        .clickable { onNavigate(article.id) }
                        .padding(14.dp),
                ) {
                    Text(
                        article.title,
                        color = TextDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 20.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.height(42.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        article.body.firstOrNull().orEmpty(),
                        color = TextMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

// ===================== مكوّنات مشتركة للتصميم =====================

/** بطاقة «زجاجية»: سطح زمرّدي شفاف بحدّ ذهبي رفيع. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(com.cheikhiyya.tariqa.ui.theme.SubtleFill, shape)
            .border(1.dp, BorderColor, shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(16.dp),
    ) {
        content()
    }
}

/** حلقة تقدّم ذهبية (للورد اليومي). */
@Composable
fun ProgressRing(fraction: Float, size: Dp, stroke: Dp = 7.dp, center: @Composable () -> Unit) {
    val track = com.cheikhiyya.tariqa.ui.theme.TextMuted.copy(alpha = 0.22f)
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val w = stroke.toPx()
            val arcSize = Size(this.size.width - w, this.size.height - w)
            val topLeft = Offset(w / 2, w / 2)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(w))
            drawArc(
                GoldLight,
                -90f,
                360f * fraction.coerceIn(0f, 1f),
                false,
                topLeft,
                arcSize,
                style = Stroke(w, cap = StrokeCap.Round),
            )
        }
        center()
    }
}

@Composable
fun SectionHeader(title: String, top: Dp = 20.dp, bottom: Dp = 10.dp, horizontal: Dp = 20.dp) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = horizontal, end = horizontal, top = top, bottom = bottom),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(Gold, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(title, color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QuickTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .background(CardBg, RoundedCornerShape(16.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(38.dp).background(Gold.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = GoldLight, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = TextDark, fontSize = 12.sp)
    }
}

/** التاريخ الهجري لليوم (تقويم أم القرى)، أو نص فارغ إن تعذّر. */
private fun hijriToday(): String = runCatching {
    val locale = android.icu.util.ULocale("ar@calendar=islamic-umalqura")
    val fmt = android.icu.text.DateFormat.getDateInstance(android.icu.text.DateFormat.LONG, locale)
    fmt.format(java.util.Date())
}.getOrDefault("")

/** تحية بحسب وقت اليوم. */
private fun greeting(): String = when (java.time.LocalTime.now().hour) {
    in 4..10 -> "صباح الخير والذكر"
    in 11..15 -> "نهارك مبارك"
    in 16..19 -> "مساء الخير والذكر"
    else -> "ليلة مباركة"
}
