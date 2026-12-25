# ذَكِّر — Zhakkir

تطبيق أندرويد خفيف ومفتوح المصدر لأذكار الصباح والمساء والتذكير الدوري بالصلاة على النبي ﷺ، مع تنبيهات صوتية ونصية ووضع قراءة ليلي فحمي مريح للعين.

[صفحة التطبيق](https://abdulrhmanpromax.github.io/#zhakkir) · [أحدث إصدار (APK)](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) · [الإبلاغ عن مشكلة](https://github.com/abdulrhmanpromax/zhakkir/issues)

---

## المميزات الرئيسية

- **أذكار الصباح والمساء:** تصفح وقراءة الأذكار بواجهة عربية واضحة ومريحة للعين.
- **تذكير دوري:** منبّه صوتي ونصي خفيف للتذكير بالأذكار والصلاة على النبي ﷺ مع دعم الأصوات المخصصة.
- **وضع ليلي فحمي:** تصميم داكن يقلل إجهاد العين أثناء القراءة.
- **دعم اللغتين:** العربية والإنجليزية (`ar`, `en`).
- **بناء آلي (CI):** يتم بناء ملف APK تلقائياً عبر GitHub Actions (`.github/workflows/build-apk.yml`).

---

## المواصفات التقنية

- **اللغة:** Kotlin
- **واجهة المستخدم:** Jetpack Compose
- **معرّف التطبيق (`applicationId`):** `com.aistudio.dhikr.krmvqz`
- **الحد الأدنى لنظام أندرويد:** Android 7.0 (`minSdk = 24`)
- **الإصدار المستهدف:** `targetSdk = 36`
- **الإصدار الحالي في الكود:** `3.0` (`versionCode = 3`)

---

## التحميل والتثبيت

يمكنك تحميل أحدث ملف APK مباشرة من صفحة الإصدارات:
https://github.com/abdulrhmanpromax/zhakkir/releases/latest

---

## البناء من المصدر (Build from Source)

### المتطلبات
- Android Studio (حديث) أو JDK 17+
- Android SDK (`compileSdk 36`)

### الخطوات
```bash
git clone https://github.com/abdulrhmanpromax/zhakkir.git
cd zhakkir
./gradlew assembleDebug
```

> لبناء نسخة الإصدار الموقّعة (`assembleRelease`)، عيّن متغيرات البيئة: `KEYSTORE_PATH`، `STORE_PASSWORD`، و`KEY_PASSWORD`.

---

## المساهمة (Contributing)

المساهمات مرحب بها! إذا وجدت خطأً أو لديك اقتراح لميزة جديدة:
1. افتح [Issue](https://github.com/abdulrhmanpromax/zhakkir/issues) لوصف الفكرة أو المشكلة.
2. اعمل Fork للمستودع وأنشئ فرعاً جديداً لتعديلك.
3. أرسل Pull Request مع شرح مختصر للتغيير.

---

## الترخيص (License)

هذا المشروع مرخّص بموجب **رخصة MIT** — راجع ملف [LICENSE](LICENSE) لمزيد من التفاصيل.
