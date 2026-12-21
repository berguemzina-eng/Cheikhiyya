package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.data.Article
import com.cheikhiyya.tariqa.data.menuSiblings
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.LocalSufiFont
import com.cheikhiyya.tariqa.ui.theme.ReaderAccent
import com.cheikhiyya.tariqa.ui.theme.ReaderBg
import com.cheikhiyya.tariqa.ui.theme.ReaderBorder
import com.cheikhiyya.tariqa.ui.theme.ReaderCard
import com.cheikhiyya.tariqa.ui.theme.ReaderMuted
import com.cheikhiyya.tariqa.ui.theme.ReaderQuoteBg
import com.cheikhiyya.tariqa.ui.theme.ReaderText

/**
 * شاشة القراءة: ورق فاتح مريح (أو داكن في القراءة الليلية)، خط أميري،
 * حرف أول مزخرف، حفظ في المفضلة، مشاركة، والسابق/التالي في نفس القسم.
 */
@Composable
fun ArticleScreen(article: Article, onBack: () -> Unit, onOpen: (String) -> Unit = {}) {
    val context = LocalContext.current
    val sufi = LocalSufiFont.current
    val body = com.cheikhiyya.tariqa.ui.theme.LocalBodyFont.current
    val imageId = remember(article.imageRes) { resourceId(context, article.imageRes, "drawable") }
    val audioId = remember(article.audioRes) { resourceId(context, article.audioRes, "raw") }
    val siblings = remember(article.id) { menuSiblings(article.id) }
    val position = siblings.indexOfFirst { it.articleId == article.id }
    val previous = if (position > 0) siblings[position - 1] else null
    val next = if (position >= 0) siblings.getOrNull(position + 1) else null
    val minutes = remember(article.id) {
        val words = article.body.sumOf { p -> p.split(' ').count { it.isNotBlank() } }
        maxOf(1, (words + 179) / 180)
    }
    val isFavorite = AppSettings.isFavorite(article.id)

    LaunchedEffect(article.id) { AppSettings.markRead(article.id) }

    Scaffold(
        topBar = {
            CheikhiyyaTopBar(title = article.title, onBack = onBack) {
                IconButton(onClick = { AppSettings.updateDarkMode(!AppSettings.darkMode) }) {
                    Icon(
                        if (AppSettings.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "القراءة الليلية",
                        tint = Color.White,
                    )
                }
                IconButton(onClick = { AppSettings.toggleFavorite(article.id) }) {
                    Icon(
                        if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
                        tint = if (isFavorite) Gold else Color.White,
                    )
                }
                IconButton(onClick = { shareText(context, articleShareText(article)) }) {
                    Icon(Icons.Filled.Share, contentDescription = "مشاركة", tint = Color.White)
                }
            }
        },
        containerColor = ReaderBg,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
        ) {
            // ===== العنوان =====
            Box(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(2.dp)
                        .background(Gold)
                        .align(androidx.compose.ui.Alignment.Center),
                )
            }
            Text(
                article.title,
                color = ReaderAccent,
                fontFamily = sufi,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 38.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "مدة القراءة: " + when (minutes) {
                    1 -> "دقيقة واحدة"
                    2 -> "دقيقتان"
                    in 3..10 -> "$minutes دقائق"
                    else -> "$minutes دقيقة"
                },
                color = ReaderMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(18.dp))

            if (imageId != 0) {
                Image(
                    painter = painterResource(id = imageId),
                    contentDescription = article.title,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            }
            if (audioId != 0) {
                AudioPlayerBar(rawResId = audioId, modifier = Modifier.padding(bottom = 14.dp))
            }

            // ===== النص (قابل للتحديد والنسخ بالضغط المطوّل) =====
            androidx.compose.foundation.text.selection.SelectionContainer {
            Column {
            article.body.forEachIndexed { index, paragraph ->
                val isBullet = paragraph.startsWith("•")
                when {
                    index == 0 && paragraph.isNotEmpty() -> {
                        // الكلمة الأولى كبيرة وملوّنة (كلمة كاملة حتى لا تنفصل الحروف العربية)
                        val firstWord = paragraph.substringBefore(' ')
                        val text = buildAnnotatedString {
                            withStyle(SpanStyle(color = ReaderAccent, fontSize = 26.sp, fontWeight = FontWeight.Bold)) {
                                append(firstWord)
                            }
                            append(paragraph.removePrefix(firstWord))
                        }
                        Text(
                            text,
                            color = ReaderText,
                            fontFamily = body,
                            fontSize = 19.sp,
                            lineHeight = 36.sp,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                        )
                    }
                    paragraph.endsWith(":") && paragraph.length < 60 -> {
                        // سطر تمهيدي قصير يُعرض كعنوان فرعي
                        Text(
                            paragraph,
                            color = ReaderAccent,
                            fontFamily = body,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        )
                    }
                    else -> Text(
                        paragraph,
                        color = ReaderText,
                        fontFamily = body,
                        fontSize = 18.sp,
                        lineHeight = 34.sp,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (isBullet) 8.dp else 18.dp, start = if (isBullet) 8.dp else 0.dp),
                    )
                }
            }

            }
            }

            // ===== المصدر =====
            article.source?.let {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Box(Modifier.width(3.dp).height(44.dp).background(Gold))
                    Text(
                        it,
                        color = ReaderMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier
                            .weight(1f)
                            .background(ReaderQuoteBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            // ===== السابق / التالي =====
            if (previous != null || next != null) {
                Spacer(Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeighbourButton("السابق", previous?.title, Modifier.weight(1f)) { previous?.articleId?.let(onOpen) }
                    NeighbourButton("التالي", next?.title, Modifier.weight(1f)) { next?.articleId?.let(onOpen) }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun NeighbourButton(label: String, title: String?, modifier: Modifier, onClick: () -> Unit) {
    if (title == null) {
        Spacer(modifier)
        return
    }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .background(ReaderCard, shape)
            .border(1.dp, ReaderBorder, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Text(label, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(title, color = ReaderText, fontSize = 13.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

private fun articleShareText(article: Article): String = buildString {
    append(article.title).append("\n\n")
    article.body.forEach { append(it).append("\n\n") }
    article.source?.let { append(it).append("\n") }
    append("— تطبيق الطريقة الشيخية الشاذلية")
}
