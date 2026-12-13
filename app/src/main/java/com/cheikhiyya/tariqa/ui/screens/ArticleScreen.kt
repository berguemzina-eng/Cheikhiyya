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
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.IslamicDivider
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(article: Article, onBack: () -> Unit) {
    val context = LocalContext.current
    val imageId = remember(article.imageRes) { resourceId(context, article.imageRes, "drawable") }
    val audioId = remember(article.audioRes) { resourceId(context, article.audioRes, "raw") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(30.dp).background(com.cheikhiyya.tariqa.ui.theme.CreamFixed, CircleShape), contentAlignment = Alignment.Center) {
                            Image(painter = painterResource(id = R.drawable.logo_circular), contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(article.title, color = Gold, fontWeight = FontWeight.Bold)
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
            IslamicDivider(modifier = Modifier.padding(bottom = 16.dp))
            article.body.forEach { paragraph ->
                Text(
                    paragraph,
                    color = TextDark,
                    textAlign = TextAlign.Right,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 16.dp).fillMaxWidth(),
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
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun articleShareText(article: Article): String = buildString {
    append(article.title).append("\n\n")
    article.body.forEach { append(it).append("\n\n") }
    article.source?.let { append(it).append("\n") }
    append("— تطبيق الطريقة الشيخية الشاذلية")
}
