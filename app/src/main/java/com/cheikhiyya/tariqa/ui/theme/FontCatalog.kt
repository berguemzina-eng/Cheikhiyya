package com.cheikhiyya.tariqa.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.res.ResourcesCompat

/** خط واحد من الخطوط الموجودة داخل التطبيق. */
data class AppFont(val slug: String, val name: String) {
    /** اسم عربي للعرض في الإعدادات (إن كان معروفاً)، وإلا الاسم الإنجليزي. */
    val label: String get() = ARABIC_NAMES[slug] ?: name
}

private val ARABIC_NAMES = mapOf(
    "amiri" to "أميري",
    "arefruqaa" to "رقعة",
    "arefruqaaink" to "رقعة بالحبر",
    "ruwudu" to "روضو",
    "harmattan" to "هرمتان",
    "reemkufi" to "ريم كوفي",
    "reemkufiink" to "ريم كوفي حبر",
    "elmessiri" to "المسيري",
    "gulzar" to "نستعليق",
    "katibeh" to "كاتبة",
    "mirza" to "ميرزا",
    "lateef" to "لطيف",
    "kufam" to "كوفام",
    "rakkas" to "رقاص",
    "qahiri" to "قاهري",
    "alexandria" to "الإسكندرية",
    "notonaskharabic" to "نوتو نسخ",
    "cairo" to "القاهرة",
    "tajawal" to "تجوال",
    "scheherazadenew" to "شهرزاد",
    "ibmplexsansarabic" to "بلكس عربي",
    "readexpro" to "ريدكس",
    "notosansarabic" to "نوتو سانس",
    "markazitext" to "مركزي",
    "zain" to "زين",
    "notokufiarabic" to "نوتو كوفي",
    "vibes" to "فايبز",
    "blaka" to "بلاكا",
)

/**
 * قائمة الخطوط التي وضعها البناء داخل التطبيق (من fonts.txt).
 * تُقرأ من assets/font_list.txt، وملفات الخطوط في res/font باسم
 * f_<slug>_regular و f_<slug>_bold.
 */
object FontCatalog {
    var titleFonts: List<AppFont> = emptyList()
        private set
    var bodyFonts: List<AppFont> = emptyList()
        private set
    private var loaded = false
    private val cache = HashMap<String, FontFamily>()

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val lines = runCatching {
            context.assets.open("font_list.txt").bufferedReader(Charsets.UTF_8).readLines()
        }.getOrDefault(emptyList())
        val t = mutableListOf<AppFont>()
        val b = mutableListOf<AppFont>()
        for (line in lines) {
            val parts = line.trim().split('|')
            if (parts.size < 3 || resId(context, parts[1], "regular") == 0) continue
            val font = AppFont(parts[1], parts[2])
            if (parts[0] == "T") t += font else if (parts[0] == "B") b += font
        }
        titleFonts = t
        bodyFonts = b
    }

    /** الخط المختار، أو الأول في القائمة إن لم يُختر شيء أو حُذف من fonts.txt. */
    fun resolveTitle(selected: String): String =
        titleFonts.firstOrNull { it.slug == selected }?.slug ?: titleFonts.firstOrNull()?.slug.orEmpty()

    fun resolveBody(selected: String): String =
        bodyFonts.firstOrNull { it.slug == selected }?.slug ?: bodyFonts.firstOrNull()?.slug.orEmpty()

    @Suppress("DiscouragedApi")
    private fun resId(context: Context, slug: String, style: String): Int =
        context.resources.getIdentifier("f_${slug}_$style", "font", context.packageName)

    /** FontFamily لـ Compose. الخطوط المتغيّرة الوزن تأخذ الوزن من variationSettings. */
    @OptIn(ExperimentalTextApi::class)
    fun family(context: Context, slug: String, fallback: FontFamily): FontFamily {
        if (slug.isEmpty()) return fallback
        cache[slug]?.let { return it }
        val regular = resId(context, slug, "regular")
        if (regular == 0) return fallback
        val bold = resId(context, slug, "bold").takeIf { it != 0 } ?: regular
        fun w(id: Int, weight: Int) = Font(
            id, FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
        )
        val family = FontFamily(w(regular, 400), w(regular, 500), w(bold, 600), w(bold, 700))
        cache[slug] = family
        return family
    }

    /** Typeface عادي (للرسم على الصور المشاركة). */
    fun typeface(context: Context, slug: String, bold: Boolean): Typeface? {
        if (slug.isEmpty()) return null
        val id = resId(context, slug, if (bold) "bold" else "regular")
        if (id == 0) return null
        return runCatching { ResourcesCompat.getFont(context, id) }.getOrNull()
    }
}
