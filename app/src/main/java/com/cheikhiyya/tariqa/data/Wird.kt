package com.cheikhiyya.tariqa.data

/** عنصر من الورد اليومي: يفتح شاشته، ويُعلَّم «تمّ» لليوم. */
data class WirdItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val destination: String,
)

val WIRD_ITEMS: List<WirdItem> = listOf(
    WirdItem("hizb", "حزب الفلاح", "ورد الطريقة", "hizb_al_falah"),
    WirdItem("adkar", "الأذكار العامة", "أذكار الطريقة اليومية", "adkar_amma"),
    WirdItem("tasbih", "المسبحة", "مئة من الذكر", "tasbih"),
    WirdItem("yaqouta", "الياقوتة", "قراءة من أبياتها", "yaqouta"),
    WirdItem("hadra", "الحضرة", "عند الاجتماع", "hadra"),
)

/** أقسام «اكتشف» في الرئيسية. */
data class DiscoverItem(val title: String, val destination: String, val icon: String)

val DISCOVER_ITEMS: List<DiscoverItem> = listOf(
    DiscoverItem("الطريقة الشيخية", "tariqa_cheikhiyya", "star"),
    DiscoverItem("الشيخ الحالي", "sidi_hamza", "person"),
    DiscoverItem("سلسلة الطريقة", "silsila_chooser", "tree"),
    DiscoverItem("سلسلة الشيخ بوعمامة", "bouamama_intro", "series"),
    DiscoverItem("التصوف", "tassawof", "book"),
    DiscoverItem("المؤسس سيدي الشيخ", "sidi_abdelkader", "person"),
    DiscoverItem("شروط الانتساب", "tariqa_conditions", "check"),
    DiscoverItem("العهد والبيعة", "baya_adab", "hand"),
    DiscoverItem("المواسم والمناسبات", "calendar", "event"),
    DiscoverItem("خريطة الزوايا", "zawiya_map", "map"),
    DiscoverItem("الإعدادات والتذكير", "settings", "settings"),
)

/** مقالات مقترحة تظهر في «تابع القراءة» قبل أن يقرأ المستخدم شيئا. */
val SUGGESTED_ARTICLES: List<String> = listOf(
    "sidi_abdelkader",
    "bouamama_intro",
    "nisbat_yaqouta",
    "zawiya_markaziya",
)
