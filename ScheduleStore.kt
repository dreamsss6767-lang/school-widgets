package com.example.schoolwidget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class Lesson(val day: Int, val title: String, val start: String, val end: String, val room: String = "")

object ScheduleStore {
    private const val PREFS = "school_widget"
    private const val KEY = "lessons"

    fun save(context: Context, lessons: List<Lesson>) {
        val array = JSONArray()
        lessons.forEach { lesson ->
            array.put(JSONObject().apply {
                put("day", lesson.day); put("title", lesson.title)
                put("start", lesson.start); put("end", lesson.end); put("room", lesson.room)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
        ScheduleWidgetProvider.refresh(context)
    }

    fun load(context: Context): List<Lesson> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                Lesson(o.optInt("day", 0), o.optString("title"), o.optString("start"), o.optString("end"), o.optString("room"))
            }
        } catch (_: Exception) { emptyList() }
    }

    fun todayIndex(): Int = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1; Calendar.TUESDAY -> 2; Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4; Calendar.FRIDAY -> 5; Calendar.SATURDAY -> 6
        else -> 7
    }

    fun minutes(value: String): Int? = try {
        val p = value.split(":")
        p[0].toInt() * 60 + p[1].toInt()
    } catch (_: Exception) { null }

    fun dayName(day: Int): String = listOf("", "ПОНЕДЕЛЬНИК", "ВТОРНИК", "СРЕДА", "ЧЕТВЕРГ", "ПЯТНИЦА", "СУББОТА", "ВОСКРЕСЕНЬЕ").getOrElse(day) { "РАСПИСАНИЕ" }
}
