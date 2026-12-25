# Zhakkir — ذَكِّر

[![Build Android APK](https://github.com/abdulrhmanpromax/zhakkir/actions/workflows/build-apk.yml/badge.svg)](https://github.com/abdulrhmanpromax/zhakkir/actions/workflows/build-apk.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9336)-3DDC84?logo=android&logoColor=white)

An offline-first, open-source Islamic companion Android app built with **Kotlin** and **Jetpack Compose** — featuring morning & evening Adhkar, periodic reminders with real bundled audio, Quran browsing, Islamic knowledge modules, prayer times, Qibla compass, Zakat calculator, home-screen widgets, and eye-friendly reading themes.

[Website](https://abdulrhmanpromax.github.io/#zhakkir) · [Latest Release (APK)](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) · [Report an Issue](https://github.com/abdulrhmanpromax/zhakkir/issues) · [العربية](#العربية)

---

## Key Features

- **Today Dashboard (`اليوم`):** Daily progress overview, contextual reminders, and quick actions.
- **Adhkar & Ruqyah (`الأذكار`):** Morning, evening, and contextual remembrances with periodic Salawat & audio alerts.
- **Quran (`القرآن`):** Clean offline Surah catalog and distraction-free reading experience.
- **Islamic Knowledge (`العلم`):** Structured offline content including Hadith, Mutoon, Noorania basics, and Khawater audio reflections.
- **Prayer & Tools (`الصلاة والأدوات`):**
  - Offline Prayer Times & Hijri Calendar engines
  - Qibla Compass
  - Zakat Calculator
- **Android System Integrations:**
  - 3 Home Screen Widgets (Next Prayer, Salawat Counter, Contextual Dhikr)
  - Quick Settings Tile & Quick Tasbih overlay activity
  - Exact alarm scheduling (`AlarmManager`) with boot/time-change rescheduling
  - Foreground audio service for bundled offline `.ogg` audio playback
  - Shareable card generator & local backup/restore manager
- **Reading Themes:** Charcoal Dark mode and Warm Paper mode designed to reduce eye strain.
- **Bilingual Support:** Arabic and English (`ar`, `en`) resource configurations.

## Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3
- **Persistence:** Room Database + DataStore / SharedPreferences + local backup manager
- **Background & Audio:** Exact Alarms, Foreground `MediaPlayback` Service, Quick Settings Tile, AppWidgets
- **Project Structure:**
  - `data/` — Room DB, DAOs, entities, preferences, repositories, backup & asset loader
  - `domain/` — Core models and offline seed catalogs
  - `engine/` — Prayer times, Hijri calendar, Qibla, Zakat, audio, spaced repetition, Arabic text guard
  - `ui/` — Compose screens, reusable components, theme tokens, and `DhikrAppViewModel`
  - `service/`, `worker/`, `widget/` — Android services, alarm receivers, notifications, and widgets
- **Application ID:** `com.aistudio.dhikr.krmvqz`
- **SDK Levels:** `minSdk = 24` (Android 7.0) · `targetSdk = 36`
- **Version:** `3.0` (`versionCode = 3`)

## Download

Download the latest APK directly from [GitHub Releases](https://github.com/abdulrhmanpromax/zhakkir/releases/latest) (automatically built and published by GitHub Actions).

## Build from Source

### Prerequisites
- Android Studio (latest stable) or JDK 17+
- Android SDK (`compileSdk 36`)

### Steps
```bash
git clone https://github.com/abdulrhmanpromax/zhakkir.git
cd zhakkir
./gradlew assembleDebug
```

> To build a signed release (`./gradlew assembleRelease`), set `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` as environment variables.

## Contributing

Contributions, bug reports, and feature suggestions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a Pull Request.

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

---

<div dir="rtl" id="العربية">

## العربية

تطبيق أندرويد إسلامي مفتوح المصدر يعمل **بدون إنترنت**، مبني بـ **Kotlin** و**Jetpack Compose**، ويجمع بين الأذكار اليومية والتذكير الصوتي بالصلاة على النبي ﷺ وأدوات المسلم اليومية في واجهة هادئة ومريحة للعين.

### أبرز المميزات
- **اليوم:** لوحة يومية واضحة لمتابعة التقدّم والتذكيرات.
- **الأذكار والرقية:** أذكار الصباح والمساء والأذكار اليومية مع منبّه صوتي ونصي دوري.
- **القرآن الكريم:** فهرس سور وتجربة قراءة مريحة بدون إنترنت.
- **العلم:** محتوى منظم يشمل الأحاديث والمتون والقاعدة النورانية وخواطر صوتية مدمجة.
- **الصلاة والأدوات:** مواقيت الصلاة، التقويم الهجري، بوصلة القبلة، وحاسبة الزكاة.
- **تكامل كامل مع أندرويد:** 3 ويدجات للشاشة الرئيسية، أيقونة تسبيح سريع في الإعدادات السريعة، جدولة منبهات دقيقة، خدمة تشغيل صوتيات مدمجة، ومولد بطاقات مشاركة مع نسخ احتياطي محلي.
- **ثيمات قراءة مريحة:** الوضع الليلي الفحمي والوضع الورقي الدافئ.

### التحميل والبناء
- **تحميل الـ APK الجاهز:** من [صفحة الإصدارات](https://github.com/abdulrhmanpromax/zhakkir/releases/latest).
- **البناء من المصدر:** نفّذ `./gradlew assembleDebug` بعد استنساخ المستودع.
- **المساهمة والترخيص:** راجع [CONTRIBUTING.md](CONTRIBUTING.md) و[LICENSE](LICENSE) (رخصة MIT).

</div>
