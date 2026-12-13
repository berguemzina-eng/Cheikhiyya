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
    private const val COUNTER_PREFIX = "counter_"

    const val MIN_FONT_SCALE = 0.85f
    const val MAX_FONT_SCALE = 1.6f

    private var prefs: SharedPreferences? = null

    var darkMode by mutableStateOf(false)
        private set

    var fontScale by mutableFloatStateOf(1f)
        private set

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        darkMode = p.getBoolean(KEY_DARK, false)
        fontScale = p.getFloat(KEY_FONT, 1f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)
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
