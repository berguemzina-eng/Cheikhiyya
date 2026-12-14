package com.cheikhiyya.tariqa.ui.screens

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cheikhiyya.tariqa.ui.theme.BorderColor
import com.cheikhiyya.tariqa.ui.theme.CardBg
import com.cheikhiyya.tariqa.ui.theme.Cream
import com.cheikhiyya.tariqa.ui.theme.Gold
import com.cheikhiyya.tariqa.ui.theme.TextDark
import com.cheikhiyya.tariqa.ui.theme.TextMuted

/**
 * يجمع صور المعرض من res/drawable بالترتيب: gallery_<key>_1، gallery_<key>_2، ...
 * مثال: gallery_cheikhs_1.jpg، gallery_cheikhs_2.jpg ...
 * يكفي إضافة الصور بهذه الأسماء ليظهر المعرض تلقائيا.
 */
fun galleryImages(context: Context, key: String): List<Int> {
    val ids = mutableListOf<Int>()
    var n = 1
    while (n <= 300) {
        val id = resourceId(context, "gallery_${key}_$n", "drawable")
        if (id == 0) break
        ids += id
        n++
    }
    return ids
}

/**
 * معرض صور بشبكة من عمودين، والضغط على صورة يفتحها بملء الشاشة مع
 * إمكانية التكبير بإصبعين. [captions] عناوين اختيارية بنفس ترتيب الصور.
 */
@Composable
fun GalleryScreen(title: String, galleryKey: String, onBack: () -> Unit, captions: List<String> = emptyList()) {
    val context = LocalContext.current
    val images = remember(galleryKey) { galleryImages(context, galleryKey) }
    var openIndex by remember { mutableIntStateOf(-1) }

    Scaffold(
        topBar = { CheikhiyyaTopBar(title = title, onBack = onBack) },
        containerColor = Cream,
    ) { padding ->
        if (images.isEmpty()) {
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                com.cheikhiyya.tariqa.ui.theme.EmeraldStarIcon(Icons.Filled.PhotoLibrary, boxSize = 96.dp, iconSize = 34.dp)
                Spacer(Modifier.height(14.dp))
                Text(
                    "لم تُضَف صور هذا المعرض بعد.\nسيُضاف قريبا بإذن الله",
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(images) { index, resId ->
                    Column(
                        modifier = Modifier
                            .background(CardBg, RoundedCornerShape(12.dp))
                            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { openIndex = index },
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = captions.getOrNull(index),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        )
                        captions.getOrNull(index)?.let {
                            Text(
                                it,
                                color = TextDark,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                maxLines = 2,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (openIndex in images.indices) {
        ZoomableImageDialog(resId = images[openIndex], caption = captions.getOrNull(openIndex)) { openIndex = -1 }
    }
}

@Composable
private fun ZoomableImageDialog(resId: Int, caption: String?, onDismiss: () -> Unit) {
    var scale by remember(resId) { mutableFloatStateOf(1f) }
    var offset by remember(resId) { mutableStateOf(Offset.Zero) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = caption,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(resId) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset = if (scale == 1f) Offset.Zero else offset + pan
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    ),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
            }
            caption?.let {
                Text(
                    it,
                    color = Color.White,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(14.dp),
                )
            }
        }
    }
}
