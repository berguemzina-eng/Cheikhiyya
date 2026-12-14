package com.cheikhiyya.tariqa.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** أيقونة السبحة: حلقة من 11 حبة وحبة «الإمام» في الأسفل مع شرّابة. */
val TasbihIcon: ImageVector by lazy {
    fun PathBuilder.bead(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
        arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
        close()
    }
    ImageVector.Builder(
        name = "Tasbih",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(fill = SolidColor(Color.Black)) {
        val cx = 12f
        val cy = 10f
        val ring = 7f
        // حبّات الحلقة (نترك فراغا في الأسفل لحبة الإمام)
        for (i in 0 until 11) {
            val angle = Math.toRadians(-60.0 - i * 30.0)
            bead(cx + ring * cos(angle).toFloat(), cy - ring * sin(angle).toFloat(), 1.35f)
        }
        // حبة الإمام والشرّابة
        bead(cx, cy + ring + 0.6f, 1.7f)
        moveTo(11.3f, 19.2f)
        lineTo(12.7f, 19.2f)
        lineTo(13.6f, 23f)
        lineTo(10.4f, 23f)
        close()
    }.build()
}
