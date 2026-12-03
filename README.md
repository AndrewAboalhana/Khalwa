# خلوة (Khalwa) — com.aa.khalwa

Compose Multiplatform (Android + iOS) · MVI · SQLDelight (content.db + user.db) · Koin · Ktor.

## تشغيل الأندرويد
1. افتح الفولدر في Android Studio (مع Kotlin Multiplatform plugin) واعمل Gradle Sync.
2. شغّل `composeApp` على emulator أو موبايل.

## iOS من غير Mac
- ارفع المشروع على GitHub. `.github/workflows/ci.yml` بيبني الأندرويد، وبيبني iOS ويشغّله في simulator على macOS runner، وبيرفع screenshot كـ artifact.
- ده مجاني تمامًا لو الـ repo public. لو private فالدقايق محدودة (macOS بيستهلك ×10).
- موبايل iPhone حقيقي أو TestFlight محتاج Apple Developer Program ($99/سنة).

## الخطوات الجاية
- تعبئة content.db (فان دايك) وتضمينه في assets.
- شاشات: القارئ، التأمل، رحلتي، الكتاب، الإعدادات (حسب Figma).
- أيقونات التابات (SVG → Compose resources).
