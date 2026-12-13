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
            item {
                val done = AppSettings.wirdDone.count { id -> WIRD_ITEMS.any { it.id == id } }
                val total = WIRD_ITEMS.size
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).padding(top = 10.dp), onClick = { onNavigate("awrad") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(fraction = done.toFloat() / total, size = 72.dp) {
                            Text("${(done * 100) / total}٪", color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ورد اليوم", color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                when {
                                    done == total -> "أتممت وردك اليوم، تقبّل الله"
                                    done == 0 -> "ابدأ وردك اليومي"
                                    else -> "بقي ${total - done} من $total"
                                },
                                color = TextMuted,
                                fontSize = 13.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("متابعة ←", color = GoldLight, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // ===== بيت اليوم =====
            item {
                val verse = remember {
                    val day = java.time.LocalDate.now().toEpochDay()
                    YAQOUTA_VERSES[(day % YAQOUTA_VERSES.size).toInt()]
                }
                val lines = remember(verse) { verse.text.replace(Regex("\\s+"), " ").split(" == ") }
                GlassCard(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    onClick = { onNavigate("yaqouta?verse=${verse.number}") },
                ) {
                    Text(
                        "بيت اليوم · الياقوتة ${verse.number}",
                        color = Gold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    lines.forEach { line ->
                        Text(
                            line.trim(),
                            color = TextDark,
                            fontFamily = sufi,
                            fontSize = 19.sp,
                            lineHeight = 34.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // ===== حكمة اليوم =====
            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                val hikma = remember { com.cheikhiyya.tariqa.data.hikmaOfTheDay(java.time.LocalDate.now().toEpochDay()) }
                GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("حكمة اليوم", color = Gold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { com.cheikhiyya.tariqa.util.ShareCard.share(context, hikma.text, hikma.author) }) {
                            Icon(androidx.compose.material.icons.Icons.Filled.Share, contentDescription = "مشاركة كصورة", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        "«${hikma.text}»",
                        color = TextDark,
                        fontFamily = sufi,
                        fontSize = 18.sp,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(hikma.author, color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }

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
            item {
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
fun SectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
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
