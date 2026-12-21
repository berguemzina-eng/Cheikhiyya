package com.cheikhiyya.tariqa.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.reflect.KProperty

/**
 * إعدادات التطبيق المحفوظة على الهاتف (بدون إنترنت):
 *  - الوضع الليلي
 *  - حجم الخط
 *  - عدّادات الأذكار (المسبحة، حزب الفلاح، الحضرة) حتى لا تضيع عند الخروج
 *
 * القيم مخزنة في SharedPreferences، ومعروضة كـ "state" لـ Compose حتى
 * تتحدث الواجهة كلها فورا عند تغيير الإعداد.
 */
object AppSettings {
    const val PREFS_NAME = "cheikhiyya_prefs"
    private const val KEY_DARK = "dark_mode"
    private const val KEY_FONT = "font_scale"
    private const val KEY_CLASSIC = "classic_design"
    private const val COUNTER_PREFIX = "counter_"

    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.6f

    private var prefs: SharedPreferences? = null

    var darkMode by mutableStateOf(false)
        private set

    var fontScale by mutableFloatStateOf(1f)
        private set

    /** true = التصميم الكلاسيكي (القديم)، false = «الزمرّد والنور» (الجديد). */
    var classicDesign by mutableStateOf(true)
        private set

    // ===================== التذكير بالورد =====================
    private const val KEY_REMIND = "reminders_enabled"
    private const val KEY_MORNING = "reminder_morning"
    private const val KEY_EVENING = "reminder_evening"

    var remindersEnabled by mutableStateOf(false)
        private set

    /** وقت التذكير بالدقائق من منتصف الليل (الافتراضي 6:30 و 19:00). */
    var morningMinutes by mutableIntStateOf(6 * 60 + 30)
        private set
    var eveningMinutes by mutableIntStateOf(19 * 60)
        private set

    fun updateReminders(enabled: Boolean, morning: Int = morningMinutes, evening: Int = eveningMinutes) {
        remindersEnabled = enabled
        morningMinutes = morning
        eveningMinutes = evening
        prefs?.edit()
            ?.putBoolean(KEY_REMIND, enabled)
            ?.putInt(KEY_MORNING, morning)
            ?.putInt(KEY_EVENING, evening)
            ?.apply()
    }

    // ===================== نوع الخط =====================
    private const val KEY_TITLE_FONT = "title_font"
    private const val KEY_BODY_FONT = "body_font"

    /** خط العناوين المختار (فارغ = الافتراضي، أي الأول في fonts.txt). */
    var titleFont by mutableStateOf("")
        private set

    /** خط النصوص المختار (فارغ = الافتراضي). */
    var bodyFont by mutableStateOf("")
        private set

    fun updateTitleFont(slug: String) {
        titleFont = slug
        prefs?.edit()?.putString(KEY_TITLE_FONT, slug)?.apply()
    }

    fun updateBodyFont(slug: String) {
        bodyFont = slug
        prefs?.edit()?.putString(KEY_BODY_FONT, slug)?.apply()
    }

    fun updateClassicDesign(classic: Boolean) {
        classicDesign = classic
        prefs?.edit()?.putBoolean(KEY_CLASSIC, classic)?.apply()
    }

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        darkMode = p.getBoolean(KEY_DARK, false)
        classicDesign = p.getBoolean(KEY_CLASSIC, true)
        titleFont = p.getString(KEY_TITLE_FONT, "").orEmpty()
        bodyFont = p.getString(KEY_BODY_FONT, "").orEmpty()
        remindersEnabled = p.getBoolean(KEY_REMIND, false)
        morningMinutes = p.getInt(KEY_MORNING, 6 * 60 + 30)
        eveningMinutes = p.getInt(KEY_EVENING, 19 * 60)
        fontScale = p.getFloat(KEY_FONT, 1f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        recentArticles = p.getString(KEY_RECENT, "").orEmpty().split('|').filter { it.isNotBlank() }
        favorites = p.getString(KEY_FAV, "").orEmpty().split('|').filter { it.isNotBlank() }.toSet()
        wirdHistory = p.getString(KEY_WIRD_HISTORY, "").orEmpty().split('|').filter { it.isNotBlank() }.toSet()
        refreshWirdDay()
    }

    // ===================== آخر ما قُرئ =====================
    private const val KEY_RECENT = "recent_articles"
    private const val KEY_FAV = "favorite_articles"

    /** آخر المقالات المقروءة، الأحدث أولا (حتى 8). */
    var recentArticles by mutableStateOf<List<String>>(emptyList())
        private set

    fun markRead(articleId: String) {
        recentArticles = (listOf(articleId) + recentArticles.filter { it != articleId }).take(8)
        prefs?.edit()?.putString(KEY_RECENT, recentArticles.joinToString("|"))?.apply()
    }

    // ===================== المفضلة =====================
    var favorites by mutableStateOf<Set<String>>(emptySet())
        private set

    fun isFavorite(articleId: String) = articleId in favorites

    fun toggleFavorite(articleId: String) {
        favorites = if (articleId in favorites) favorites - articleId else favorites + articleId
        prefs?.edit()?.putString(KEY_FAV, favorites.joinToString("|"))?.apply()
    }

    // ===================== الورد اليومي =====================
    // يُحفظ ما أُنجز من الورد لليوم الحالي فقط، ويبدأ من جديد كل يوم.
    private const val KEY_WIRD_DAY = "wird_day"
    private const val KEY_WIRD_DONE = "wird_done"

    var wirdDone by mutableStateOf<Set<String>>(emptySet())
        private set

    private fun today(): String = java.time.LocalDate.now().toString()

    /** إذا تغيّر اليوم يُصفَّر الورد. يُستدعى عند فتح الرئيسية وشاشة الأوراد. */
    fun refreshWirdDay() {
        val p = prefs ?: return
        val day = today()
        if (p.getString(KEY_WIRD_DAY, null) != day) {
            p.edit().putString(KEY_WIRD_DAY, day).putString(KEY_WIRD_DONE, "").apply()
            wirdDone = emptySet()
        } else {
            wirdDone = p.getString(KEY_WIRD_DONE, "").orEmpty().split('|').filter { it.isNotBlank() }.toSet()
        }
    }

    fun toggleWird(item: String) {
        refreshWirdDay()
        wirdDone = if (item in wirdDone) wirdDone - item else wirdDone + item
        prefs?.edit()?.putString(KEY_WIRD_DAY, today())?.putString(KEY_WIRD_DONE, wirdDone.joinToString("|"))?.apply()

        // سجل المداومة: يُحسب اليوم «مكتملا» إذا أُتمّ الورد كله
        val complete = com.cheikhiyya.tariqa.data.WIRD_ITEMS.all { it.id in wirdDone }
        wirdHistory = if (complete) wirdHistory + today() else wirdHistory - today()
        val keep = wirdHistory.sorted().takeLast(120).toSet()
        wirdHistory = keep
        prefs?.edit()?.putString(KEY_WIRD_HISTORY, keep.joinToString("|"))?.apply()
    }

    // ===================== سجل المداومة =====================
    private const val KEY_WIRD_HISTORY = "wird_history"

    /** الأيام التي أُتمّ فيها الورد كاملا (بصيغة yyyy-MM-dd). */
    var wirdHistory by mutableStateOf<Set<String>>(emptySet())
        private set

    /** عدد الأيام المتتالية التي أُتمّ فيها الورد، حتى اليوم أو أمس. */
    fun wirdStreak(): Int {
        var day = java.time.LocalDate.now()
        if (day.toString() !in wirdHistory) day = day.minusDays(1)
        var count = 0
        while (day.toString() in wirdHistory) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    fun updateDarkMode(enabled: Boolean) {
        darkMode = enabled
        prefs?.edit()?.putBoolean(KEY_DARK, enabled)?.apply()
    }

    fun updateFontScale(scale: Float) {
        val s = scale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
        fontScale = s
        prefs?.edit()?.putFloat(KEY_FONT, s)?.apply()
    }

    fun getInt(key: String, default: Int): Int = prefs?.getInt(key, default) ?: default

    fun putInt(key: String, value: Int) {
        prefs?.edit()?.putInt(key, value)?.apply()
    }

    fun counterKey(name: String) = COUNTER_PREFIX + name

    /** يمسح كل العدادات المحفوظة التي تبدأ بالبادئة المعطاة (مثلا "hizb_"). */
    fun resetCounters(prefix: String = "") {
        val p = prefs ?: return
        val editor = p.edit()
        p.all.keys
            .filter { it.startsWith(COUNTER_PREFIX + prefix) }
            .forEach { editor.remove(it) }
        editor.apply()
        resetGeneration += 1
    }

    /** يزيد عند كل "تصفير" حتى تعيد الشاشات المفتوحة قراءة العدادات. */
    var resetGeneration by mutableIntStateOf(0)
        private set
}

/** عدّاد محفوظ في ذاكرة الهاتف. يُستعمل هكذا: `var count by rememberSavedCounter("tasbih")`. */
class SavedCounter(private val key: String) {
    private val state = mutableIntStateOf(AppSettings.getInt(key, 0))

    var value: Int
        get() = state.intValue
        set(v) {
            state.intValue = v
            AppSettings.putInt(key, v)
        }

    operator fun getValue(thisRef: Any?, property: KProperty<*>): Int = value

    operator fun setValue(thisRef: Any?, property: KProperty<*>, newValue: Int) {
        value = newValue
    }
}

/**
 * عدّاد يُحفظ تلقائيا باسم [name]: يبقى عند الخروج من الشاشة أو إغلاق
 * التطبيق، ويعود إلى الصفر فقط عند الضغط على زر التصفير.
 */
@Composable
fun rememberSavedCounter(name: String): SavedCounter {
    val key = AppSettings.counterKey(name)
    val generation = AppSettings.resetGeneration
    return remember(key, generation) { SavedCounter(key) }
}
