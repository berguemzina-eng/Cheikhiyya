package com.cheikhiyya.tariqa.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.io.FileOutputStream

/**
 * يصنع صورة مزخرفة (1080×1350، مناسبة لواتساب وإنستغرام وتيك توك) فيها
 * بيت أو حكمة، ثم يفتح قائمة المشاركة.
 */
object ShareCard {
    private const val W = 1080
    private const val H = 1350

    /** خط العناوين المختار في الإعدادات، أو خط الهاتف إن لم يوجد. */
    private fun amiri(context: Context, bold: Boolean): Typeface {
        val cat = com.cheikhiyya.tariqa.ui.theme.FontCatalog
        cat.load(context)
        val slug = cat.resolveTitle(com.cheikhiyya.tariqa.settings.AppSettings.titleFont)
        return cat.typeface(context, slug, bold)
            ?: Typeface.create(Typeface.SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    fun share(context: Context, mainText: String, caption: String) {
        val bmp = render(context, mainText, caption)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "cheikhiyya_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        dir.listFiles()?.filter { it != file }?.forEach { it.delete() }

        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$mainText\n— $caption")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "مشاركة كصورة"))
    }

    private fun render(context: Context, mainText: String, caption: String): Bitmap {
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val gold = Color.rgb(0xC9, 0xA2, 0x4B)
        val goldLight = Color.rgb(0xE4, 0xC9, 0x7A)
        c.drawColor(Color.rgb(0x06, 0x25, 0x1C))

        // نقش النجوم الثمانية الخفيف
        val star = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(28, 0xE4, 0xC9, 0x7A)
        }
        val tile = 135f
        var y = 0f
        while (y < H + tile) {
            var x = 0f
            while (x < W + tile) {
                val s = tile * 0.32f
                c.drawRect(x - s, y - s, x + s, y + s, star)
                c.save()
                c.rotate(45f, x, y)
                c.drawRect(x - s, y - s, x + s, y + s, star)
                c.restore()
                x += tile
            }
            y += tile
        }

        // إطار ذهبي مزدوج
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = gold; strokeWidth = 5f }
        c.drawRoundRect(RectF(50f, 50f, W - 50f, H - 50f), 36f, 36f, frame)
        frame.strokeWidth = 2f
        c.drawRoundRect(RectF(72f, 72f, W - 72f, H - 72f), 26f, 26f, frame)

        // النص الرئيسي: نصغّر الخط حتى يتسع
        val textWidth = W - 240
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(0xEF, 0xE7, 0xD3)
            typeface = amiri(context, bold = false)
        }
        var size = 76f
        var layout: StaticLayout
        do {
            size -= 4f
            paint.textSize = size
            layout = StaticLayout.Builder.obtain(mainText, 0, mainText.length, paint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.45f)
                .build()
        } while (layout.height > H - 560 && size > 34f)
        val top = (H - layout.height) / 2f - 40f
        c.save()
        c.translate(120f, top)
        layout.draw(c)
        c.restore()

        // التوقيع
        val cap = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldLight
            textSize = 38f
            typeface = amiri(context, bold = true)
        }
        val capLayout = StaticLayout.Builder.obtain(caption, 0, caption.length, cap, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()
        c.save()
        c.translate(120f, top + layout.height + 50f)
        capLayout.draw(c)
        c.restore()

        val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = amiri(context, bold = true)
        }
        c.drawText("الطريقة الشيخية الشاذلية", W / 2f, H - 120f, footer)
        return bmp
    }
}
