package com.example.schoolwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            val today = ScheduleStore.todayIndex()
            val date = SimpleDateFormat("d MMMM", Locale("ru")).format(Date())
            views.setTextViewText(R.id.widget_day, "${ScheduleStore.dayName(today)}  ·  $date")
            val lessons = ScheduleStore.load(context).filter { it.day == today }.sortedBy { ScheduleStore.minutes(it.start) ?: 0 }
            if (lessons.isEmpty()) {
                views.setTextViewText(R.id.widget_current, "Расписание не найдено")
                views.setTextViewText(R.id.widget_next, "Открой приложение и отправь фото через «Поделиться».")
                views.setTextViewText(R.id.widget_list, "После распознавания проверь текст и сохрани расписание.")
            } else {
                val now = java.util.Calendar.getInstance().let { it.get(java.util.Calendar.HOUR_OF_DAY) * 60 + it.get(java.util.Calendar.MINUTE) }
                val nextIndex = lessons.indexOfFirst { (ScheduleStore.minutes(it.end) ?: 0) > now }
                val current = if (nextIndex >= 0) lessons[nextIndex] else null
                val next = if (nextIndex >= 0) lessons.getOrNull(nextIndex + 1) else null
                views.setTextViewText(R.id.widget_current, current?.let { "${it.title}" } ?: "Уроки на сегодня закончились")
                views.setTextViewText(R.id.widget_next, current?.let { "Сейчас / далее: ${it.start}–${it.end}" } ?: "Можно отдыхать")
                val list = lessons.take(6).mapIndexed { i, l ->
                    val marker = if (current == l) "●" else "${i + 1}."
                    "$marker  ${l.start}  ${l.title}" + if (l.room.isNotBlank()) " · ${l.room}" else ""
                }.joinToString("\n")
                views.setTextViewText(R.id.widget_list, list + (if (next != null) "\n\nСледующий: ${next.title}" else ""))
            }
            manager.updateAppWidget(id, views)
        }
    }
}
