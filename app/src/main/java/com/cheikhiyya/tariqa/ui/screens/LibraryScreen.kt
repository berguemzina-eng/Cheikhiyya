package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.data.MENU
import com.cheikhiyya.tariqa.data.findArticle
import com.cheikhiyya.tariqa.settings.AppSettings
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.EmeraldDeep
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.LocalSufiFont
import com.cheikhiyya.tariqa.ui.theme.TextDark

/** تبويب «المكتبة»: المفضلة ثم كل أقسام المحتوى. */
@Composable
fun LibraryScreen(onNavigate: (String) -> Unit) {
    val favorites = AppSettings.favorites.mapNotNull { findArticle(it) }.sortedBy { it.title }
    val sections = MENU.filter { it.id !in setOf("home", "search") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(com.cheikhiyya.tariqa.ui.theme.Cream),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Text(
                "المكتبة",
                color = com.cheikhiyya.tariqa.ui.theme.PrimaryText,
                fontFamily = LocalSufiFont.current,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                modifier = Modifier.statusBarsPadding().padding(start = 20.dp, top = 20.dp, bottom = 4.dp),
            )
        }

        if (favorites.isNotEmpty()) {
            item {
                SectionHeader("المفضلة")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(favorites, key = { it.id }) { article ->
                        Row(
                            modifier = Modifier
                                .width(170.dp)
                                .background(CardBg, RoundedCornerShape(14.dp))
                                .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                                .clickable { onNavigate(article.id) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(article.title, color = TextDark, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item { SectionHeader("كل الأقسام") }
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .background(CardBg, RoundedCornerShape(16.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
            ) {
                sections.forEach { node ->
                    MenuNodeRow(node = node, depth = 0, onNavigate = onNavigate)
                }
            }
        }
    }
}
