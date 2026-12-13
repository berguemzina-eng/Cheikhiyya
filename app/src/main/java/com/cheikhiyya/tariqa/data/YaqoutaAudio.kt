package com.cheikhiyya.tariqa.data

// تلاوة الياقوتة بالصوت (اختياري، بدون إنترنت).
//
// 1) ضع ملف التلاوة في: app/src/main/res/raw/yaqouta.mp3
//    (الاسم بحروف لاتينية صغيرة فقط). إذا لم يوجد الملف لا يظهر المشغل.
// 2) لتمييز البيت الذي يُتلى ومتابعته تلقائيا، املأ القائمة أدناه بوقت
//    بداية كل بيت بالمللي ثانية، بالترتيب: العنصر الأول = بداية البيت 1،
//    الثاني = بداية البيت 2، ... (يمكن أن تكون أقصر من 178 إن كانت
//    التلاوة لبعض الأبيات فقط). إذا بقيت فارغة يعمل المشغل بدون تمييز.

const val YAQOUTA_AUDIO_RES = "yaqouta"

val YAQOUTA_TIMINGS_MS: List<Long> = emptyList()

/** رقم البيت الذي يُتلى عند الموضع [positionMs]، أو -1. */
fun yaqoutaVerseAt(positionMs: Long): Int {
    if (YAQOUTA_TIMINGS_MS.isEmpty() || positionMs < YAQOUTA_TIMINGS_MS[0]) return -1
    var idx = 0
    for (i in YAQOUTA_TIMINGS_MS.indices) {
        if (YAQOUTA_TIMINGS_MS[i] <= positionMs) idx = i else break
    }
    return idx + 1
}
