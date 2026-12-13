package com.cheikhiyya.tariqa.util

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.cheikhiyya.tariqa.MainActivity
import com.cheikhiyya.tariqa.R
import java.time.LocalDate

/** أداة الشاشة الرئيسية: «حكمة اليوم» من أقوال الطريقة، تتغير كل يوم. */
class VerseWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val hikma = com.cheikhiyya.tariqa.data.hikmaOfTheDay(LocalDate.now().toEpochDay())
        val text = "«${hikma.text}»\n— ${hikma.author}"
        val open = PendingIntent.getActivity(
            context,
            10,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_verse).apply {
                setTextViewText(R.id.widget_title, "حكمة اليوم")
                setTextViewText(R.id.widget_verse, text)
                setOnClickPendingIntent(R.id.widget_root, open)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
