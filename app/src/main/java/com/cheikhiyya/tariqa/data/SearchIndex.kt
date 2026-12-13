package com.cheikhiyya.tariqa.data

// فهرس البحث: يجمع كل نصوص التطبيق (المقالات، الزوايا، الشيوخ، الياقوتة،
// الحضرة، حزب الفلاح، عناوين القائمة) للبحث فيها بدون إنترنت.

data class SearchEntry(
    val title: String,      // اسم القسم
    val text: String,       // النص الذي يُبحث فيه ويُعرض منه مقتطف
    val destination: String, // وجهة التنقل (معرف مقال أو مسار شاشة)
)

/**
 * توحيد الكتابة العربية للبحث: حذف التشكيل والتطويل (ـ)، وتوحيد الألف
 * والهمزات والتاء المربوطة والألف المقصورة، حتى يجد "اللة" و"الله" و"الـلـه".
 */
fun normalizeArabic(input: String): String {
    val sb = StringBuilder(input.length)
    for (c in input) {
        when (c) {
            in 'ً'..'ٟ', 'ٰ', 'ـ' -> Unit // تشكيل + ألف خنجرية + تطويل
            'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
            'ة' -> sb.append('ه')
            'ى' -> sb.append('ي')
            'ؤ' -> sb.append('و')
            'ئ' -> sb.append('ي')
            else -> sb.append(c.lowercaseChar())
        }
    }
    // ضغط المسافات المتكررة (أبيات الياقوتة فيها مسافات كثيرة)
    return sb.toString().replace(Regex("\\s+"), " ").trim()
}

private fun collectMenuLeaves(nodes: List<MenuNode>, out: MutableList<SearchEntry>) {
    for (n in nodes) {
        val children = n.children
        if (children != null) {
            collectMenuLeaves(children, out)
        } else {
            val dest = n.articleId
            if (dest != null && dest != "home" && dest != "search" && dest != "settings") out += SearchEntry(n.title, n.title, dest)
        }
    }
}

val SEARCH_INDEX: List<SearchEntry> by lazy {
    val out = mutableListOf<SearchEntry>()

    // 1) عناوين القائمة (تشمل التصوف، السلسلة، المتحف...)
    collectMenuLeaves(MENU, out)

    // 2) المقالات فقرة فقرة
    val articles = ALL_ARTICLES + EXTRA_ZAWIYAS_ARTICLES + KHARIJEEN_ARTICLES + ANCESTORS_ARTICLES + SITE_EXTRA_ARTICLES
    for (a in articles) {
        a.body.forEach { p -> out += SearchEntry(a.title, p, a.id) }
    }

    // 3) أبيات الياقوتة (تفتح الشاشة على البيت نفسه)
    for (v in YAQOUTA_VERSES) {
        out += SearchEntry("الياقوتة — البيت ${v.number}", v.text.replace("==", "…"), "yaqouta?verse=${v.number}")
    }

    // 4) الحضرة
    for (v in HADRA_VERSES) {
        out += SearchEntry("الحضرة — البيت ${v.number}", v.text.replace("==", "…"), "hadra")
    }
    (HADRA_OPENING_DHIKR + HADRA_FINAL_DUA).forEach { out += SearchEntry("الحضرة", it.text, "hadra") }

    // 5) حزب الفلاح
    HIZB_AL_FALAH.forEach { out += SearchEntry("حزب الفلاح", it.text, "hizb_al_falah") }

    out
}

private val NORMALIZED_INDEX: List<Pair<SearchEntry, String>> by lazy {
    SEARCH_INDEX.map { it to normalizeArabic(it.title + " " + it.text) }
}

/** يعيد النتائج التي تحتوي كل كلمات البحث (بأي ترتيب). */
fun searchContent(query: String, limit: Int = 80): List<SearchEntry> {
    val words = normalizeArabic(query).split(' ').filter { it.length >= 2 }
    if (words.isEmpty()) return emptyList()
    return NORMALIZED_INDEX
        .asSequence()
        .filter { (_, norm) -> words.all { norm.contains(it) } }
        .map { it.first }
        .take(limit)
        .toList()
}
