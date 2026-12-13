package com.cheikhiyya.tariqa.util

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.cheikhiyya.tariqa.data.Occasion
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * أدوات التقويم الهجري (أم القرى) — تعمل بدون إنترنت عبر مكتبة ICU في
 * أندرويد. قد يختلف التاريخ يوما واحدا عن الرؤية المحلية في بلدك.
 */
object Hijri {

    private fun newCalendar(): IslamicCalendar = IslamicCalendar().apply {
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
    }

    /** السنة الهجرية الحالية. */
    fun currentYear(): Int = newCalendar().apply { timeInMillis = System.currentTimeMillis() }.get(Calendar.YEAR)

    /** التاريخ الميلادي لتاريخ هجري. */
    fun toGregorian(year: Int, month: Int, day: Int): LocalDate {
        val cal = newCalendar()
        cal.clear()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month - 1)
        cal.set(Calendar.DAY_OF_MONTH, day)
        cal.set(Calendar.HOUR_OF_DAY, 12)
        return Instant.ofEpochMilli(cal.timeInMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    /** كتابة تاريخ ميلادي بالتقويم الهجري، مثل: 12 ربيع الأول 1448 هـ */
    fun format(date: LocalDate): String = runCatching {
        val fmt = android.icu.text.DateFormat.getDateInstance(
            android.icu.text.DateFormat.LONG,
            ULocale("ar@calendar=islamic-umalqura"),
        )
        fmt.format(java.util.Date.from(date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()))
    }.getOrDefault("")

    /**
     * أقرب موعد قادم للمناسبة (اليوم أو بعده). للمواسم التقريبية نعيد
     * أول يوم من شهرها، ويُعرض معها النص التقريبي.
     */
    fun nextDate(o: Occasion, today: LocalDate = LocalDate.now()): LocalDate? = runCatching {
        if (o.hijriMonth in 1..12) {
            val y = currentYear()
            val thisYear = toGregorian(y, o.hijriMonth, o.hijriDay)
            if (!thisYear.isBefore(today)) thisYear else toGregorian(y + 1, o.hijriMonth, o.hijriDay)
        } else if (o.gregorianMonth in 1..12) {
            val first = LocalDate.of(today.year, o.gregorianMonth, 1)
            if (o.gregorianMonth >= today.monthValue) first else first.plusYears(1)
        } else {
            null
        }
    }.getOrNull()
}
