# الآلة الحاسبة (Android Calculator)

تطبيق آلة حاسبة حديث لنظام Android مبني بلغة **Kotlin** وواجهة **Jetpack Compose (Material 3)** مع دعم كامل للغة العربية (RTL) وعرض رياضي من اليسار إلى اليمين (LTR).

## المميزات
- **العمليات الأساسية**: الجمع (`+`)، الطرح (`−`)، الضرب (`×`)، القسمة (`÷`)، الأقواس `( )`، والنسبة المئوية `%`.
- **الوضع العلمي**: الدوال المثلثية (`sin`, `cos`, `tan`) مع التبديل بين الدرجات (`DEG`) والراديان (`RAD`)، الجذر التربيعي (`√`)، الأس (`xʸ`)، اللوغاريتم (`log`, `ln`)، والثوابت (`π`, `e`).
- **معاينة فورية للنتيجة** أثناء الكتابة ودقة عالية في الكسور العشرية (مثل `0.1 + 0.2 = 0.3`).
- **سجل العمليات** مع إمكانية إعادة استخدام أي نتيجة أو مسح السجل.
- **مظهر داكن وفاتح** مع زر للتبديل السريع بينهما.
- **رسائل خطأ واضحة بالعربية** (مثل: لا يمكن القسمة على صفر، تعبير غير صالح).

## هيكل المشروع
- `app/src/main/java/com/example/calculator/CalculatorEngine.kt` — محرك تحليل وحساب التعبيرات الرياضية.
- `app/src/main/java/com/example/calculator/CalculatorViewModel.kt` — إدارة الحالة والسجل والوضع العلمي والمظهر.
- `app/src/main/java/com/example/calculator/ui/CalculatorScreen.kt` — واجهة المستخدم الكاملة بـ Jetpack Compose.
- `app/src/main/java/com/example/calculator/ui/theme/CalculatorTheme.kt` — ألوان وثيم Material 3.
- `app/src/test/java/com/example/calculator/CalculatorEngineTest.kt` — اختبارات الوحدة لمحرك الحساب.

## التشغيل والبناء
### باستخدام Android Studio
1. افتح مجلد `AndroidCalculator` في Android Studio.
2. انتظر حتى ينتهي Gradle Sync.
3. اضغط **Run** لتشغيل التطبيق على المحاكي أو الهاتف.

### باستخدام سطر الأوامر (Gradle)
```bash
# تشغيل الاختبارات
gradle testDebugUnitTest

# بناء ملف APK تجريبي
gradle assembleDebug
```
يُحفظ ملف الـ APK في:
`app/build/outputs/apk/debug/app-debug.apk`
