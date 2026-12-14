package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * أيقونة داخل نجمة ثمانية «زمرّد مضيء»: تدرّج زمرّدي من الأعلى نحو الأسفل
 * كأنه ضوء على حجر كريم، وإطار ذهبي متدرّج، وأيقونة بذهبي فاتح.
 */
@Composable
fun EmeraldStarIcon(icon: ImageVector, boxSize: Dp = 38.dp, iconSize: Dp = 15.dp) {
    Box(modifier = Modifier.size(boxSize), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(boxSize)) {
            val c = center
            val half = size.minDimension * 0.36f
            // مربع مستقيم ومربع مائل 45°، ثم نوحّدهما في شكل نجمة واحد
            fun square(angleDeg: Double): androidx.compose.ui.graphics.Path {
                val p = androidx.compose.ui.graphics.Path()
                for (k in 0 until 4) {
                    val a = Math.toRadians(angleDeg + 45.0 + k * 90.0)
                    val r = half * 1.4142f
                    val x = c.x + r * kotlin.math.cos(a).toFloat()
                    val y = c.y + r * kotlin.math.sin(a).toFloat()
                    if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                return p
            }
            val star = androidx.compose.ui.graphics.Path().apply {
                op(square(0.0), square(45.0), androidx.compose.ui.graphics.PathOperation.Union)
            }
            val emerald = Brush.radialGradient(
                colors = listOf(Color(0xFF1F7A57), Color(0xFF0B3D2E), Color(0xFF06251C)),
                center = androidx.compose.ui.geometry.Offset(c.x, size.height * 0.32f),
                radius = size.minDimension * 0.72f,
            )
            val gold = Brush.linearGradient(
                colors = listOf(Color(0xFFF3DE9A), Color(0xFFC9A24B), Color(0xFF8E6A22)),
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = androidx.compose.ui.geometry.Offset(size.width, size.height),
            )
            drawPath(star, emerald)
            drawPath(star, gold, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx()))
        }
        Icon(icon, contentDescription = null, tint = Color(0xFFF3DE9A), modifier = Modifier.size(iconSize))
    }
}
