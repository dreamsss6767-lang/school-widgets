package com.example.schoolwidget

object ScheduleParser {
    private val timeRange = Regex("(\\d{1,2}:\\d{2})\\s*[-–—до]+\\s*(\\d{1,2}:\\d{2})")
    private val days = listOf(
        "понедельник" to 1, "пн" to 1, "вторник" to 2, "вт" to 2,
        "среда" to 3, "ср" to 3, "четверг" to 4, "чт" to 4,
        "пятница" to 5, "пт" to 5, "суббота" to 6, "сб" to 6,
        "воскресенье" to 7, "вс" to 7
    )

    fun parse(text: String): List<Lesson> {
        var currentDay = 0
        val result = mutableListOf<Lesson>()
        text.lines().forEach { original ->
            val line = original.trim().replace(Regex("\\s+"), " ")
            if (line.isBlank()) return@forEach
            val lower = line.lowercase()
            val dayMatch = days.firstOrNull { (name, _) ->
                Regex("(^|\\W)${Regex.escape(name)}(\\W|$)").containsMatchIn(lower)
            }
            if (dayMatch != null) currentDay = dayMatch.second
            val match = timeRange.find(line) ?: return@forEach
            val before = line.substring(0, match.range.first)
            val after = line.substring(match.range.last + 1)
            val title = (before + " " + after)
                .replace(Regex("^\\s*\\d+[.)]?\\s*"), "")
                .replace(Regex("\\bкаб\\.?\\s*\\d+\\b", RegexOption.IGNORE_CASE), "")
                .trim(' ', '-', '—', '|', ':')
            if (title.length >= 2) {
                val room = Regex("(?:каб\\.?\\s*)(\\d+)", RegexOption.IGNORE_CASE).find(line)?.groupValues?.get(1) ?: ""
                result.add(Lesson(currentDay, title, match.groupValues[1], match.groupValues[2], room))
            }
        }
        return result
    }
}
