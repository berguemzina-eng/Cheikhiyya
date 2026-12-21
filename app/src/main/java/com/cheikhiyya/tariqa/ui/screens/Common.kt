package com.cheikhiyya.tariqa.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.ui.theme.CreamFixed
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.Primary

/**
 * شريط علوي موحّد لكل الشاشات الداخلية، بنفس روح الرئيسية:
 * تدرّج أخضر، نقش النجمة الثمانية الخفيف، حافة سفلية مزخرفة،
 * والعنوان بخط أميري الذهبي بجانب الختم.
 */
@Composable
fun CheikhiyyaTopBar(
    title: String,
    onBack: () -> Unit,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, com.cheikhiyya.tariqa.ui.theme.ScallopedBottomShape())
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Primary, com.cheikhiyya.tariqa.ui.theme.PrimaryLight)),
                com.cheikhiyya.tariqa.ui.theme.ScallopedBottomShape(),
            ),
    ) {
        com.cheikhiyya.tariqa.ui.theme.IslamicPatternBackground(
            modifier = Modifier.matchParentSize(),
            lineColor = Gold.copy(alpha = 0.09f),
            tileSize = 90f,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(CreamFixed, CircleShape)
                    .border(1.5.dp, Gold, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(painter = painterResource(id = R.drawable.logo_circular), contentDescription = null, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                title,
                color = com.cheikhiyya.tariqa.ui.theme.GoldLight,
                fontFamily = com.cheikhiyya.tariqa.ui.theme.LocalSufiFont.current,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            actions()
        }
    }
}

/** مشاركة نص عبر واتساب أو أي تطبيق آخر (لا يحتاج إذن الإنترنت). */
fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "مشاركة"))
}

/** يبحث عن مورد (صورة أو صوت) بالاسم، ويعيد 0 إن لم يوجد. */
@Suppress("DiscouragedApi")
fun resourceId(context: Context, name: String?, type: String): Int {
    if (name.isNullOrBlank()) return 0
    return context.resources.getIdentifier(name, type, context.packageName)
}
