package com.example.schoolwidget

import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : Activity() {
    private lateinit var editor: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        handleIncoming(intent)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(20))
            setBackgroundColor(Color.rgb(17, 19, 23))
        }
        fun label(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        }
        root.addView(label("SCHOOL WIDGET", 12f, Color.LTGRAY, true))
        root.addView(label("Твоё расписание", 27f, Color.WHITE, true).apply { setPadding(0, dp(12), 0, dp(6)) })
        status = label("Отправь фото расписания сюда через «Поделиться».", 14f, Color.LTGRAY)
        root.addView(status)
        root.addView(label("Распознанный текст — проверь и при необходимости исправь:", 13f, Color.LTGRAY).apply { setPadding(0, dp(20), 0, dp(8)) })
        editor = EditText(this).apply {
            setTextColor(Color.WHITE); setHintTextColor(Color.GRAY); setHint("Пн\n08:30–09:15 Математика\n...")
            textSize = 15f; gravity = Gravity.TOP; setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(35, 38, 44)); minLines = 10
        }
        root.addView(editor, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val save = Button(this).apply {
            text = "СОХРАНИТЬ РАСПИСАНИЕ"
            setOnClickListener { saveSchedule() }
        }
        root.addView(save, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply { topMargin = dp(14) })
        val hint = label("Подсказка: в каждой строке желательно указать время, например 08:30–09:15, и название предмета. Дни недели указывай отдельными заголовками.", 12f, Color.GRAY)
        root.addView(hint.apply { setPadding(0, dp(12), 0, 0) })
        setContentView(root)
    }

    private fun handleIncoming(intent: android.content.Intent?) {
        if (intent?.action != android.content.Intent.ACTION_SEND) return
        val uri = intent.getParcelableExtra<Uri>(android.content.Intent.EXTRA_STREAM) ?: return
        status.text = "Распознаю фотографию…"
        try {
            val image = InputImage.fromFilePath(this, uri)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
                .addOnSuccessListener { result ->
                    editor.setText(result.text)
                    status.text = "Распознавание завершено. Проверь текст перед сохранением."
                }
                .addOnFailureListener { error ->
                    status.text = "Не удалось распознать фото: ${error.localizedMessage ?: "ошибка"}. Вставь текст вручную."
                }
        } catch (e: Exception) {
            status.text = "Не удалось открыть изображение. Попробуй отправить его ещё раз."
        }
    }

    private fun saveSchedule() {
        val lessons = ScheduleParser.parse(editor.text.toString())
        if (lessons.isEmpty()) {
            Toast.makeText(this, "Не нашёл строк с временем и предметами. Проверь формат.", Toast.LENGTH_LONG).show()
            return
        }
        ScheduleStore.save(this, lessons)
        val unknownDays = lessons.count { it.day == 0 }
        status.text = "Сохранено уроков: ${lessons.size}." + if (unknownDays > 0) " Для ${unknownDays} строк не определён день недели — добавь заголовки дней." else " Виджет обновлён."
        Toast.makeText(this, "Расписание сохранено", Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
