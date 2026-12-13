package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.cheikhiyya.tariqa.data.YAQOUTA_VERSES
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.IslamicCornerOrnament
import com.cheikhiyya.tariqa.ui.theme.IslamicMedallionBackdrop
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.PrimaryLight
import com.cheikhiyya.tariqa.ui.theme.ScallopedBottomShape
import com.cheikhiyya.tariqa.ui.theme.TextDark

data class ClassicHomeCard(val title: String, val destination: String, val icon: ImageVector)

// المجموعة الأولى: الأوراد
private val CLASSIC_AWRAD_CARDS = listOf(
    ClassicHomeCard("حزب الفلاح", "hizb_al_falah", Icons.Filled.VolunteerActivism),
    ClassicHomeCard("الحضرة", "hadra", Icons.Filled.NightsStay),
    ClassicHomeCard("الياقوتة", "yaqouta", Icons.Filled.AutoAwesome),
    ClassicHomeCard("المسبحة", "tasbih", Icons.Filled.Circle),
)

// المجموعة الثانية: الطريقة وتاريخها
private val CLASSIC_TARIQA_CARDS = listOf(
    ClassicHomeCard("الشيخ الحالي", "sidi_hamza", Icons.Filled.Person),
    ClassicHomeCard("المؤسس سيدي الشيخ", "sidi_abdelkader", Icons.Filled.Mosque),
    ClassicHomeCard("الطريقة الشيخية", "tariqa_cheikhiyya", Icons.Filled.Star),
    ClassicHomeCard("التصوف", "tassawof", Icons.Filled.MenuBook),
    ClassicHomeCard("سلسلة الطريقة", "silsila_chooser", Icons.Filled.AccountTree),
    ClassicHomeCard("سلسلة الشيخ بوعمامة", "bouamama_intro", Icons.Filled.AutoStories),
    ClassicHomeCard("شروط الانتساب", "tariqa_conditions", Icons.Filled.CheckCircle),
    ClassicHomeCard("العهد والبيعة", "baya_adab", Icons.Filled.Handshake),
    ClassicHomeCard("الأذكار العامة", "adkar_amma", Icons.Filled.FormatQuote),
    ClassicHomeCard("المواسم", "calendar", Icons.Filled.Event),
    ClassicHomeCard("خريطة الزوايا", "zawiya_map", Icons.Filled.Map),
    ClassicHomeCard("كل الأقسام", "library", Icons.Filled.LocalLibrary),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicHomeScreen(onOpenDrawer: () -> Unit, onNavigate: (String) -> Unit) {
    Scaffold(
        containerColor = Cream,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // التصميم الكلاسيكي (الإصدار 1.2) — يُختار من الإعدادات
            // ===== الترويسة: ختم وعنوان مكتوب =====
            // سطر الأزرار، ثم الختم بجانبه الاسم بخط أميري الذهبي والتاريخ.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(5.dp, ScallopedBottomShape())
                    .background(
                        Brush.verticalGradient(listOf(Primary, PrimaryLight)),
                        ScallopedBottomShape(),
                    ),
            ) {
                com.cheikhiyya.tariqa.ui.theme.IslamicPatternBackground(
                    modifier = Modifier.matchParentSize(),
                    lineColor = Gold.copy(alpha = 0.10f),
                    tileSize = 90f,
                )
                Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onOpenDrawer) {
                            Icon(Icons.Filled.Menu, contentDescription = "القائمة", tint = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { onNavigate("search") }) {
                            Icon(Icons.Filled.Search, contentDescription = "البحث", tint = Color.White)
                        }
                        IconButton(onClick = { onNavigate("settings") }) {
                            Icon(Icons.Filled.Settings, contentDescription = "الإعدادات", tint = Color.White)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(3.dp, CircleShape)
                                .background(com.cheikhiyya.tariqa.ui.theme.CreamFixed, CircleShape)
                                .border(2.dp, Gold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_circular),
                                contentDescription = "شعار الطريقة الشيخية",
                                modifier = Modifier.size(48.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "الطريقة الشيخية الشاذلية",
                                color = GoldLight,
                                fontFamily = com.cheikhiyya.tariqa.ui.theme.LocalSufiFont.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                maxLines = 1,
                            )
                            val hijri = remember { classicHijriToday() }
                            Text(
                                if (hijri.isNotEmpty()) "طريقة أسلاف بيضاء نقية · $hijri" else "طريقة أسلاف بيضاء نقية",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // ===== Cuadrícula de accesos =====
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    WirdProgressCard(onNavigate)
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HikmaOfDayCard()
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader("الأوراد")
                }
                items(CLASSIC_AWRAD_CARDS) { card ->
                    ClassicHomeCardItem(card) { onNavigate(card.destination) }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader("الطريقة وتاريخها")
                }
                items(CLASSIC_TARIQA_CARDS) { card ->
                    ClassicHomeCardItem(card) { onNavigate(card.destination) }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ClassicHomeCardItem(card: ClassicHomeCard, onClick: () -> Unit) {
    // مربع صغير: الأيقونة داخل نجمة ثمانية خضراء بإطار ذهبي، وتحتها الاسم
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(com.cheikhiyya.tariqa.ui.theme.CardBg, shape)
            .border(1.dp, BorderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EightPointStarIcon(card.icon)
        Spacer(Modifier.height(6.dp))
        Text(
            card.title,
            color = TextDark,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** أيقونة داخل نجمة ثمانية (مربعان متراكبان، أحدهما مائل 45°). */
@Composable
private fun EightPointStarIcon(icon: ImageVector) {
    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(36.dp)) {
            val side = size.minDimension * 0.70f
            val topLeft = androidx.compose.ui.geometry.Offset((size.width - side) / 2f, (size.height - side) / 2f)
            val sq = androidx.compose.ui.geometry.Size(side, side)
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
            listOf(0f, 45f).forEach { angle ->
                rotate(angle) {
                    drawRect(Primary, topLeft = topLeft, size = sq)
                    drawRect(Gold, topLeft = topLeft, size = sq, style = stroke)
                }
            }
            // نعيد ملء داخل المربعين حتى يبقى إطار النجمة الخارجي فقط
            val inset = 1.5.dp.toPx()
            val innerTopLeft = topLeft + androidx.compose.ui.geometry.Offset(inset, inset)
            val innerSize = androidx.compose.ui.geometry.Size(side - 2 * inset, side - 2 * inset)
            drawRect(Primary, topLeft = innerTopLeft, size = innerSize)
            rotate(45f) { drawRect(Primary, topLeft = innerTopLeft, size = innerSize) }
        }
        Icon(icon, contentDescription = null, tint = GoldLight, modifier = Modifier.size(15.dp))
    }
}

/** التاريخ الهجري لليوم (تقويم أم القرى)، أو نص فارغ إن تعذّر. */
private fun classicHijriToday(): String = runCatching {
    val locale = android.icu.util.ULocale("ar@calendar=islamic-umalqura")
    val fmt = android.icu.text.DateFormat.getDateInstance(android.icu.text.DateFormat.LONG, locale)
    fmt.format(java.util.Date())
}.getOrDefault("")

/** بيت اليوم من الياقوتة: يتغير كل يوم تلقائيا. */
@Composable
private fun ClassicVerseCard(onOpen: (Int) -> Unit) {
    val verse = remember {
        val day = java.time.LocalDate.now().toEpochDay()
        YAQOUTA_VERSES[(day % YAQOUTA_VERSES.size).toInt()]
    }
    val parts = verse.text.replace(Regex("\\s+"), " ").split(" == ")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(listOf(Primary, PrimaryLight)),
                RoundedCornerShape(16.dp),
            )
            .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable { onOpen(verse.number) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("بيت اليوم من الياقوتة — ${verse.number}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        parts.forEach { line ->
            Text(
                line.trim(),
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
