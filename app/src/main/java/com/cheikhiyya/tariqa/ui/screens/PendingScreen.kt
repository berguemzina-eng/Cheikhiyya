package com.cheikhiyya.tariqa.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingScreen(title: String, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            CheikhiyyaTopBar(title = title, onBack = onBack)
        },
        containerColor = Cream,
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // شارة دائرية بنفس أسلوب باقي التطبيق (خلفية خضراء، أيقونة ذهبية)
            com.cheikhiyya.tariqa.ui.theme.EmeraldStarIcon(Icons.Filled.HourglassTop, boxSize = 96.dp, iconSize = 34.dp)

            Spacer(Modifier.height(24.dp))

            Text(
                title,
                color = TextDark,
                fontFamily = com.cheikhiyya.tariqa.ui.theme.LocalSufiFont.current,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            IslamicDivider(modifier = Modifier.fillMaxWidth(0.6f))

            Spacer(Modifier.height(14.dp))

            Text(
                "لم يُضَف محتوى هذا القسم إلى التطبيق بعد.",
                textAlign = TextAlign.Center,
                color = TextMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "سيُضاف قريبا بإذن الله",
                textAlign = TextAlign.Center,
                color = com.cheikhiyya.tariqa.ui.theme.PrimaryText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
    }
}
