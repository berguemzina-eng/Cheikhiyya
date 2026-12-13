package com.cheikhiyya.tariqa.util

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.cheikhiyya.tariqa.MainActivity
import com.cheikhiyya.tariqa.R
import com.cheikhiyya.tariqa.data.YAQOUTA_VERSES
import java.time.LocalDate

/** أداة الشاشة الرئيسية: «بيت اليوم» من الياقوتة، يتغير كل يوم. */
class VerseWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val verse = YAQOUTA_VERSES[(LocalDate.now().toEpochDay() % YAQOUTA_VERSES.size).toInt()]
        val text = verse.text.replace(Regex("\\s+"), " ").split(" == ").joinToString("\n") { it.trim() }
        val open = PendingIntent.getActivity(
            context,
            10,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_verse).apply {
                setTextViewText(R.id.widget_title, "بيت اليوم · الياقوتة ${verse.number}")
                setTextViewText(R.id.widget_verse, text)
                setOnClickPendingIntent(R.id.widget_root, open)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
