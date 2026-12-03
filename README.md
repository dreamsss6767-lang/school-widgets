# School Widget — Android project

Native Android starter project (Kotlin) with:
- Android share target for images (`ACTION_SEND`, `image/*`), so a photo can be sent from Telegram/MAX using Share.
- On-device text recognition using Google ML Kit.
- Editable OCR result before saving.
- Android home-screen widget showing today's lessons and the next lesson.

## Build
1. Open this folder in Android Studio (Giraffe or newer; recommended current stable).
2. Let Gradle sync and download dependencies.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the generated APK on the Android phone.
5. In Telegram/MAX open a timetable photo > Share > School Widget.
6. Check the recognized text and correct it, then tap Save.
7. Add the School Widget widget to the home screen (long-press home screen > Widgets).

## Important limitations of this first version
- Android apps cannot silently read private Telegram/MAX chats. The supported flow is explicit Share.
- OCR is on-device, but the bundled ML Kit Latin recognizer may not reliably recognize Russian/Cyrillic text in every timetable. Always check the extracted text before saving.
- The parser expects lesson rows to contain a time range such as `08:30–09:15` and a subject. Add weekday headings (`Понедельник`, `Вторник`, etc.) so the widget can assign lessons to days.
- This is a starter implementation, not a tested release APK. Build and test on the target phone before relying on it.
