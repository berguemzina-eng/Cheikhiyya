package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.data.Article
import com.cheikhiyya.tariqa.data.menuSiblings
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.IslamicDivider
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(article: Article, onBack: () -> Unit, onOpen: (String) -> Unit = {}) {
    val context = LocalContext.current
    val imageId = remember(article.imageRes) { resourceId(context, article.imageRes, "drawable") }
    val audioId = remember(article.audioRes) { resourceId(context, article.audioRes, "raw") }
    val siblings = remember(article.id) { menuSiblings(article.id) }
    val position = siblings.indexOfFirst { it.articleId == article.id }
    val previous = siblings.getOrNull(position - 1)
    val next = if (position >= 0) siblings.getOrNull(position + 1) else null
    val minutes = remember(article.id) {
        val words = article.body.sumOf { p -> p.split(' ').count { it.isNotBlank() } }
        maxOf(1, (words + 179) / 180)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(30.dp).background(com.cheikhiyya.tariqa.ui.theme.CreamFixed, CircleShape), contentAlignment = Alignment.Center) {
                            Image(painter = painterResource(id = R.drawable.logo_circular), contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(article.title, color = Gold, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { shareText(context, articleShareText(article)) }) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Primary),
            )
        },
        containerColor = Cream,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            if (imageId != 0) {
                Image(
                    painter = painterResource(id = imageId),
                    contentDescription = article.title,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                        .padding(bottom = 12.dp),
                )
            }
            if (audioId != 0) {
                AudioPlayerBar(rawResId = audioId, modifier = Modifier.padding(bottom = 12.dp))
            }
            // ===== عنوان المقال ومدة القراءة =====
            Text(
                article.title,
                color = com.cheikhiyya.tariqa.ui.theme.PrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "مدة القراءة: " + when (minutes) {
                    1 -> "دقيقة واحدة"
                    2 -> "دقيقتان"
                    in 3..10 -> "$minutes دقائق"
                    else -> "$minutes دقيقة"
                },
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            IslamicDivider(modifier = Modifier.padding(top = 10.dp, bottom = 18.dp))
            article.body.forEachIndexed { index, paragraph ->
                val isBullet = paragraph.startsWith("•")
                Text(
                    paragraph,
                    color = TextDark,
                    textAlign = TextAlign.Justify,
                    fontSize = if (index == 0) 18.sp else 17.sp,
                    lineHeight = if (index == 0) 32.sp else 30.sp,
                    fontWeight = if (index == 0) FontWeight.Medium else FontWeight.Normal,
                    modifier = Modifier
                        .padding(bottom = if (isBullet) 8.dp else 18.dp, start = if (isBullet) 8.dp else 0.dp)
                        .fillMaxWidth(),
                )
            }
            article.source?.let {
                IslamicDivider(modifier = Modifier.padding(vertical = 8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(com.cheikhiyya.tariqa.ui.theme.CardBg, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                        .border(1.dp, com.cheikhiyya.tariqa.ui.theme.BorderColor, androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        it,
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            // ===== السابق / التالي في نفس القسم =====
            if (previous != null || next != null) {
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeighbourButton(
                        label = "السابق",
                        title = previous?.title,
                        modifier = Modifier.weight(1f),
                        onClick = { previous?.articleId?.let(onOpen) },
                    )
                    NeighbourButton(
                        label = "التالي",
                        title = next?.title,
                        modifier = Modifier.weight(1f),
                        onClick = { next?.articleId?.let(onOpen) },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun NeighbourButton(label: String, title: String?, modifier: Modifier, onClick: () -> Unit) {
    if (title == null) {
        Spacer(modifier)
        return
    }
    Column(
        modifier = modifier
            .background(com.cheikhiyya.tariqa.ui.theme.CardBg, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .border(1.dp, com.cheikhiyya.tariqa.ui.theme.BorderColor, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
    ) {
        Text(label, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(
            title,
            color = TextDark,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

private fun articleShareText(article: Article): String = buildString {
    append(article.title).append("\n\n")
    article.body.forEach { append(it).append("\n\n") }
    article.source?.let { append(it).append("\n") }
    append("— تطبيق الطريقة الشيخية الشاذلية")
}
