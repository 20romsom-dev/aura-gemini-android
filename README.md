# ✨ Aura Gemini — Android AI Chat, Vision & Image Studio

تطبيق أندرويد أصلي (Native Android) مبني بالكامل باستخدام **Kotlin + Jetpack Compose + Material 3 Expressive** يتصل مباشرة بـ **Google Gemini API**، مصمم بهوية بصرية راقية وتأثيرات حركية سلسة (Animations & Transitions).

---

## 🌟 المميزات الرئيسية (Features)

- **💬 محادثة ذكية مع Gemini API**: دعم كامل للمحادثات المتعددة (Multi-turn) مع سياق المحادثة، وتبديل فوري بين النماذج (`Gemini 2.5 Flash`, `Gemini 2.5 Pro`, `Gemini 2.0 Flash`, `Gemini 2.0 Flash-Lite` أو أي Model ID مخصص).
- **👁️ قراءة وتحليل الصور (Multimodal Vision)**: ارفع أي صورة من المعرض واطلب من Gemini تحليلها، شرحها، استخراج النصوص منها، أو الإجابة عن أسئلة حولها.
- **🎨 استوديو إنشاء الصور (Image Studio)**: إنشاء صور احترافية مباشرة من الوصف النصي عبر **Gemini 2.0 Native Image Generation** أو **Imagen 3** مع إمكانية المعاينة بملء الشاشة (Lightbox) وحفظ الصورة في المعرض بنقرة واحدة.
- **⚙️ شاشة إعدادات متكاملة (Settings & API)**:
  - إدخال وحفظ مفتاح **Gemini API Key** بأمان عبر Jetpack DataStore مع زر إظهار/إخفاء.
  - زر **Test Connection** لاختبار المفتاح والنموذج مباشرة.
  - اختيار نموذج الشات ونموذج إنشاء الصور.
  - التحكم في درجة الإبداع (**Temperature**) وتعليمات النظام (**System Instruction**).
  - التبديل بين المظهر الداكن (**Aurora Dark**) والفاتح (**Pearl Light**) ومظهر النظام.
- **🚀 شاشة تحميل متحركة (Animated Splash Preload)**: كرة Gemini النجمية الدوارة مع تأثير التوهج (Aurora Glow) وشريط تحميل متدرج وانتقال سلس إلى الشات.
- **✨ تأثيرات وانتقالات احترافية**:
  - انتقالات `NavHost` سلسة (Shared-Axis Slide + Fade).
  - إطار متدرج متحرك حول مربع الكتابة أثناء التفاعل أو التوليد.
  - مؤشر تفكير نابض (`AuroraThinkingIndicator`) مع استجابة لمسية (Haptic Feedback).

---

## 🏗️ البنية الهندسية (Architecture)

```text
app/src/main/java/com/auragemini/app/
├── MainActivity.kt                  # Edge-to-edge host + Animated NavHost
├── data/
│   ├── Models.kt                    # ChatMessage, AppSettings, Model catalogs
│   ├── SettingsRepository.kt        # Jetpack DataStore Preferences persistence
│   ├── GeminiApiClient.kt           # OkHttp + Kotlinx Serialization REST client
│   └── ImageUtils.kt                # Base64 JPEG compression, decoding & MediaStore save
├── viewmodel/
│   └── AuraViewModel.kt             # Unidirectional StateFlow state management
└── ui/
    ├── theme/Theme.kt               # Material 3 Expressive color scheme, shapes & typography
    ├── components/AuroraEffects.kt  # GeminiSparkleOrb, AuroraBrush, ThinkingIndicator
    └── screens/
        ├── SplashPreloadScreen.kt   # Animated preload splash screen
        ├── ChatScreen.kt            # Chat, Vision, Image Studio, Model Sheet & Lightbox
        └── SettingsScreen.kt        # API Key, Connection Test, Models & Appearance
```

---

## 🛠️ التشغيل والبناء (Build & Run)

1. افتح المشروع في **Android Studio** (Ladybug أو أحدث) مع JDK 17+.
2. قم ببناء التطبيق:
   ```bash
   ./gradlew assembleDebug
   ```
3. احصل على مفتاح API مجاني من [Google AI Studio](https://aistudio.google.com/apikey).
4. افتح التطبيق → اذهب إلى **Settings** → ألصق مفتاح الـ API → اضغط **Test Connection** ثم **Save Configuration**.

---

## 📦 التحميل التلقائي للـ APK (GitHub Actions)

يحتوي المستودع على Workflow جاهز في `.github/workflows/android-ci.yml` يقوم ببناء ملف `app-debug.apk` تلقائياً مع كل Push ورفعه كـ Artifact جاهز للتحميل من تبويب **Actions**.
