package com.cheikhiyya.tariqa.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.data.MENU
import com.cheikhiyya.tariqa.data.MenuNode
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.GoldLight
import com.cheikhiyya.tariqa.ui.theme.Primary
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

internal fun iconFor(name: String?): ImageVector = when (name) {
    "home" -> Icons.Filled.Home
    "book" -> Icons.Filled.MenuBook
    "star" -> Icons.Filled.Star
    "check" -> Icons.Filled.CheckCircle
    "person" -> Icons.Filled.Person
    "place" -> Icons.Filled.Place
    "hand" -> Icons.Filled.VolunteerActivism
    "image" -> Icons.Filled.Image
    "mail" -> Icons.Filled.Email
    "group" -> Icons.Filled.Groups
    "family" -> Icons.Filled.History
    "museum" -> Icons.Filled.Museum
    "goldbook" -> Icons.Filled.CollectionsBookmark
    "search" -> Icons.Filled.Search
    "settings" -> Icons.Filled.Settings
    "series" -> Icons.Filled.AutoStories
    "tree" -> Icons.Filled.AccountTree
    "event" -> Icons.Filled.Event
    "map" -> Icons.Filled.Map
    "glossary" -> Icons.Filled.LibraryBooks
    "privacy" -> Icons.Filled.PrivacyTip
    "web" -> Icons.Filled.Language
    else -> Icons.Filled.FiberManualRecord
}

@Composable
fun DrawerContent(onNavigate: (String) -> Unit) {
    ModalDrawerSheet(drawerContainerColor = Cream) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Primary)
                .padding(top = 40.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(com.cheikhiyya.tariqa.ui.theme.CreamFixed, androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_circular),
                    contentDescription = "شعار الطريقة الشيخية",
                    modifier = Modifier.size(64.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("الطريقة الشيخية الشاذلية", color = Gold, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Tariqa Cheikhiyya", color = GoldLight)
        }
        LazyColumn {
            items(MENU) { node ->
                MenuNodeRow(node = node, depth = 0, onNavigate = onNavigate)
            }
        }
    }
}

@Composable
internal fun MenuNodeRow(node: MenuNode, depth: Int, onNavigate: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val hasChildren = node.children != null
    val context = LocalContext.current

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (depth == 1 && hasChildren) Gold.copy(alpha = 0.08f) else androidx.compose.ui.graphics.Color.Transparent)
                .clickable {
                    if (hasChildren) {
                        open = !open
                    } else if (node.externalUrl != null) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(node.externalUrl)))
                    } else {
                        node.articleId?.let(onNavigate)
                    }
                }
                .padding(start = (12 + depth * 18).dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (depth == 0) {
                if (node.icon == "tree") {
                    com.cheikhiyya.tariqa.ui.theme.SilsilaTreeMotif(modifier = Modifier.size(20.dp))
                } else {
                    Icon(
                        iconFor(node.icon),
                        contentDescription = null,
                        tint = com.cheikhiyya.tariqa.ui.theme.PrimaryText,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                if (hasChildren) "${node.title} (${node.children!!.size})" else node.title,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Right,
                color = TextDark,
                fontWeight = if (depth == 0) FontWeight.Bold else FontWeight.Normal,
            )
            if (hasChildren) {
                Icon(
                    if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = TextMuted,
                )
            } else if (node.externalUrl != null) {
                Icon(
                    Icons.Filled.OpenInNew,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        HorizontalDivider(color = BorderColor)
        if (hasChildren && open) {
            node.children!!.forEach { child ->
                MenuNodeRow(node = child, depth = depth + 1, onNavigate = onNavigate)
            }
        }
    }
}
